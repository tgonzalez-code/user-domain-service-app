package com.tgonzalez.demoapi.user.infrastructure.reactive.webflux.dto;

import java.util.Objects;

public record CreateUserRequest(
        String name,
        String email
) {
    public CreateUserRequest {
        Objects.requireNonNull(name, "name is required");
        Objects.requireNonNull(email, "email is required");

        if (name.isBlank()) {
            throw new IllegalArgumentException("name cannot be blank");
        }

        if (!email.contains("@")) {
            throw new IllegalArgumentException("email is not valid");
        }
    }
}
