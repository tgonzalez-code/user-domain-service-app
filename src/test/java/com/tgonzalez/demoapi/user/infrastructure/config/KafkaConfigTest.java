package com.tgonzalez.demoapi.user.infrastructure.config;

import com.tgonzalez.demoapi.user.infrastructure.messaging.kafka.event.dto.UserCreatedEventMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class KafkaConfigTest {

    @Test
    @DisplayName("KafkaConfig should expose producer, consumer and listener beans")
    void shouldExposeKafkaBeans() {
        KafkaProperties props = new KafkaProperties();
        props.setBootstrapServers(List.of("localhost:9092"));
        KafkaConfig config = new KafkaConfig(props);

        ProducerFactory<String, UserCreatedEventMessage> producerFactory = config.userCreatedProducerFactory();
        KafkaTemplate<String, UserCreatedEventMessage> template =
                config.userCreatedKafkaTemplate(producerFactory);
        ConsumerFactory<String, UserCreatedEventMessage> consumerFactory = config.userCreatedConsumerFactory();
        ConcurrentKafkaListenerContainerFactory<String, UserCreatedEventMessage> listenerFactory =
                config.userCreatedKafkaListenerContainerFactory();

        assertThat(producerFactory).isNotNull();
        assertThat(template).isNotNull();
        assertThat(consumerFactory).isNotNull();
        assertThat(listenerFactory.getConsumerFactory()).isNotNull();
    }
}
