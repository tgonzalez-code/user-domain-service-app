package com.tgonzalez.demoapi.user.infrastructure.reactive.webflux;

import com.tgonzalez.demoapi.user.domain.model.entities.User;
import com.tgonzalez.demoapi.user.domain.valueobjects.Email;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserId;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserName;
import com.tgonzalez.demoapi.user.domain.ports.inbound.UserServicePort;
import com.tgonzalez.demoapi.user.infrastructure.reactive.webflux.dto.CreateUserRequest;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserReactiveControllerTest {

    @Mock
    private UserServicePort userService;

    @InjectMocks
    private UserReactiveController controller;

    private WebTestClient client;
    private User sampleUser;

    @BeforeEach
    void setup() {
        client = WebTestClient.bindToController(controller).build();
        sampleUser = new User(new UserId(1L), new UserName("Alice"), new Email("alice@example.com"), LocalDateTime.now());
    }

    @Test
    @DisplayName("POST /api/rx/users should create user")
    void createUser() {
        when(userService.createUser(eq("Alice"), eq("alice@example.com"))).thenReturn(Mono.just(sampleUser));

        client.post()
              .uri("/api/rx/users")
              .bodyValue(new CreateUserRequest("Alice", "alice@example.com"))
              .exchange()
              .expectStatus().isCreated()
              .expectBody()
              .jsonPath("$.id").isEqualTo(sampleUser.id().value().intValue())
              .jsonPath("$.email").isEqualTo("alice@example.com");
    }

    @Test
    @DisplayName("GET /api/rx/users/{id} should return user")
    void getUserById() {
        when(userService.getUserById(1L)).thenReturn(Mono.just(sampleUser));

        client.get()
              .uri("/api/rx/users/{id}", 1)
              .exchange()
              .expectStatus().isOk()
              .expectBody()
              .jsonPath("$.name").isEqualTo("Alice");
    }

    @Test
    @DisplayName("GET /api/rx/users should list users")
    void getAllUsers() {
        when(userService.getAllUsers()).thenReturn(Flux.just(sampleUser));

        client.get()
              .uri("/api/rx/users")
              .exchange()
              .expectStatus().isOk()
              .expectBody()
              .jsonPath("$[0].email").isEqualTo("alice@example.com");
    }

    @Test
    @DisplayName("GET /api/rx/users should return null id when missing")
    void getAllUsers_withoutId() {
        User userWithoutId = new User(null, new UserName("NoId"), new Email("noid@example.com"), LocalDateTime.now());
        when(userService.getAllUsers()).thenReturn(Flux.just(userWithoutId));

        client.get()
              .uri("/api/rx/users")
              .exchange()
              .expectStatus().isOk()
              .expectBody()
              .jsonPath("$[0].id").isEqualTo(null);
    }

    @Test
    @DisplayName("GET /api/rx/users/filter should delegate to service")
    void filterUsers() {
        when(userService.filterAndSortUsers(any(), eq(true))).thenReturn(Flux.just(sampleUser));

        client.get()
              .uri(uriBuilder -> uriBuilder.path("/api/rx/users/filter")
                                           .queryParam("domain", "example.com")
                                           .queryParam("asc", "true")
                                           .build())
              .exchange()
              .expectStatus().isOk()
              .expectBody()
              .jsonPath("$[0].name").isEqualTo("Alice");
    }

    @Test
    @DisplayName("GET /api/rx/users/filter should support descending sorting flag")
    void filterUsersDescending() {
        when(userService.filterAndSortUsers(any(), eq(false))).thenReturn(Flux.just(sampleUser));

        client.get()
              .uri(uriBuilder -> uriBuilder.path("/api/rx/users/filter")
                                           .queryParam("domain", "example.com")
                                           .queryParam("asc", "false")
                                           .build())
              .exchange()
              .expectStatus().isOk()
              .expectBody()
              .jsonPath("$[0].name").isEqualTo("Alice");
    }
}
