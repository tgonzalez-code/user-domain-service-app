package com.tgonzalez.demoapi.user.application.mapper;

import com.tgonzalez.demoapi.user.domain.model.entities.User;
import com.tgonzalez.demoapi.user.domain.ports.inbound.UserServicePort;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Objects;

@Service
public class UserServiceReactiveAdapter {
    private final UserServicePort delegate;

    public UserServiceReactiveAdapter(final UserServicePort delegate) {
        this.delegate = Objects.requireNonNull(delegate);
    }

    public Mono<User> createUser(final String name, final String email) {
        return delegate.createUser(name, email);
    }

    public Mono<User> getUserById(final Long id) {
        return delegate.getUserById(id);
    }

    public Flux<User> getAllUsers() {
        return delegate.getAllUsers();
    }
}
