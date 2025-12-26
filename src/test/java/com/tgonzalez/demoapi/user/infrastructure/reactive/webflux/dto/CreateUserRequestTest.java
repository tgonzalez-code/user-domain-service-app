package com.tgonzalez.demoapi.user.infrastructure.reactive.webflux.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CreateUserRequestTest {

    @Test
    @DisplayName("constructor should validate and expose fields")
    void constructor_validatesFields() {
        CreateUserRequest request = new CreateUserRequest("Alice", "alice@example.com");

        assertThat(request.name()).isEqualTo("Alice");
        assertThat(request.email()).isEqualTo("alice@example.com");
    }

    @Test
    @DisplayName("blank name should throw IllegalArgumentException")
    void blankName_throws() {
        assertThrows(IllegalArgumentException.class, () -> new CreateUserRequest(" ", "alice@example.com"));
    }

    @Test
    @DisplayName("invalid email should throw IllegalArgumentException")
    void invalidEmail_throws() {
        assertThrows(IllegalArgumentException.class, () -> new CreateUserRequest("Alice", "not-an-email"));
    }
}
