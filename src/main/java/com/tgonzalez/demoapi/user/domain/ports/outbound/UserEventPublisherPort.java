package com.tgonzalez.demoapi.user.domain.ports.outbound;

import com.tgonzalez.demoapi.user.domain.model.events.DomainEvent;

public interface UserEventPublisherPort {
    void publish(DomainEvent event);
}
