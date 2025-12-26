package com.tgonzalez.demoapi.user.infrastructure.persistence.r2dbc.adapter;

import com.tgonzalez.demoapi.user.domain.model.entities.User;
import com.tgonzalez.demoapi.user.domain.valueobjects.Email;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserId;
import com.tgonzalez.demoapi.user.domain.ports.outbound.UserRepositoryPort;
import com.tgonzalez.demoapi.user.infrastructure.persistence.r2dbc.mapper.UserMapper;
import com.tgonzalez.demoapi.user.infrastructure.persistence.r2dbc.repository.UserRepository;

import org.springframework.stereotype.Repository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Repository
public class UserRepositoryAdapter implements UserRepositoryPort {
    private final UserRepository userRepository;
    private static final String DEFAULT_ERROR_MESSAGE = "Error processing user operation";

    public UserRepositoryAdapter(final UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    @Override
    public Mono<Boolean> existsByEmail(final Email email) {
        return userRepository.existsByEmail(email.value())
                             .onErrorResume(ex -> {
                                 log.error("Error checking email existence: {}", ex.getMessage());
                                 return Mono.error(new RuntimeException(DEFAULT_ERROR_MESSAGE));
                             });
    }
    @Override
    public Mono<User> findById(final UserId id) {
        return userRepository.findById(id.value())
                             .map(UserMapper::mapToDomain)
                             .onErrorResume(ex -> {
                                 log.error("Error finding user by id {}: {}", id, ex.getMessage());
                                 return Mono.error(new RuntimeException(DEFAULT_ERROR_MESSAGE));
                             });
    }

    @Override
    public Mono<User> findByEmail(final Email email) {
        return userRepository.findByEmail(email.value())
                             .map(UserMapper::mapToDomain)
                             .onErrorResume(ex -> {
                                 log.error("Error finding user by email {}: {}", email, ex.getMessage());
                                 return Mono.error(new RuntimeException(DEFAULT_ERROR_MESSAGE));
                             });
    }
    @Override
    public Mono<User> save(final User user) {
        return userRepository.save(UserMapper.mapToEntity(user))
                             .map(UserMapper::mapToDomain)
                             .switchIfEmpty(Mono.error(new RuntimeException(DEFAULT_ERROR_MESSAGE)))
                             .onErrorResume(ex -> {
                                 log.error("Error saving user: {}", ex.getMessage());
                                 return Mono.error(new RuntimeException(DEFAULT_ERROR_MESSAGE));
                             });
    }
    @Override
    public Flux<User> findAll() {
        return userRepository.findAll()
                             .map(UserMapper::mapToDomain)
                             .onErrorResume(ex -> {
                                 log.error("Error retrieving all users: {}", ex.getMessage());
                                 return Flux.error(new RuntimeException(DEFAULT_ERROR_MESSAGE));
                             });
    }

    @Override
    public Flux<User> findByDomain(final String domain) {
        if (domain == null || domain.isBlank()) {
            return Flux.empty();
        }

        final String emailDomain = domain.startsWith("@") ? domain : "@" + domain;

        return userRepository.findByEmailEndingWithIgnoreCase(emailDomain)
                             .map(UserMapper::mapToDomain)
                             .onErrorResume(ex -> {
                                 log.error("Error finding users by domain: {}", ex.getMessage());
                                 return Flux.error(new RuntimeException(DEFAULT_ERROR_MESSAGE));
                             });
    }

}
