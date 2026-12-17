package com.siagabencana.report;

import com.siagabencana.report.client.DispatchServiceClient;
import com.siagabencana.report.config.ReportProperties;
import com.siagabencana.report.dto.CreateReportRequest;
import com.siagabencana.report.dto.ReportDetailDto;
import com.siagabencana.report.dto.ReportSummaryDto;
import com.siagabencana.report.exception.ResourceNotFoundException;
import com.siagabencana.report.model.ReportStatus;
import com.siagabencana.report.model.Severity;
import com.siagabencana.report.repository.InformantRepository;
import com.siagabencana.report.repository.ReportRepository;
import com.siagabencana.report.service.ReportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private ReportRepository reportRepository;

    @Mock
    private InformantRepository informantRepository;

    @Mock
    private DispatchServiceClient dispatchServiceClient;

    private ReportService reportService;

    @BeforeEach
    void setUp() {
        ReportProperties properties = new ReportProperties();
        properties.setDispatchServiceUrl("http://localhost:9102");
        properties.setDefaultPageSize(20);
        reportService = new ReportService(reportRepository, informantRepository, dispatchServiceClient, properties);
    }

    @Test
    void createReportShouldPersistAndTriggerAutoDispatch() {
        CreateReportRequest request = new CreateReportRequest(
                1L, Severity.HIGH, -6.2, 106.8, "Jl. Merdeka No. 10", "Kebakaran ruko", "Budi", "08123456789"
        );
        ReportDetailDto expected = new ReportDetailDto(
                10L, 1L, "Kebakaran", "HIGH", "SUBMITTED",
                -6.2, 106.8, "Jl. Merdeka No. 10", "Kebakaran ruko", "Budi", "08123456789", LocalDateTime.now()
        );

        when(reportRepository.existsDisasterType(1L)).thenReturn(true);
        when(informantRepository.findIdByPhone("08123456789")).thenReturn(Optional.of(5L));
        when(reportRepository.insert(any())).thenReturn(10L);
        when(reportRepository.findDetailById(10L)).thenReturn(Optional.of(expected));

        ReportDetailDto actual = reportService.createReport(request);

        assertThat(actual.getId()).isEqualTo(10L);
        assertThat(actual.getStatus()).isEqualTo("SUBMITTED");
        verify(dispatchServiceClient).triggerAutoDispatch(10L, request);
    }

    @Test
    void createReportShouldFailWhenDisasterTypeMissing() {
        CreateReportRequest request = new CreateReportRequest(
                99L, Severity.LOW, -6.2, 106.8, "Jl. Mawar", "Test", "Sari", "081111111"
        );
        when(reportRepository.existsDisasterType(99L)).thenReturn(false);

        assertThatThrownBy(() -> reportService.createReport(request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getSummaryShouldGroupAndFilterUrgentOpenReports() {
        LocalDateTime now = LocalDateTime.now();
        List<ReportDetailDto> reports = List.of(
                new ReportDetailDto(1L, 1L, "Kebakaran", "CRITICAL", "SUBMITTED", -6.2, 106.8, "A", "", "X", "1", now.minusMinutes(10)),
                new ReportDetailDto(2L, 2L, "Banjir", "HIGH", "IN_PROGRESS", -6.2, 106.8, "B", "", "Y", "2", now.minusMinutes(5)),
                new ReportDetailDto(3L, 1L, "Kebakaran", "CRITICAL", "RESOLVED", -6.2, 106.8, "C", "", "Z", "3", now.minusMinutes(30)),
                new ReportDetailDto(4L, 2L, "Banjir", "LOW", "SUBMITTED", -6.2, 106.8, "D", "", "W", "4", now.minusMinutes(2))
        );
        when(reportRepository.findReports(null, null, 200, 0)).thenReturn(reports);

        ReportSummaryDto summary = reportService.getSummary();

        assertThat(summary.getTotalReports()).isEqualTo(4);
        assertThat(summary.getCountByStatus().get("SUBMITTED")).isEqualTo(2L);
        assertThat(summary.getCountBySeverity().get("CRITICAL")).isEqualTo(2L);
        assertThat(summary.getUrgentOpenReports()).extracting(ReportDetailDto::getId).containsExactly(1L, 2L);
    }

    @Test
    void updateStatusShouldThrowWhenReportNotFound() {
        when(reportRepository.updateStatus(999L, ReportStatus.RESOLVED)).thenReturn(0);

        assertThatThrownBy(() -> reportService.updateStatus(999L, ReportStatus.RESOLVED))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
