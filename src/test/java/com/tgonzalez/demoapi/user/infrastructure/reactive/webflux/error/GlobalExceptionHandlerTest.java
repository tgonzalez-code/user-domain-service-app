package com.tgonzalez.demoapi.user.infrastructure.reactive.webflux.error;

import com.tgonzalez.demoapi.user.domain.exception.UserNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    @DisplayName("handleNotFound should return NOT_FOUND with message")
    void handleNotFound() {
        ResponseEntity<?> response = handler.handleNotFound(new UserNotFoundException(42L));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        GlobalExceptionHandler.ErrorResponse body = (GlobalExceptionHandler.ErrorResponse) response.getBody();
        assertThat(body.code()).isEqualTo("NOT_FOUND");
        assertThat(body.message()).contains("42");
    }

    @Test
    @DisplayName("handleBadRequest should return BAD_REQUEST with message")
    void handleBadRequest() {
        ResponseEntity<?> response = handler.handleBadRequest(new IllegalArgumentException("bad input"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        GlobalExceptionHandler.ErrorResponse body = (GlobalExceptionHandler.ErrorResponse) response.getBody();
        assertThat(body.code()).isEqualTo("BAD_REQUEST");
        assertThat(body.message()).contains("bad input");
    }
}
