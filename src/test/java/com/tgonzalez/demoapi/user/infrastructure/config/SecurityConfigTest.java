package com.tgonzalez.demoapi.user.infrastructure.config;

import com.tgonzalez.demoapi.user.infrastructure.security.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.AuthenticationWebFilter;
import org.springframework.security.web.server.authentication.ServerAuthenticationConverter;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SecurityConfigTest {

    @Mock
    private JwtService jwtService;

    @Test
    @DisplayName("securityWebFilterChain should build with JWT filter")
    void shouldBuildSecurityChain() {
        SecurityConfig config = new SecurityConfig(new SecurityConfig.JwtReactiveAuthManager(jwtService));

        SecurityWebFilterChain chain = config.securityWebFilterChain(ServerHttpSecurity.http());

        assertThat(chain).isNotNull();
    }

    @Test
    @DisplayName("JwtReactiveAuthManager should authenticate bearer token and map roles")
    void jwtManagerAuthenticatesBearerToken() {
        Claims claims = mock(Claims.class);
        when(jwtService.parse("good-token")).thenReturn(claims);
        when(claims.getSubject()).thenReturn("alice");
        when(claims.get("roles", List.class)).thenReturn(List.of("USER"));

        Authentication bearer = new BearerServerAuthConverter.BearerTokenAuthentication("good-token");
        SecurityConfig.JwtReactiveAuthManager authManager = new SecurityConfig.JwtReactiveAuthManager(jwtService);

        StepVerifier.create(authManager.authenticate(bearer))
                    .assertNext(auth -> {
                        assertThat(auth.getName()).isEqualTo("alice");
                        assertThat(auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList())
                                .containsExactly("ROLE_USER");
                    })
                    .verifyComplete();
    }

    @Test
    @DisplayName("JwtReactiveAuthManager should map JwtException to BadCredentials")
    void jwtManagerMapsJwtException() {
        when(jwtService.parse("bad-token")).thenThrow(new JwtException("broken") { });

        Authentication bearer = new BearerServerAuthConverter.BearerTokenAuthentication("bad-token");
        SecurityConfig.JwtReactiveAuthManager authManager = new SecurityConfig.JwtReactiveAuthManager(jwtService);

        StepVerifier.create(authManager.authenticate(bearer))
                    .expectError(BadCredentialsException.class)
                    .verify();
    }

    @Test
    @DisplayName("JwtReactiveAuthManager should ignore non bearer authentication objects")
    void jwtManagerIgnoresOtherAuthentication() {
        Authentication auth = new UsernamePasswordAuthenticationToken("a", "b");
        SecurityConfig.JwtReactiveAuthManager authManager = new SecurityConfig.JwtReactiveAuthManager(jwtService);

        StepVerifier.create(authManager.authenticate(auth))
                    .verifyComplete();
    }

    @Test
    @DisplayName("security chain should extract bearer header through converter")
    void securityChainConvertsAuthorizationHeader() {
        SecurityConfig config = new SecurityConfig(new SecurityConfig.JwtReactiveAuthManager(jwtService));
        SecurityWebFilterChain chain = config.securityWebFilterChain(ServerHttpSecurity.http());
        @SuppressWarnings("unchecked")
        var filters = (java.util.List<Object>) ReflectionTestUtils.getField(chain, "filters");
        AuthenticationWebFilter filter = (AuthenticationWebFilter) filters.stream()
                                                                          .filter(AuthenticationWebFilter.class::isInstance)
                                                                          .findFirst()
                                                                          .orElseThrow();
        ServerAuthenticationConverter converter =
                (ServerAuthenticationConverter) ReflectionTestUtils.getField(filter, "authenticationConverter");

        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/rx/test")
                                     .header(HttpHeaders.AUTHORIZATION, "Bearer abc123")
                                     .build());

        StepVerifier.create(converter.convert(exchange))
                    .assertNext(auth -> assertThat(auth).isInstanceOf(BearerServerAuthConverter.BearerTokenAuthentication.class))
                    .verifyComplete();

        MockServerWebExchange noHeader = MockServerWebExchange.from(MockServerHttpRequest.get("/api/rx/test").build());
        StepVerifier.create(converter.convert(noHeader)).verifyComplete();

        MockServerWebExchange wrongHeader = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/rx/test")
                                     .header(HttpHeaders.AUTHORIZATION, "Basic abc123")
                                     .build());
        StepVerifier.create(converter.convert(wrongHeader)).verifyComplete();
    }

    @Test
    @DisplayName("JwtReactiveAuthManager should handle missing roles claim")
    void jwtManagerHandlesNullRoles() {
        Claims claims = mock(Claims.class);
        when(jwtService.parse("token")).thenReturn(claims);
        when(claims.getSubject()).thenReturn("alice");
        when(claims.get("roles", List.class)).thenReturn(null);

        Authentication bearer = new BearerServerAuthConverter.BearerTokenAuthentication("token");
        SecurityConfig.JwtReactiveAuthManager authManager = new SecurityConfig.JwtReactiveAuthManager(jwtService);

        StepVerifier.create(authManager.authenticate(bearer))
                    .assertNext(auth -> assertThat(auth.getAuthorities()).isEmpty())
                    .verifyComplete();
    }

    @Test
    @DisplayName("JwtReactiveAuthManager should keep ROLE_ prefix when present")
    void jwtManagerKeepsPrefixedRoles() {
        Claims claims = mock(Claims.class);
        when(jwtService.parse("pref")).thenReturn(claims);
        when(claims.getSubject()).thenReturn("bob");
        when(claims.get("roles", List.class)).thenReturn(List.of("ROLE_ADMIN"));

        Authentication bearer = new BearerServerAuthConverter.BearerTokenAuthentication("pref");
        SecurityConfig.JwtReactiveAuthManager authManager = new SecurityConfig.JwtReactiveAuthManager(jwtService);

        StepVerifier.create(authManager.authenticate(bearer))
                    .assertNext(auth -> assertThat(auth.getAuthorities().stream()
                                                       .map(GrantedAuthority::getAuthority)
                                                       .toList())
                            .containsExactly("ROLE_ADMIN"))
                    .verifyComplete();
    }
}
