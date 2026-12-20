package com.anish.fault_tolerant_api_gateway.backend;

import com.anish.fault_tolerant_api_gateway.model.User;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class BackendUserController {

    @GetMapping("/api/users")
    public List<User> getUsers() {

        return List.of(
                new User(1L, "Anish"),
                new User(2L, "Kaustubh"),
                new User(3L, "Ashwin"));
    }
}