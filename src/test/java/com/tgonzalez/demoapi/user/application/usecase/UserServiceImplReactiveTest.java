package com.tgonzalez.demoapi.user.application.usecase;

import com.tgonzalez.demoapi.user.domain.exception.UserNotFoundException;
import com.tgonzalez.demoapi.user.domain.model.entities.User;
import com.tgonzalez.demoapi.user.domain.valueobjects.Email;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserId;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserName;
import com.tgonzalez.demoapi.user.domain.ports.outbound.UserEventPublisherPort;
import com.tgonzalez.demoapi.user.domain.ports.outbound.UserRepositoryPort;
import java.time.LocalDateTime;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplReactiveTest {
    @Mock
    private UserRepositoryPort userRepository;
    @Mock
    private UserEventPublisherPort userEventPublisher;

    @InjectMocks
    private UserServiceImpl userService;

    private User sampleUser;

    @BeforeEach
    void setup() {
        sampleUser = new User(new UserId(1L), new UserName("Alice"), new Email("alice@example.com"), LocalDateTime.now());
    }

    @Test
    @DisplayName("createUser should save and publish event")
    void createUser_ok() {
        when(userRepository.existsByEmail(any(Email.class))).thenReturn(Mono.just(false));
        when(userRepository.save(any(User.class))).thenReturn(Mono.just(sampleUser));

        StepVerifier.create(userService.createUser("Alice", "alice@example.com"))
                    .expectNext(sampleUser)
                    .verifyComplete();

        verify(userRepository).save(any(User.class));
        verify(userEventPublisher).publish(any());
    }

    @Test
    @DisplayName("createUser should fail when email exists")
    void createUser_emailExists() {
        when(userRepository.existsByEmail(any(Email.class))).thenReturn(Mono.just(true));

        StepVerifier.create(userService.createUser("Alice", "alice@example.com"))
                    .expectError(IllegalArgumentException.class)
                    .verify();

        verify(userRepository, never()).save(any());
        verify(userEventPublisher, never()).publish(any());
    }

    @Test
    @DisplayName("createUser should propagate error when save returns empty")
    void createUser_emptySave() {
        when(userRepository.existsByEmail(any(Email.class))).thenReturn(Mono.just(false));
        when(userRepository.save(any(User.class))).thenReturn(Mono.empty());

        StepVerifier.create(userService.createUser("Alice", "alice@example.com"))
                    .expectError(RuntimeException.class)
                    .verify();
    }

    @Test
    @DisplayName("createUser should propagate repository errors")
    void createUser_errorOnSave() {
        when(userRepository.existsByEmail(any(Email.class))).thenReturn(Mono.just(false));
        when(userRepository.save(any(User.class))).thenReturn(Mono.error(new IllegalStateException("fail")));

        StepVerifier.create(userService.createUser("Alice", "alice@example.com"))
                    .expectError(IllegalStateException.class)
                    .verify();
    }

    @Test
    @DisplayName("getUserById should return user or error")
    void getUserById_cases() {
        when(userRepository.findById(new UserId(1L))).thenReturn(Mono.just(sampleUser));
        StepVerifier.create(userService.getUserById(1L))
                    .expectNext(sampleUser)
                    .verifyComplete();

        when(userRepository.findById(new UserId(2L))).thenReturn(Mono.empty());
        StepVerifier.create(userService.getUserById(2L))
                    .expectError(UserNotFoundException.class)
                    .verify();
    }

    @Test
    @DisplayName("filterAndSortUsers should filter by domain and sort")
    void filterAndSortUsers() {
        User bob = new User(new UserId(2L), new UserName("Bob"), new Email("bob@example.com"), LocalDateTime.now());
        when(userRepository.findAll()).thenReturn(Flux.just(sampleUser, bob));

        StepVerifier.create(userService.filterAndSortUsers("example.com", true))
                    .expectNext(sampleUser, bob)
                    .verifyComplete();
    }

    @Test
    @DisplayName("filterAndSortUsers should return empty when domain blank")
    void filterAndSortUsers_blankDomain() {
        StepVerifier.create(userService.filterAndSortUsers(" ", true))
                    .verifyComplete();
    }

    @Test
    @DisplayName("filterAndSortUsers should return empty when domain is null")
    void filterAndSortUsers_nullDomain() {
        StepVerifier.create(userService.filterAndSortUsers(null, true))
                    .verifyComplete();
    }

    @Test
    @DisplayName("filterAndSortUsers should support descending sorting")
    void filterAndSortUsers_descending() {
        User bob = new User(new UserId(2L), new UserName("Bob"), new Email("bob@example.com"), LocalDateTime.now());
        when(userRepository.findAll()).thenReturn(Flux.just(sampleUser, bob));

        StepVerifier.create(userService.filterAndSortUsers("example.com", false))
                    .expectNext(bob, sampleUser)
                    .verifyComplete();
    }

    @Test
    @DisplayName("filterAndSortUsers should accept domains prefixed with @")
    void filterAndSortUsers_withAtSymbol() {
        when(userRepository.findAll()).thenReturn(Flux.just(sampleUser));

        StepVerifier.create(userService.filterAndSortUsers("@example.com", true))
                    .expectNext(sampleUser)
                    .verifyComplete();
    }

    @Test
    @DisplayName("countUsersByDomain should aggregate counts")
    void countUsersByDomain() {
        when(userRepository.findAll()).thenReturn(Flux.just(sampleUser, sampleUser));

        StepVerifier.create(userService.countUsersByDomain())
                    .expectNext(Map.of("example.com", 2L))
                    .verifyComplete();
    }

    @Test
    @DisplayName("countUsersByDomain should return empty map when no users")
    void countUsersByDomain_empty() {
        when(userRepository.findAll()).thenReturn(Flux.empty());

        StepVerifier.create(userService.countUsersByDomain())
                    .expectNext(Map.of())
                    .verifyComplete();
    }
}
