package com.tgonzalez.demoapi.user.infrastructure.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

class AuthConfigTest {

    private final AuthConfig config = new AuthConfig();

    @Test
    @DisplayName("passwordEncoder should be BCrypt")
    void passwordEncoder() {
        PasswordEncoder enc = config.passwordEncoder();

        String encoded = enc.encode("secret");
        assertThat(enc.matches("secret", encoded)).isTrue();
    }

    @Test
    @DisplayName("reactiveUserDetailsService should load default users")
    void userDetailsServiceLoadsUsers() {
        PasswordEncoder enc = config.passwordEncoder();
        ReactiveUserDetailsService uds = config.reactiveUserDetailsService(enc);

        StepVerifier.create(uds.findByUsername("tomas"))
                    .assertNext(user -> assertThat(user.getUsername()).isEqualTo("tomas"))
                    .verifyComplete();
    }

    @Test
    @DisplayName("loginAuthManager should be created")
    void loginAuthManagerExists() {
        PasswordEncoder enc = config.passwordEncoder();
        ReactiveUserDetailsService uds = config.reactiveUserDetailsService(enc);

        ReactiveAuthenticationManager mgr = config.loginAuthManager(uds, enc);

        assertThat(mgr).isNotNull();
        StepVerifier.create(mgr.authenticate(new UsernamePasswordAuthenticationToken("tomas", "wrong")))
                    .expectError()
                    .verify();
    }
}
