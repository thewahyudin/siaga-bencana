package com.siagabencana.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiGatewayApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void healthEndpointShouldReturnOk() throws Exception {
        mockMvc.perform(get("/health_service"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Status").value("OK"));
    }

    @Test
    void swaggerConfigShouldExposeServiceApiDocs() throws Exception {
        mockMvc.perform(get("/v3/api-docs/swagger-config"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.urls[*].name", containsInAnyOrder("report-service", "dispatch-service")))
                .andExpect(jsonPath("$.urls[*].url", containsInAnyOrder(
                        "/v3/api-docs/report-service",
                        "/v3/api-docs/dispatch-service"
                )));
    }
}
