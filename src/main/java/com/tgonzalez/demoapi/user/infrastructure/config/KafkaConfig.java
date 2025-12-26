package com.tgonzalez.demoapi.user.infrastructure.config;

import com.tgonzalez.demoapi.user.infrastructure.messaging.kafka.event.dto.UserCreatedEventMessage;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.JsonSerializer;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableKafka
public class KafkaConfig {
    private final KafkaProperties kafkaProperties;

    @SuppressFBWarnings(
            value = "EI_EXPOSE_REP2",
            justification = "KafkaProperties es un bean de configuración de Spring y no se muta externamente."
    )
    public KafkaConfig(final KafkaProperties kafkaProperties) {
        this.kafkaProperties = kafkaProperties;
    }

    @Bean
    public ProducerFactory<String, UserCreatedEventMessage> userCreatedProducerFactory() {
        final Map<String, Object> props = new HashMap<>(kafkaProperties.buildProducerProperties());
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        // avoid adding type headers so consumers in other languages don't choke
        props.put(JsonSerializer.ADD_TYPE_INFO_HEADERS, false);

        return new DefaultKafkaProducerFactory<>(props);
    }

    @Bean
    public KafkaTemplate<String, UserCreatedEventMessage> userCreatedKafkaTemplate(
            final ProducerFactory<String, UserCreatedEventMessage> pf
    ) {
        return new KafkaTemplate<>(pf);
    }

    @Bean
    public ConsumerFactory<String, UserCreatedEventMessage> userCreatedConsumerFactory() {
        final Map<String, Object> props = new HashMap<>(kafkaProperties.buildConsumerProperties());
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class);
        // necesario para que JsonDeserializer confíe en tu clase
        props.put(JsonDeserializer.TRUSTED_PACKAGES, "com.tgonzalez.demoapi.user.infrastructure.messaging.kafka.event.dto");

        return new DefaultKafkaConsumerFactory<>(
                props,
                new StringDeserializer(),
                new JsonDeserializer<>(UserCreatedEventMessage.class)
        );
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, UserCreatedEventMessage>
    userCreatedKafkaListenerContainerFactory() {
        final ConcurrentKafkaListenerContainerFactory<String, UserCreatedEventMessage> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(userCreatedConsumerFactory());
        return factory;
    }
}
