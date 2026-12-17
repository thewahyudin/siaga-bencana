package com.siagabencana.report.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app.report")
@Getter
@Setter
public class ReportProperties {
    private String dispatchServiceUrl;
    private int defaultPageSize;

    public ReportProperties() {
    }
}
