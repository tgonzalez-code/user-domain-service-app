package com.tgonzalez.demoapi.user.infrastructure.config;

import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.server.authentication.ServerAuthenticationConverter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

public class BearerServerAuthConverter implements ServerAuthenticationConverter {
    @Override
    public Mono<Authentication> convert(final ServerWebExchange exchange) {
        return Mono.justOrEmpty(exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION))
                .filter(h -> h.startsWith("Bearer "))
                .map(h -> h.substring(7))
                .map(BearerTokenAuthentication::new);
    }

    static final class BearerTokenAuthentication extends AbstractAuthenticationToken {
        private static final long serialVersionUID = 1L;
        private final String token;
        BearerTokenAuthentication(final String token) { super(null); this.token = token; setAuthenticated(false); }
        @Override public Object getCredentials() { return token; } // expose token as credentials for auth manager
        @Override public Object getPrincipal() { return null; }
        String getToken() { return token; }
    }
}
