package com.anish.fault_tolerant_api_gateway.service;

import com.anish.fault_tolerant_api_gateway.client.UserServiceClient;
import com.anish.fault_tolerant_api_gateway.model.User;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;

import org.junit.jupiter.api.Test;

import org.springframework.http.HttpStatus;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import java.time.Duration;

class GatewayServiceTest {

    // TEST 1: Backend success
    @Test
    void shouldReturnUsersWhenBackendSucceeds() {

        // Arrange
        UserServiceClient client = mock(UserServiceClient.class);

        CircuitBreakerRegistry circuitBreakerRegistry = CircuitBreakerRegistry.ofDefaults();

        RetryRegistry retryRegistry = RetryRegistry.ofDefaults();

        GatewayService service = new GatewayService(
                client,
                circuitBreakerRegistry,
                retryRegistry);

        List<User> expectedUsers = List.of(
                new User(1L, "Anish"));

        when(client.getUsers()).thenReturn(expectedUsers);

        // Act
        List<User> actualUsers = service.getUsers();

        // Assert
        assertSame(expectedUsers, actualUsers);

        verify(client, times(1)).getUsers();
    }

    // TEST 2: Backend failure
    @Test
    void shouldReturn503WhenBackendFails() {

        // Arrange
        UserServiceClient client = mock(UserServiceClient.class);

        CircuitBreakerRegistry circuitBreakerRegistry = CircuitBreakerRegistry.ofDefaults();

        RetryRegistry retryRegistry = RetryRegistry.of(
                RetryConfig.custom()
                        .maxAttempts(1)
                        .build());

        GatewayService service = new GatewayService(
                client,
                circuitBreakerRegistry,
                retryRegistry);

        when(client.getUsers())
                .thenThrow(
                        new ResourceAccessException("Connection refused"));

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                service::getUsers);

        // Assert
        assertEquals(
                HttpStatus.SERVICE_UNAVAILABLE,
                exception.getStatusCode());

        verify(client, times(1)).getUsers();
    }

    @Test
    void shouldRejectRequestWhenCircuitBreakerIsOpen() {

        // Arrange
        UserServiceClient client = mock(UserServiceClient.class);

        CircuitBreakerRegistry circuitBreakerRegistry = CircuitBreakerRegistry.ofDefaults();

        RetryRegistry retryRegistry = RetryRegistry.ofDefaults();

        GatewayService service = new GatewayService(
                client,
                circuitBreakerRegistry,
                retryRegistry);

        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker("userService");

        // Simulate OPEN state
        circuitBreaker.transitionToOpenState();

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                service::getUsers);

        // Assert
        assertEquals(
                HttpStatus.SERVICE_UNAVAILABLE,
                exception.getStatusCode());

        verify(client, never()).getUsers();
    }

    @Test
    void shouldOpenCircuitBreakerAfterRepeatedFailures() {

        // Arrange
        UserServiceClient client = mock(UserServiceClient.class);

        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .slidingWindowSize(5)
                .minimumNumberOfCalls(5)
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofSeconds(60))
                .build();

        CircuitBreakerRegistry circuitBreakerRegistry = CircuitBreakerRegistry.of(config);

        RetryRegistry retryRegistry = RetryRegistry.of(
                RetryConfig.custom()
                        .maxAttempts(1)
                        .build());

        GatewayService service = new GatewayService(
                client,
                circuitBreakerRegistry,
                retryRegistry);

        when(client.getUsers())
                .thenThrow(new ResourceAccessException("Backend unavailable"));

        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker("userService");

        // Act: Simulate five failed requests
        for (int i = 0; i < 5; i++) {
            assertThrows(
                    ResponseStatusException.class,
                    service::getUsers);
        }

        // Assert: Circuit breaker must open automatically
        assertEquals(
                CircuitBreaker.State.OPEN,
                circuitBreaker.getState());

        // Additional request should be rejected
        assertThrows(
                ResponseStatusException.class,
                service::getUsers);

        // Backend should only receive five requests
        verify(client, times(5)).getUsers();
    }
}