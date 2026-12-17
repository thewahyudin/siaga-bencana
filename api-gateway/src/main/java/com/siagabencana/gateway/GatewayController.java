package com.siagabencana.gateway;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

@RestController
public class GatewayController {

    private static final Logger logger = LoggerFactory.getLogger(GatewayController.class);
    private final RestClient restClient;
    private final String reportServiceUrl;
    private final String dispatchServiceUrl;

    public GatewayController(
            @Value("${app.gateway.report-service-url}") String reportServiceUrl,
            @Value("${app.gateway.dispatch-service-url}") String dispatchServiceUrl
    ) {
        this.restClient = RestClient.create();
        this.reportServiceUrl = reportServiceUrl;
        this.dispatchServiceUrl = dispatchServiceUrl;
    }

    @GetMapping("/health_service")
    public Map<String, String> checkHealthService() {
        Map<String, String> response = new HashMap<>();
        response.put("Status", "OK");
        logger.info("/health_service OK");
        return response;
    }

    @GetMapping("/v3/api-docs/report-service")
    public ResponseEntity<byte[]> reportServiceApiDocs(HttpServletRequest request) {
        return forward(reportServiceUrl, "/v3/api-docs", request, null);
    }

    @GetMapping("/v3/api-docs/dispatch-service")
    public ResponseEntity<byte[]> dispatchServiceApiDocs(HttpServletRequest request) {
        return forward(dispatchServiceUrl, "/v3/api-docs", request, null);
    }

    @RequestMapping("/api/reports/**")
    public ResponseEntity<byte[]> routeToReportService(
            HttpServletRequest request,
            @RequestBody(required = false) byte[] body
    ) {
        return forward(reportServiceUrl, request.getRequestURI(), request, body);
    }

    @RequestMapping({"/api/teams/**", "/api/assignments/**"})
    public ResponseEntity<byte[]> routeToDispatchService(
            HttpServletRequest request,
            @RequestBody(required = false) byte[] body
    ) {
        return forward(dispatchServiceUrl, request.getRequestURI(), request, body);
    }

    private ResponseEntity<byte[]> forward(
            String baseUrl,
            String path,
            HttpServletRequest request,
            byte[] body
    ) {
        String query = request.getQueryString();
        String target = baseUrl + path + (query != null ? "?" + query : "");
        HttpMethod method = HttpMethod.valueOf(request.getMethod());

        RestClient.RequestBodySpec spec = restClient.method(method)
                .uri(URI.create(target))
                .headers(headers -> copyHeaders(request, headers));

        if (body != null && body.length > 0) {
            spec.body(body);
        }

        return spec.exchange((req, res) -> ResponseEntity
                .status(res.getStatusCode())
                .headers(res.getHeaders())
                .body(res.bodyTo(byte[].class)));
    }

    private void copyHeaders(HttpServletRequest request, HttpHeaders target) {
        String contentType = request.getContentType();
        if (contentType != null) {
            target.set(HttpHeaders.CONTENT_TYPE, contentType);
        }
        String accept = request.getHeader(HttpHeaders.ACCEPT);
        if (accept != null) {
            target.set(HttpHeaders.ACCEPT, accept);
        }
    }
}
