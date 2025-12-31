package com.example.ActivityService.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
@Service
@RequiredArgsConstructor
@Slf4j
public class UserValidationService {

    private final WebClient userServiceWebClient;

    public boolean validateUser(String userId) {
        try {
            return
                    Boolean.TRUE.equals(userServiceWebClient.get()
                            .uri("/api/user/{userId}/validate", userId)
                            .retrieve()
                            .bodyToMono(Boolean.class)
                            .block()
                    );
        } catch (Exception ex) {
            log.error("User validation failed for userId={}", userId, ex);
            return false;
        }
    }
}
