package com.tgonzalez.demoapi.user.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.MapReactiveUserDetailsService;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import reactor.core.publisher.Mono;
import org.springframework.security.core.Authentication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Configuration
public class AuthConfig {
    private static final Logger log = LoggerFactory.getLogger(AuthConfig.class);

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    public ReactiveUserDetailsService reactiveUserDetailsService(final PasswordEncoder enc) {
        final var admin = User.withUsername("tomas")
                              .passwordEncoder(enc::encode)
                              .password("changeme123")
                              .roles("ADMIN")
                              .build();
        final var viewer = User.withUsername("viewer")
                               .passwordEncoder(enc::encode)
                               .password("viewer123")
                               .roles("VIEWER")
                               .build();
        return new MapReactiveUserDetailsService(admin, viewer);
    }

    @Bean(name = "loginAuthManager")
    public ReactiveAuthenticationManager loginAuthManager(final ReactiveUserDetailsService uds,
                                                          final PasswordEncoder enc) {
        log.info("Creating loginAuthManager with uds={}@{} encoder={}@{}",
                uds.getClass().getSimpleName(), Integer.toHexString(System.identityHashCode(uds)),
                enc.getClass().getSimpleName(), Integer.toHexString(System.identityHashCode(enc)));
        return authentication -> uds.findByUsername(authentication.getName())
                                    .doOnSubscribe(sub -> log.info("AuthManager lookup user={}",
                                            authentication.getName()))
                                    .switchIfEmpty(Mono.error(new BadCredentialsException("User not found: "
                                            + authentication.getName())))
                                    .flatMap(user -> {
                                        final String raw = String.valueOf(authentication.getCredentials());
                                        if (!enc.matches(raw, user.getPassword())) {
                                            log.warn("AuthManager password mismatch user={}", authentication.getName());
                                            return Mono.error(new BadCredentialsException("Invalid credentials"));
                                        }
                                        log.info("AuthManager authenticated user={}", authentication.getName());
                                        return Mono.just((Authentication) new UsernamePasswordAuthenticationToken(
                                                user.getUsername(),
                                                authentication.getCredentials(),
                                                user.getAuthorities()));
                                    })
                                    .doOnError(
                                            e -> log.warn("AuthManager error user={} msg={}", authentication.getName(),
                                                    e.getMessage()));
    }
}
