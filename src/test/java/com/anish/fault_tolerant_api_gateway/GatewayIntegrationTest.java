package com.anish.fault_tolerant_api_gateway;

import com.anish.fault_tolerant_api_gateway.client.UserServiceClient;
import com.anish.fault_tolerant_api_gateway.controller.GatewayController;
import com.anish.fault_tolerant_api_gateway.service.GatewayService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class GatewayIntegrationTest {

    @Autowired
    private GatewayController gatewayController;

    @Autowired
    private GatewayService gatewayService;

    @Autowired
    private UserServiceClient userServiceClient;

    @Test
    void shouldLoadApplicationComponents() {

        assertNotNull(gatewayController);
        assertNotNull(gatewayService);
        assertNotNull(userServiceClient);
    }
}
