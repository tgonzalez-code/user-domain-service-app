package com.tgonzalez.demoapi.user.domain.ports.outbound;

import com.tgonzalez.demoapi.user.domain.model.entities.User;
import com.tgonzalez.demoapi.user.domain.valueobjects.Email;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserId;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface UserRepositoryPort {
    Mono<Boolean> existsByEmail(Email email);
    Mono<User> findById(UserId id);
    Mono<User> findByEmail(Email email);
    Mono<User> save(User user);
    Flux<User> findAll();
    Flux<User> findByDomain(String domain);
}
