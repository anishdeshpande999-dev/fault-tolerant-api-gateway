package com.anish.fault_tolerant_api_gateway.controller;

import com.anish.fault_tolerant_api_gateway.model.User;
import com.anish.fault_tolerant_api_gateway.service.GatewayService;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

class GatewayControllerTest {

        @Test
        void shouldReturnUsersFromService() {

                // Arrange
                GatewayService gatewayService = mock(GatewayService.class);

                GatewayController controller = new GatewayController(gatewayService);

                List<User> expectedUsers = List.of(
                                new User(1L, "Anish"));

                when(gatewayService.getUsers()).thenReturn(expectedUsers);

                // Act
                List<User> actualUsers = controller.getUsers();

                // Assert
                assertSame(expectedUsers, actualUsers);

                verify(gatewayService).getUsers();
        }
}