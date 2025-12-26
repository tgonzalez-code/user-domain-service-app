package com.tgonzalez.demoapi.user.infrastructure.reactive.webflux.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CreateUserResponseTest {

    @Test
    @DisplayName("record should expose provided values")
    void exposesValues() {
        CreateUserResponse response = new CreateUserResponse(1L, "Alice", "alice@example.com");

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Alice");
        assertThat(response.email()).isEqualTo("alice@example.com");
    }
}
