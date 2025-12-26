package com.tgonzalez.demoapi.user.domain.valueobjects;

import java.util.Objects;

public record UserName(String value) {
    private static final int MAX_LENGTH = 120;

    public UserName {
        Objects.requireNonNull(value, "Name is required");
        value = value.trim();
        if (value.isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank");
        }
        if (value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Name cannot exceed " + MAX_LENGTH + " characters");
        }
    }
}
