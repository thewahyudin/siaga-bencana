package com.siagabencana.report.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI reportOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Siaga Bencana - Report Service API")
                        .description("API pelaporan bencana dan analisis tingkat keparahan")
                        .version("1.0.0"))
                .servers(List.of(new Server().url("/")));
    }
}
