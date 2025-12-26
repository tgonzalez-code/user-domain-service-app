package com.tgonzalez.demoapi.user.domain.model.events;

import java.time.Instant;

public interface DomainEvent {
    Instant occurredOn();
}
