package com.tgonzalez.demoapi.user.domain;

import com.tgonzalez.demoapi.user.domain.valueobjects.UserName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserNameTest {

    @Test
    void shouldTrimAndKeepValue() {
        UserName name = new UserName("  Alice  ");
        assertThat(name.value()).isEqualTo("Alice");
    }

    @Test
    void shouldRejectBlank() {
        assertThrows(IllegalArgumentException.class, () -> new UserName("   "));
    }

    @Test
    void shouldRejectTooLong() {
        String longName = "A".repeat(121);
        assertThrows(IllegalArgumentException.class, () -> new UserName(longName));
    }
}
