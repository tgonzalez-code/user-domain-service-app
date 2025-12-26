package com.tgonzalez.demoapi.user.infrastructure.in.web;

import com.tgonzalez.demoapi.user.infrastructure.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.security.authentication.BadCredentialsException;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private ReactiveAuthenticationManager loginAuthManager;
    @Mock
    private JwtService jwtService;

    private AuthController controller;

    @BeforeEach
    void setUp() {
        controller = new AuthController(loginAuthManager, jwtService);
    }

    @Test
    @DisplayName("login should return token when authentication succeeds")
    void login_ok() {
        when(loginAuthManager.authenticate(any())).thenReturn(Mono.just(
                new UsernamePasswordAuthenticationToken("alice", "pwd")
        ));
        when(jwtService.generateToken("alice")).thenReturn("jwt-token");

        StepVerifier.create(controller.login(Mono.just(new AuthController.LoginRequest("alice", "pwd"))))
                    .assertNext(result -> assertThat(result).isEqualTo(Map.of("token", "jwt-token")))
                    .verifyComplete();
    }

    @Test
    @DisplayName("login should propagate authentication errors")
    void login_error() {
        when(loginAuthManager.authenticate(any())).thenReturn(Mono.error(new BadCredentialsException("fail")));

        StepVerifier.create(controller.login(Mono.just(new AuthController.LoginRequest("bob", "pwd"))))
                    .expectError(BadCredentialsException.class)
                    .verify();
    }

    @Test
    @DisplayName("login should error on empty authentication")
    void login_emptyAuth() {
        when(loginAuthManager.authenticate(any())).thenReturn(Mono.empty());

        StepVerifier.create(controller.login(Mono.just(new AuthController.LoginRequest("bob", "pwd"))))
                    .expectError(BadCredentialsException.class)
                    .verify();
    }
}
