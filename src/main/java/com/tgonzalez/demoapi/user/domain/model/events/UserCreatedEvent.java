package com.tgonzalez.demoapi.user.domain.model.events;

import com.tgonzalez.demoapi.user.domain.valueobjects.Email;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserId;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserName;
import java.time.Instant;

public record UserCreatedEvent(UserId id, UserName name, Email email, Instant occurredOn) implements DomainEvent {
    public UserCreatedEvent {
        if (occurredOn == null) {
            occurredOn = Instant.now();
        }
    }
}
