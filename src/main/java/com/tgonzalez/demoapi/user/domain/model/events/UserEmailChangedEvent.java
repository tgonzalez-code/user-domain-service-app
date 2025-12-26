package com.tgonzalez.demoapi.user.domain.model.events;

import com.tgonzalez.demoapi.user.domain.valueobjects.Email;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserId;
import java.time.Instant;

public record UserEmailChangedEvent(UserId id, Email previousEmail, Email newEmail,
                                    Instant occurredOn) implements DomainEvent {
    public UserEmailChangedEvent {
        if (occurredOn == null) {
            occurredOn = Instant.now();
        }
    }
}
