package com.tgonzalez.demoapi.user.infrastructure.messaging.kafka.consumers;

import com.tgonzalez.demoapi.user.infrastructure.messaging.kafka.event.dto.UserCreatedEventMessage;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;

class UserCreatedEventConsumerTest {

    @Test
    void consumeShouldNotThrow() {
        UserCreatedEventConsumer consumer = new UserCreatedEventConsumer();
        UserCreatedEventMessage msg = new UserCreatedEventMessage(1L, "Alice", "alice@example.com");

        assertThatCode(() -> consumer.consume(msg)).doesNotThrowAnyException();
    }
}
