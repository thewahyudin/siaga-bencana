package com.siagabencana.report.controller;

import com.siagabencana.report.dto.ApiResponse;
import com.siagabencana.report.dto.CreateReportRequest;
import com.siagabencana.report.dto.ReportDetailDto;
import com.siagabencana.report.dto.ReportSummaryDto;
import com.siagabencana.report.dto.SeverityStatsDto;
import com.siagabencana.report.dto.UpdateStatusRequest;
import com.siagabencana.report.service.ReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/reports")
public class ReportController {

    private static final Logger logger = LoggerFactory.getLogger(ReportController.class);
    private final ReportService reportService;

    @GetMapping("/health_service")
    public Map<String, String> checkHealthService() {
        Map<String, String> response = new HashMap<>();
        response.put("Status", "OK");
        logger.info("/api/reports/health_service OK");
        return response;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ReportDetailDto>> createReport(@Valid @RequestBody CreateReportRequest request) {
        ReportDetailDto created = reportService.createReport(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("01", "Disaster report submitted successfully", created));
    }

    @GetMapping("/{id}")
    public ApiResponse<ReportDetailDto> getReport(@PathVariable long id) {
        return ApiResponse.ok("00", "Report retrieved successfully", reportService.getReport(id));
    }

    @GetMapping
    public ApiResponse<List<ReportDetailDto>> listReports(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String severity,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.ok("00", "Reports retrieved successfully", reportService.listReports(status, severity, page, size));
    }

    @PostMapping("/{id}/status")
    public ApiResponse<ReportDetailDto> updateStatus(
            @PathVariable long id,
            @Valid @RequestBody UpdateStatusRequest request
    ) {
        return ApiResponse.ok("00", "Report status updated successfully", reportService.updateStatus(id, request.getStatus()));
    }

    @GetMapping("/analytics/severity")
    public ApiResponse<List<SeverityStatsDto>> getSeverityStats(
            @RequestParam(defaultValue = "1") long minReports
    ) {
        return ApiResponse.ok("00", "Severity statistics retrieved successfully", reportService.getSeverityStats(minReports));
    }

    @GetMapping("/summary")
    public ApiResponse<ReportSummaryDto> getSummary() {
        return ApiResponse.ok("00", "Report summary retrieved successfully", reportService.getSummary());
    }
}
