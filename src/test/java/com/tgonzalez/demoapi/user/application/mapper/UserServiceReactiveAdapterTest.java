package com.tgonzalez.demoapi.user.application.mapper;

import com.tgonzalez.demoapi.user.domain.model.entities.User;
import com.tgonzalez.demoapi.user.domain.valueobjects.Email;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserId;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserName;
import com.tgonzalez.demoapi.user.domain.ports.inbound.UserServicePort;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceReactiveAdapterTest {

    @Mock
    private UserServicePort delegate;

    private UserServiceReactiveAdapter adapter;
    private User user;

    @BeforeEach
    void setup() {
        adapter = new UserServiceReactiveAdapter(delegate);
        user = new User(new UserId(1L), new UserName("Alice"), new Email("alice@example.com"), LocalDateTime.now());
    }

    @Test
    @DisplayName("createUser delegates to port")
    void createUser() {
        when(delegate.createUser(any(), any())).thenReturn(Mono.just(user));

        StepVerifier.create(adapter.createUser("Alice", "alice@example.com"))
                    .expectNext(user)
                    .verifyComplete();
    }

    @Test
    @DisplayName("getAllUsers adapts list to flux")
    void getAllUsers() {
        when(delegate.getAllUsers()).thenReturn(Flux.just(user));

        StepVerifier.create(adapter.getAllUsers())
                    .expectNext(user)
                    .verifyComplete();
    }

    @Test
    @DisplayName("getUserById delegates to port")
    void getUserById() {
        when(delegate.getUserById(1L)).thenReturn(Mono.just(user));

        StepVerifier.create(adapter.getUserById(1L))
                    .expectNext(user)
                    .verifyComplete();
    }
}
