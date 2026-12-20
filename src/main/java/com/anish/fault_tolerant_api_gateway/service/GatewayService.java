package com.anish.fault_tolerant_api_gateway.service;

import com.anish.fault_tolerant_api_gateway.client.UserServiceClient;
import com.anish.fault_tolerant_api_gateway.model.User;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class GatewayService {

    private static final Logger logger = LoggerFactory.getLogger(GatewayService.class);

    private final UserServiceClient userServiceClient;
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;

    public GatewayService(
            UserServiceClient userServiceClient,
            CircuitBreakerRegistry circuitBreakerRegistry,
            RetryRegistry retryRegistry) {

        this.userServiceClient = userServiceClient;

        this.circuitBreaker = circuitBreakerRegistry.circuitBreaker("userService");

        this.retry = retryRegistry.retry("userService");
    }

    public List<User> getUsers() {

        logger.info("Circuit Breaker State: {}", circuitBreaker.getState());

        try {
            return circuitBreaker.executeSupplier(
                    () -> retry.executeSupplier(userServiceClient::getUsers));

        } catch (RestClientException | CallNotPermittedException e) {

            logger.warn("User Service request failed: {}", e.getMessage());

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "User Service is temporarily unavailable");
        }
    }
}