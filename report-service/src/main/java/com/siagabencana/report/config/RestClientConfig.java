package com.siagabencana.report.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient dispatchRestClient(ReportProperties properties) {
        return RestClient.builder()
                .baseUrl(properties.getDispatchServiceUrl())
                .build();
    }
}
