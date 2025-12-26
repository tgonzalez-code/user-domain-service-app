package com.tgonzalez.demoapi.user.infrastructure.messaging.kafka;

import com.tgonzalez.demoapi.user.domain.model.events.DomainEvent;
import com.tgonzalez.demoapi.user.domain.model.events.UserCreatedEvent;
import com.tgonzalez.demoapi.user.domain.ports.outbound.UserEventPublisherPort;
import com.tgonzalez.demoapi.user.infrastructure.messaging.kafka.event.dto.UserCreatedEventMessage;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class UserEventPublisherAdapter implements UserEventPublisherPort {
    private final KafkaTemplate<String, UserCreatedEventMessage> kafkaTemplate;
    private static final Logger log = LoggerFactory.getLogger(UserEventPublisherAdapter.class);

    @SuppressFBWarnings(
            value = "EI_EXPOSE_REP2",
            justification = "kafkaTemplate es un bean de configuración de Spring y no se muta externamente."
    )public UserEventPublisherAdapter(final KafkaTemplate<String, UserCreatedEventMessage> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void publish(final DomainEvent event) {
        if (event instanceof UserCreatedEvent created) {
            final UserCreatedEventMessage msg = new UserCreatedEventMessage(
                    created.id() != null ? created.id().value() : null,
                    created.name().value(),
                    created.email().value()
            );
            try {
                kafkaTemplate.send("user.created", msg)
                             .whenComplete((res, ex) -> {
                                 if (ex != null) {
                                     log.warn("User Created Event send failed: {} (msg={})",
                                             ex.getMessage(), msg);
                                 } else {
                                     log.info("User Created Event Emitted: {}", msg);
                                 }
                             });
            } catch (Exception ex) {
                log.warn("User Created Event send error (non-blocking): {} (msg={})",
                        ex.getMessage(), msg);
            }
        } else {
            log.warn("Unsupported event type: {}", event.getClass().getSimpleName());
        }
    }
}
