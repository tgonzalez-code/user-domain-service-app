package com.tgonzalez.demoapi.user.infrastructure.messaging.kafka.consumers;

import com.tgonzalez.demoapi.user.infrastructure.messaging.kafka.event.dto.UserCreatedEventMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class UserCreatedEventConsumer {
    private static final Logger log = LoggerFactory.getLogger(UserCreatedEventConsumer.class);

    @KafkaListener(
            topics = "user.created",
            groupId = "demo-group",
            containerFactory = "userCreatedKafkaListenerContainerFactory"
    )
    public void consume(final UserCreatedEventMessage event) {
        log.info("Received UserCreatedEvent: {}" + event);
        // TODO aquí podrías almacenar en una lista o disparar procesos asíncronos
    }
}
