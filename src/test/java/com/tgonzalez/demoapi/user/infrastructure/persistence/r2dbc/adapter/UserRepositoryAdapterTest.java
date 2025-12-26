package com.tgonzalez.demoapi.user.infrastructure.persistence.r2dbc.adapter;

import com.tgonzalez.demoapi.user.domain.model.entities.User;
import com.tgonzalez.demoapi.user.domain.valueobjects.Email;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserId;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserName;
import com.tgonzalez.demoapi.user.infrastructure.persistence.r2dbc.entity.UserEntity;
import com.tgonzalez.demoapi.user.infrastructure.persistence.r2dbc.repository.UserRepository;
import java.time.LocalDateTime;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserRepositoryAdapterTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserRepositoryAdapter adapter;

    private UserEntity entity;
    private User domain;

    @BeforeEach
    void setup() {
        LocalDateTime created = LocalDateTime.now();
        entity = new UserEntity(1L, "Alice", "alice@example.com", created);
        domain = new User(new UserId(1L), new UserName("Alice"), new Email("alice@example.com"), created);
    }

    @Test
    @DisplayName("existsByEmail should return result from repository")
    void existsByEmail_ok() {
        when(userRepository.existsByEmail("alice@example.com")).thenReturn(Mono.just(true));

        StepVerifier.create(adapter.existsByEmail(new Email("alice@example.com")))
                    .expectNext(true)
                    .verifyComplete();
    }

    @Test
    @DisplayName("existsByEmail should map repository errors")
    void existsByEmail_error() {
        when(userRepository.existsByEmail("alice@example.com")).thenReturn(Mono.error(new RuntimeException("db")));

        StepVerifier.create(adapter.existsByEmail(new Email("alice@example.com")))
                    .expectErrorMatches(ex -> ex.getMessage().contains("Error processing user operation"))
                    .verify();
    }

    @Test
    @DisplayName("findById should map entity to domain")
    void findById_ok() {
        when(userRepository.findById(1L)).thenReturn(Mono.just(entity));

        StepVerifier.create(adapter.findById(new UserId(1L)))
                    .expectNextMatches(u -> u.id().equals(new UserId(1L)) && u.email().value().equals("alice@example.com"))
                    .verifyComplete();
    }

    @Test
    @DisplayName("findById should map repository errors")
    void findById_error() {
        when(userRepository.findById(1L)).thenReturn(Mono.error(new RuntimeException("db")));

        StepVerifier.create(adapter.findById(new UserId(1L)))
                    .expectErrorMatches(ex -> ex.getMessage().contains("Error processing user operation"))
                    .verify();
    }

    @Test
    @DisplayName("findAll should map all entities")
    void findAll_ok() {
        when(userRepository.findAll()).thenReturn(Flux.just(entity));

        StepVerifier.create(adapter.findAll())
                    .expectNext(domain)
                    .verifyComplete();
    }

    @Test
    @DisplayName("findAll should map repository errors")
    void findAll_error() {
        when(userRepository.findAll()).thenReturn(Flux.error(new RuntimeException("boom")));

        StepVerifier.create(adapter.findAll())
                    .expectErrorMatches(ex -> ex.getMessage().contains("Error processing user operation"))
                    .verify();
    }

    @Test
    @DisplayName("findByDomain should return empty when domain blank")
    void findByDomain_blank() {
        StepVerifier.create(adapter.findByDomain(" "))
                    .verifyComplete();
    }

    @Test
    @DisplayName("findByDomain should return empty when domain is null")
    void findByDomain_null() {
        StepVerifier.create(adapter.findByDomain(null))
                    .verifyComplete();
    }

    @Test
    @DisplayName("findByDomain should prepend @ when needed")
    void findByDomain_ok() {
        when(userRepository.findByEmailEndingWithIgnoreCase("@example.com")).thenReturn(Flux.just(entity));

        StepVerifier.create(adapter.findByDomain("example.com"))
                    .expectNext(domain)
                    .verifyComplete();
    }

    @Test
    @DisplayName("findByDomain should accept domains already prefixed with @")
    void findByDomain_withAtPrefix() {
        when(userRepository.findByEmailEndingWithIgnoreCase("@example.com")).thenReturn(Flux.just(entity));

        StepVerifier.create(adapter.findByDomain("@example.com"))
                    .expectNext(domain)
                    .verifyComplete();
    }

    @Test
    @DisplayName("findByDomain should map repository errors")
    void findByDomain_error() {
        when(userRepository.findByEmailEndingWithIgnoreCase("@example.com"))
                .thenReturn(Flux.error(new RuntimeException("db error")));

        StepVerifier.create(adapter.findByDomain("example.com"))
                    .expectErrorMatches(ex -> ex.getMessage().contains("Error processing user operation"))
                    .verify();
    }

    @Test
    @DisplayName("save should return mapped domain")
    void save_ok() {
        when(userRepository.save(any(UserEntity.class))).thenReturn(Mono.just(entity));

        StepVerifier.create(adapter.save(domain))
                    .expectNext(domain)
                    .verifyComplete();
    }

    @Test
    @DisplayName("save should fail when repository returns empty")
    void save_empty() {
        when(userRepository.save(any(UserEntity.class))).thenReturn(Mono.empty());

        StepVerifier.create(adapter.save(domain))
                    .expectErrorMatches(ex -> ex.getMessage().contains("Error processing user operation"))
                    .verify();
    }

    @Test
    @DisplayName("save should map repository errors")
    void save_error() {
        when(userRepository.save(any(UserEntity.class))).thenReturn(Mono.error(new RuntimeException("fail")));

        StepVerifier.create(adapter.save(domain))
                    .expectErrorMatches(ex -> ex.getMessage().contains("Error processing user operation"))
                    .verify();
    }

    @Test
    @DisplayName("findByEmail should map entity and propagate errors")
    void findByEmail_error() {
        when(userRepository.findByEmail(eq("alice@example.com"))).thenReturn(Mono.error(new RuntimeException("db error")));

        StepVerifier.create(adapter.findByEmail(new Email("alice@example.com")))
                    .expectErrorMatches(ex -> ex.getMessage().contains("Error processing user operation"))
                    .verify();
    }
}
