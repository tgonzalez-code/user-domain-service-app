package com.tgonzalez.demoapi.user.domain;

import com.tgonzalez.demoapi.user.domain.model.entities.User;
import com.tgonzalez.demoapi.user.domain.valueobjects.Email;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserId;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {
    @Test
    void shouldCreateUserCorrectly() {
        // Arrange
        var name = "Tomás";
        var email = "tomas@example.com";

        // Act
        User user = User.create(new UserName(name), new Email(email));

        // Assert
        assertNotNull(user);
        assertEquals(name, user.name().value());
        assertEquals(email, user.email().value());
    }

    @Test
    void shouldThrowExceptionWhenNameIsNull() {
        assertThrows(NullPointerException.class, () -> new UserName(null));
    }

    @Test
    void shouldThrowExceptionWhenNameIsBlank() {
        assertThrows(IllegalArgumentException.class, () -> {
            new UserName("");
        });
    }

    @Test
    void shouldThrowExceptionWhenEmailIsNull() {
        assertThrows(NullPointerException.class, () -> {
            new Email(null);
        });
    }

    @Test
    void shouldThrowExceptionWhenEmailIsBlank() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Email("");
        });
    }

    @Test
    void shouldThrowExceptionWhenEmailIsNotValid() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Email("email.invalido");
        });
    }

    @Test
    void shouldThrowExceptionWhenDateCreatedIsNull() {
        assertThrows(NullPointerException.class, () -> {
            User.reconstruct(null, new UserName("Tomas"), new Email("tomas@example.com"), null);
        });
    }

    @Test
    void shouldRenameUser() {
        User user = User.reconstruct(new UserId(1L), new UserName("Alice"), new Email("alice@example.com"), LocalDateTime.now());

        User renamed = user.rename(new UserName("Bob"));

        assertEquals("Bob", renamed.name().value());
        assertEquals(user.email(), renamed.email());
    }

    @Test
    void shouldChangeEmail() {
        User user = User.reconstruct(new UserId(1L), new UserName("Alice"), new Email("alice@example.com"), LocalDateTime.now());

        User updated = user.changeEmail(new Email("new@example.com"));

        assertEquals("new@example.com", updated.email().value());
        assertEquals(user.name(), updated.name());
    }

    @Test
    void shouldFailWhenRenameWithNull() {
        User user = User.reconstruct(new UserId(1L), new UserName("Alice"), new Email("alice@example.com"), LocalDateTime.now());

        assertThrows(NullPointerException.class, () -> user.rename(null));
    }

    @Test
    void shouldFailWhenChangeEmailWithNull() {
        User user = User.reconstruct(new UserId(1L), new UserName("Alice"), new Email("alice@example.com"), LocalDateTime.now());

        assertThrows(NullPointerException.class, () -> user.changeEmail(null));
    }
}
