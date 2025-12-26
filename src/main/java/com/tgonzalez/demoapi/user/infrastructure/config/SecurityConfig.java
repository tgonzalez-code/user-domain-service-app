package com.tgonzalez.demoapi.user.infrastructure.config;

import com.tgonzalez.demoapi.user.infrastructure.security.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.AuthenticationWebFilter;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;
import org.springframework.security.web.server.util.matcher.ServerWebExchangeMatchers;
import reactor.core.publisher.Mono;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;
import java.util.List;

@Slf4j
@Configuration
@EnableWebFluxSecurity
@EnableReactiveMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    @Qualifier("jwtAuthManager")
    private final JwtReactiveAuthManager jwtAuthManager; // solo para JWT

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(final ServerHttpSecurity http) {

        final var jwtFilter = new AuthenticationWebFilter(jwtAuthManager);

        jwtFilter.setRequiresAuthenticationMatcher(
                ServerWebExchangeMatchers.pathMatchers("/api/rx/**"));

        jwtFilter.setServerAuthenticationConverter(new BearerServerAuthConverter());

        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .securityContextRepository(NoOpServerSecurityContextRepository.getInstance())
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .authorizeExchange(ex -> ex
                        .pathMatchers("/api/auth/**", "/actuator/**").permitAll() // login público
                        //.pathMatchers("/api/rx/**").authenticated()
                        .anyExchange().authenticated())
                .addFilterAt(jwtFilter, SecurityWebFiltersOrder.AUTHENTICATION)
                .build();
    }

    static class JwtReactiveAuthManager implements ReactiveAuthenticationManager {
        private final JwtService jwtService;

        JwtReactiveAuthManager(final JwtService jwtService) {
            this.jwtService = jwtService;
        }

        @Bean(name = "jwtAuthManager")
        @Primary
        ReactiveAuthenticationManager jwtAuthManager(final JwtService jwtService) {
            return new JwtReactiveAuthManager(jwtService);
        }

        @Override
        public Mono<Authentication> authenticate(final Authentication authentication) {
            if (!(authentication instanceof BearerServerAuthConverter.BearerTokenAuthentication bearer)) {
                return Mono.empty();
            }
            final String token = bearer.getToken();

            return Mono.<Authentication>fromCallable(() -> {
                final Claims claims = jwtService.parse(token);
                final var subject = claims.getSubject();

                List<String> roles = claims.get("roles", List.class);
                if (roles == null) {
                    roles = List.of();
                }

                final Collection<? extends GrantedAuthority> authorities = roles.stream()
                                                                          .map(r -> r.startsWith("ROLE_") ? r :
                                                                                  "ROLE_" + r)
                                                                          .map(SimpleGrantedAuthority::new)
                                                                          .toList();

                return new UsernamePasswordAuthenticationToken(subject, token, authorities);
            }).onErrorMap(JwtException.class, e -> new BadCredentialsException("Invalid JWT", e));
        }

    }
}
