package com.anish.fault_tolerant_api_gateway;

import com.anish.fault_tolerant_api_gateway.client.UserServiceClient;
import com.anish.fault_tolerant_api_gateway.model.User;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.web.client.ResourceAccessException;

@SpringBootTest
@AutoConfigureMockMvc
class GatewayHttpIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserServiceClient userServiceClient;

    @Test
    void shouldReturnUsersThroughHttpEndpoint() throws Exception {

        when(userServiceClient.getUsers()).thenReturn(
                List.of(new User(1L, "Anish")));

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Anish"));
    }

    @Test
    void shouldReturn503WhenBackendIsUnavailable() throws Exception {

        // Arrange: Simulate backend connection failure
        when(userServiceClient.getUsers())
                .thenThrow(
                        new ResourceAccessException("Backend unavailable"));

        // Act and Assert
        mockMvc.perform(get("/users"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503))
                .andExpect(jsonPath("$.title").value("Service Unavailable"))
                .andExpect(jsonPath("$.detail")
                        .value("User Service is temporarily unavailable"));
    }
}
