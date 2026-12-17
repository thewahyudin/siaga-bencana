package com.siagabencana.dispatch.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI dispatchOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Siaga Bencana - Dispatch Service API")
                        .description("API manajemen tim penyelamat, penugasan, dan analisis performa")
                        .version("1.0.0"))
                .servers(List.of(new Server().url("/")));
    }
}
