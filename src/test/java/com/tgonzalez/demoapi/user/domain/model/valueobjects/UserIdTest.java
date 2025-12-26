package com.tgonzalez.demoapi.user.domain.model.valueobjects;

import com.tgonzalez.demoapi.user.domain.valueobjects.UserId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.assertj.core.api.Assertions.assertThat;

class UserIdTest {

    @Test
    @DisplayName("should allow null and expose isPresent false")
    void nullIdAllowed() {
        UserId id = new UserId(null);
        assertThat(id.isPresent()).isFalse();
    }

    @Test
    @DisplayName("should mark id present when value provided")
    void positiveIdPresent() {
        UserId id = new UserId(5L);
        assertThat(id.isPresent()).isTrue();
    }

    @Test
    @DisplayName("should throw when non-positive")
    void nonPositive() {
        assertThrows(IllegalArgumentException.class, () -> new UserId(0L));
    }
}
