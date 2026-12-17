package com.siagabencana.report.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.siagabencana.report.client.DispatchServiceClient;
import com.siagabencana.report.config.ReportProperties;
import com.siagabencana.report.dto.CreateReportRequest;
import com.siagabencana.report.dto.ReportDetailDto;
import com.siagabencana.report.dto.ReportSummaryDto;
import com.siagabencana.report.dto.SeverityStatsDto;
import com.siagabencana.report.exception.ResourceNotFoundException;
import com.siagabencana.report.model.Report;
import com.siagabencana.report.model.ReportStatus;
import com.siagabencana.report.model.Severity;
import com.siagabencana.report.repository.InformantRepository;
import com.siagabencana.report.repository.ReportRepository;
import com.siagabencana.report.util.LogsUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private static final Logger logger = LoggerFactory.getLogger(ReportService.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final ReportRepository reportRepository;
    private final InformantRepository informantRepository;
    private final DispatchServiceClient dispatchServiceClient;
    private final ReportProperties properties;

    public ReportService(
            ReportRepository reportRepository,
            InformantRepository informantRepository,
            DispatchServiceClient dispatchServiceClient,
            ReportProperties properties
    ) {
        this.reportRepository = reportRepository;
        this.informantRepository = informantRepository;
        this.dispatchServiceClient = dispatchServiceClient;
        this.properties = properties;
    }

    @Transactional
    public ReportDetailDto createReport(CreateReportRequest request) {
        String logsId = LogsUtil.generateLogsId();
        LocalDateTime startTime = LocalDateTime.now();

        logger.info("{} - Service createReport started. Inc Req: {}", logsId, toJsonSafe(request));

        if (!reportRepository.existsDisasterType(request.getDisasterTypeId())) {
            throw new ResourceNotFoundException("Disaster type not found: " + request.getDisasterTypeId());
        }

        // Lookup or insert informant
        LocalDateTime startProcess = LocalDateTime.now();
        long informantId = informantRepository.findIdByPhone(request.getInformantPhone())
                .orElseGet(() -> informantRepository.insert(request.getInformantName(), request.getInformantPhone()));
        logger.info("{} - Informant resolved id={}. Time elapsed: {} ms",
                logsId, informantId, Duration.between(startProcess, LocalDateTime.now()).toMillis());

        // Insert report
        Report report = new Report();
        report.setDisasterTypeId(request.getDisasterTypeId());
        report.setInformantId(informantId);
        report.setSeverity(request.getSeverity());
        report.setLatitude(request.getLatitude());
        report.setLongitude(request.getLongitude());
        report.setAddress(request.getAddress());
        report.setDescription(request.getDescription());

        startProcess = LocalDateTime.now();
        long reportId = reportRepository.insert(report);
        logger.info("{} - Report inserted id={}. Time elapsed: {} ms",
                logsId, reportId, Duration.between(startProcess, LocalDateTime.now()).toMillis());

        triggerAutoDispatchAfterCommit(logsId, reportId, request);

        ReportDetailDto result = reportRepository.findDetailById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Created report not found: " + reportId));

        logger.info("{} - Service createReport finished. Time elapsed: {} ms",
                logsId, Duration.between(startTime, LocalDateTime.now()).toMillis());
        return result;
    }

    public ReportDetailDto getReport(long reportId) {
        return reportRepository.findDetailById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found: " + reportId));
    }

    public List<ReportDetailDto> listReports(String status, String severity, int page, int size) {
        int pageSize = size > 0 ? Math.min(size, 100) : properties.getDefaultPageSize();
        int offset = Math.max(page, 0) * pageSize;
        return reportRepository.findReports(status, severity, pageSize, offset);
    }

    @Transactional
    public ReportDetailDto updateStatus(long reportId, ReportStatus status) {
        String logsId = LogsUtil.generateLogsId();
        int updated = reportRepository.updateStatus(reportId, status);
        if (updated == 0) {
            throw new ResourceNotFoundException("Report not found: " + reportId);
        }
        logger.info("{} - Updated reportId={} status={}", logsId, reportId, status);
        return getReport(reportId);
    }

    public List<SeverityStatsDto> getSeverityStats(long minReports) {
        return reportRepository.findSeverityStats(minReports);
    }

    public ReportSummaryDto getSummary() {
        List<ReportDetailDto> recentReports = reportRepository.findReports(null, null, 200, 0);

        Map<String, Long> countByStatus = recentReports.stream()
                .collect(Collectors.groupingBy(ReportDetailDto::getStatus, Collectors.counting()));

        Map<String, Long> countBySeverity = recentReports.stream()
                .collect(Collectors.groupingBy(ReportDetailDto::getSeverity, Collectors.counting()));

        List<ReportDetailDto> urgentOpenReports = recentReports.stream()
                .filter(r -> !ReportStatus.RESOLVED.name().equals(r.getStatus()))
                .filter(r -> Severity.CRITICAL.name().equals(r.getSeverity()) || Severity.HIGH.name().equals(r.getSeverity()))
                .sorted(Comparator.comparingInt((ReportDetailDto r) -> Severity.valueOf(r.getSeverity()).getWeight())
                        .reversed()
                        .thenComparing(ReportDetailDto::getCreatedAt))
                .limit(10)
                .toList();

        return new ReportSummaryDto(recentReports.size(), countByStatus, countBySeverity, urgentOpenReports);
    }

    private void triggerAutoDispatchAfterCommit(String logsId, long reportId, CreateReportRequest req) {
        Runnable dispatchAction = () -> {
            logger.info("{} - Triggering auto-dispatch for reportId={}", logsId, reportId);
            dispatchServiceClient.triggerAutoDispatch(reportId, req);
        };

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    dispatchAction.run();
                }
            });
        } else {
            dispatchAction.run();
        }
    }

    private String toJsonSafe(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception ex) {
            return String.valueOf(obj);
        }
    }
}
