package com.tgonzalez.demoapi.user.infrastructure.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

class BearerServerAuthConverterTest {

    private final BearerServerAuthConverter converter = new BearerServerAuthConverter();

    @Test
    @DisplayName("convert should extract bearer token when present")
    void convert_withBearer() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/test").header(HttpHeaders.AUTHORIZATION, "Bearer abc123").build()
        );

        StepVerifier.create(converter.convert(exchange))
                    .assertNext(auth -> org.assertj.core.api.Assertions.assertThat(auth).isNotNull())
                    .verifyComplete();
    }

    @Test
    @DisplayName("convert should be empty without bearer header")
    void convert_withoutBearer() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/test").build()
        );

        StepVerifier.create(converter.convert(exchange))
                    .verifyComplete();
    }

    @Test
    @DisplayName("BearerTokenAuthentication should expose token and remain unauthenticated")
    void bearerTokenAuthentication_exposesToken() {
        BearerServerAuthConverter.BearerTokenAuthentication auth =
                new BearerServerAuthConverter.BearerTokenAuthentication("abc123");

        assertThat(auth.getToken()).isEqualTo("abc123");
        assertThat(auth.getCredentials()).isEqualTo("abc123");
        assertThat(auth.getPrincipal()).isNull();
        assertThat(auth.isAuthenticated()).isFalse();
    }
}
