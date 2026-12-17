package com.siagabencana.report.client;

import com.siagabencana.report.dto.CreateReportRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class DispatchServiceClient {

    private static final Logger logger = LoggerFactory.getLogger(DispatchServiceClient.class);
    private final RestClient dispatchRestClient;

    public DispatchServiceClient(RestClient dispatchRestClient) {
        this.dispatchRestClient = dispatchRestClient;
    }

    public void triggerAutoDispatch(long reportId, CreateReportRequest request) {
        try {
            Map<String, Object> payload = Map.of(
                    "reportId", reportId,
                    "disasterTypeId", request.getDisasterTypeId(),
                    "severity", request.getSeverity().name(),
                    "latitude", request.getLatitude(),
                    "longitude", request.getLongitude()
            );

            dispatchRestClient.post()
                    .uri("/api/assignments/auto-dispatch")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();

            logger.info("Triggered auto-dispatch for reportId={}", reportId);
        } catch (Exception ex) {
            logger.warn("Failed to trigger auto-dispatch for reportId={}: {}", reportId, ex.getMessage());
        }
    }
}
