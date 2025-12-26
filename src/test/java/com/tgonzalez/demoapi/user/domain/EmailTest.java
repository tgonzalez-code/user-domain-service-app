package com.tgonzalez.demoapi.user.domain;

import com.tgonzalez.demoapi.user.domain.valueobjects.Email;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EmailTest {

    @Test
    void shouldNormalizeAndExposeDomain() {
        Email email = new Email("Alice@Example.com");

        assertThat(email.value()).isEqualTo("alice@example.com");
        assertThat(email.domain()).isEqualTo("example.com");
    }

    @Test
    void shouldRejectBlank() {
        assertThrows(IllegalArgumentException.class, () -> new Email("  "));
    }

    @Test
    void shouldRejectInvalidFormat() {
        assertThrows(IllegalArgumentException.class, () -> new Email("not-an-email"));
    }
}
