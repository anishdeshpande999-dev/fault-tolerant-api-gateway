package com.anish.fault_tolerant_api_gateway.client;

import com.anish.fault_tolerant_api_gateway.model.User;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Arrays;
import java.util.List;

@Component
public class UserServiceClient {

    private final RestClient restClient;

    public UserServiceClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public List<User> getUsers() {

        User[] users = restClient.get()
                .uri("http://localhost:8080/api/users")
                .retrieve()
                .body(User[].class);

        return Arrays.asList(users);
    }
}
