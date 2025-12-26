package com.tgonzalez.demoapi.user.infrastructure.in.web;

import com.tgonzalez.demoapi.user.infrastructure.security.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final ReactiveAuthenticationManager loginAuthManager;
    private final JwtService jwtService;

    @Autowired
    public AuthController(@Qualifier("loginAuthManager") final ReactiveAuthenticationManager loginAuthManager,
                          final JwtService jwtService) {
        this.loginAuthManager = loginAuthManager;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public Mono<Map<String, String>> login(@RequestBody final Mono<LoginRequest> body) {
        return body.flatMap(req -> {
            log.info("Using loginAuthManager bean={}@{}", loginAuthManager.getClass().getSimpleName(),
                    Integer.toHexString(System.identityHashCode(loginAuthManager)));
            log.info("Auth attempt user={}", req.username());
            return loginAuthManager.authenticate(
                                           new UsernamePasswordAuthenticationToken(req.username(), req.password()))
                                   .switchIfEmpty(Mono.defer(() -> {
                                       log.warn("Auth failed (no result) user={}", req.username());
                                       return Mono.error(new BadCredentialsException("Invalid credentials"));
                                   }))
                                   .doOnNext(auth -> log.info("Auth manager returned authentication user={}",
                                           auth.getName()))
                                   .doOnError(
                                           e -> log.warn("Auth failed user={} msg={}", req.username(), e.getMessage()))
                                   .map(auth -> {
                                       final String token = jwtService.generateToken(auth.getName());
                                       log.info("Auth success user={}", req.username());
                                       return Map.of("token", token);
                                   });
        });
    }

    public record LoginRequest(String username, String password) {
    }
}
