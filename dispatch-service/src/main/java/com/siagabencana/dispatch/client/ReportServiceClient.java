package com.siagabencana.dispatch.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class ReportServiceClient {

    private static final Logger logger = LoggerFactory.getLogger(ReportServiceClient.class);
    private final RestClient reportRestClient;

    public ReportServiceClient(RestClient reportRestClient) {
        this.reportRestClient = reportRestClient;
    }

    public void syncReportStatus(long reportId, String status) {
        try {
            reportRestClient.post()
                    .uri("/api/reports/{id}/status", reportId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("status", status))
                    .retrieve()
                    .toBodilessEntity();
            logger.info("Synced reportId={} status={} to report-service", reportId, status);
        } catch (Exception ex) {
            logger.warn("Failed to sync reportId={} status={} to report-service: {}",
                    reportId, status, ex.getMessage());
        }
    }
}
