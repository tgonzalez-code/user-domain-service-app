package com.tgonzalez.demoapi.user.infrastructure.messaging.kafka;

import com.tgonzalez.demoapi.user.domain.model.events.UserCreatedEvent;
import com.tgonzalez.demoapi.user.domain.valueobjects.Email;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserId;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserName;
import com.tgonzalez.demoapi.user.infrastructure.messaging.kafka.event.dto.UserCreatedEventMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class UserEventPublisherAdapterTest {

    @Test
    @DisplayName("publish should send UserCreatedEvent")
    void publishUserCreated() {
        KafkaTemplate<String, UserCreatedEventMessage> template = mock(KafkaTemplate.class);
        UserEventPublisherAdapter adapter = new UserEventPublisherAdapter(template);
        UserCreatedEvent event = new UserCreatedEvent(new UserId(1L), new UserName("Alice"), new Email("alice@example.com"), null);

        adapter.publish(event);

        verify(template).send(any(), any(UserCreatedEventMessage.class));
    }

    @Test
    @DisplayName("publish should ignore unsupported events")
    void publishUnsupported() {
        KafkaTemplate<String, UserCreatedEventMessage> template = mock(KafkaTemplate.class);
        UserEventPublisherAdapter adapter = new UserEventPublisherAdapter(template);

        adapter.publish(() -> null); // anonymous DomainEvent not handled

        verifyNoInteractions(template);
    }

    @Test
    @DisplayName("publish should handle events without id")
    void publishUserCreatedWithoutId() {
        KafkaTemplate<String, UserCreatedEventMessage> template = mock(KafkaTemplate.class);
        UserEventPublisherAdapter adapter = new UserEventPublisherAdapter(template);
        UserCreatedEvent event = new UserCreatedEvent(null, new UserName("NoId"), new Email("noid@example.com"), null);

        adapter.publish(event);

        verify(template).send(any(), any(UserCreatedEventMessage.class));
    }
}
