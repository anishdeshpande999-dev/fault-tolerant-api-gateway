package com.anish.fault_tolerant_api_gateway.controller;

import com.anish.fault_tolerant_api_gateway.service.GatewayService;
import org.springframework.web.bind.annotation.RestController;
import com.anish.fault_tolerant_api_gateway.model.User;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
public class GatewayController {

    private final GatewayService gatewayService;

    public GatewayController(GatewayService gatewayService) {
        this.gatewayService = gatewayService;
    }

    @GetMapping("/users")
    public List<User> getUsers() {
        return gatewayService.getUsers();
    }
}
