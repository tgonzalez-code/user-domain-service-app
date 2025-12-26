package com.tgonzalez.demoapi.user.infrastructure.reactive.webflux.dto;

public record CreateUserResponse(
        Long id,
        String name,
        String email
) { }
