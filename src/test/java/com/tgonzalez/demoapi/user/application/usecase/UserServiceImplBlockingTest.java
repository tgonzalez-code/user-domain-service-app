package com.tgonzalez.demoapi.user.application.usecase;

import com.tgonzalez.demoapi.user.domain.exception.UserNotFoundException;
import com.tgonzalez.demoapi.user.domain.model.entities.User;
import com.tgonzalez.demoapi.user.domain.valueobjects.Email;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserId;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserName;
import com.tgonzalez.demoapi.user.domain.ports.outbound.UserEventPublisherPort;
import com.tgonzalez.demoapi.user.domain.ports.outbound.UserRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplBlockingTest {
    @Mock
    private UserRepositoryPort userRepository;
    @Mock
    private UserEventPublisherPort userEventPublisher;

    @InjectMocks
    private UserServiceImpl userService;

    private User sampleUser;

    @BeforeEach
    void setup() {
        sampleUser = new User(new UserId(1L), new UserName("Tomás"), new Email("tomas@example.com"), LocalDateTime.now());
    }
    @Test
    @DisplayName("createUser() debería guardar usuario nuevo y publicar evento")
    void createUser_ok() {
        // Arrange
        when(userRepository.existsByEmail(any(Email.class))).thenReturn(Mono.just(false));
        when(userRepository.save(any(User.class))).thenReturn(Mono.just(sampleUser));

        // Act
        User result = userService.createUser("Tomás", "tomas@example.com").block();

        // Assert
        assertThat(result)
                .isNotNull()
                .extracting(user -> user.email().value())
                .isEqualTo("tomas@example.com");

        verify(userRepository).existsByEmail(argThat(email -> email.value().equals("tomas@example.com")));
        verify(userRepository).save(any(User.class));
        verify(userEventPublisher).publish(any());
    }

    @Test
    @DisplayName("createUser() debería lanzar excepción si el email ya existe")
    void createUser_emailAlreadyExists_throwsException() {
        // Arrange
        when(userRepository.existsByEmail(any(Email.class))).thenReturn(Mono.just(true));

        // Act + Assert
        assertThatThrownBy(() -> userService.createUser("Tomás", "tomas@example.com").block())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Email already in use");

        verify(userRepository, never()).save(any());
        verify(userEventPublisher, never()).publish(any());
    }

    // -------------------------------------------------
    // ✅ GET BY ID
    // -------------------------------------------------
    @Test
    @DisplayName("getUserById() debería devolver el usuario si existe")
    void getUserById_ok() {
        // Arrange
        when(userRepository.findById(any(UserId.class))).thenReturn(Mono.just(sampleUser));

        // Act
        User result = userService.getUserById(1L).block();

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.id().value()).isEqualTo(1L);

        verify(userRepository).findById(new UserId(1L));
    }

    @Test
    @DisplayName("getUserById() debería lanzar UserNotFoundException si no existe")
    void getUserById_notFound_throwsException() {
        // Arrange
        when(userRepository.findById(any(UserId.class))).thenReturn(Mono.empty());

        // Act + Assert
        assertThatThrownBy(() -> userService.getUserById(999L).block())
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("999");

        verify(userRepository).findById(new UserId(999L));
    }
    @Test
    @DisplayName("getAllUsers() debería devolver lista de usuarios")
    void getAllUsers_ok() {
        // Arrange

        var users = List.of(
                new User(new UserId(1L), new UserName("Tomas"), new Email("tomas@gmail.com"), LocalDateTime.now()),
                new User(new UserId(2L), new UserName("Tomas 2"), new Email("tomas@gmail.com"), LocalDateTime.now()),
                new User(new UserId(3L), new UserName("Tomas 3"), new Email("tomas@gmail.com"), LocalDateTime.now())
        );
        when(userRepository.findAll()).thenReturn(Flux.fromIterable(users));

        // Act
        List<User> result = userService.getAllUsers().collectList().block();
        // Assert
        assertThat(result)
                .isNotEmpty()
                .hasSize(3);

        verify(userRepository).findAll();
    }
}
