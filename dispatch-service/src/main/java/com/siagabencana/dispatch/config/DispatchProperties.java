package com.siagabencana.dispatch.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app.dispatch")
@Getter
@Setter
public class DispatchProperties {
    private double maxRadiusKm;
    private String reportServiceUrl;

    public DispatchProperties() {
    }
}
