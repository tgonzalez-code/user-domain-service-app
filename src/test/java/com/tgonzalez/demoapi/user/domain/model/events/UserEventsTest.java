package com.tgonzalez.demoapi.user.domain.model.events;

import com.tgonzalez.demoapi.user.domain.valueobjects.Email;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserId;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserName;
import java.time.Instant;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserEventsTest {

    @Test
    void userCreatedEventSetsOccurredOn() {
        UserCreatedEvent event = new UserCreatedEvent(new UserId(1L), new UserName("Alice"), new Email("alice@example.com"), null);
        assertThat(event.occurredOn()).isNotNull();
    }

    @Test
    void userCreatedEventKeepsProvidedTimestamp() {
        Instant now = Instant.now();
        UserCreatedEvent event = new UserCreatedEvent(new UserId(2L), new UserName("Bob"), new Email("bob@example.com"), now);
        assertThat(event.occurredOn()).isEqualTo(now);
    }

    @Test
    void userEmailChangedEventSetsOccurredOn() {
        UserEmailChangedEvent event = new UserEmailChangedEvent(new UserId(1L), new Email("old@example.com"), new Email("new@example.com"), null);
        assertThat(event.occurredOn()).isNotNull();
    }

    @Test
    void userEmailChangedEventKeepsProvidedTimestamp() {
        Instant now = Instant.now();
        UserEmailChangedEvent event = new UserEmailChangedEvent(new UserId(1L), new Email("old@example.com"), new Email("new@example.com"), now);
        assertThat(event.occurredOn()).isEqualTo(now);
    }
}
