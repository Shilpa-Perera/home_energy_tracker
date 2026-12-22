package com.edl.usage_service.client;

import com.edl.usage_service.dto.UserDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class UserClient {

    private final RestClient restClient;

    public UserClient(@Value("${user.service.url}") String baseUrl) {
        this.restClient = RestClient.create(baseUrl);
    }

    public UserDto getUserById(Long userId) {
        return restClient.get()
                .uri("/{userId}", userId)
                .retrieve()
                .body(UserDto.class);
    }
}