package dev.hk.ledger.infrastructure.kafka.config;

import dev.hk.ledger.infrastructure.kafka.event.TransferInitiatedEvent;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import java.util.HashMap;
import java.util.Map;

@EnableKafka
@Configuration
public class KafkaConsumerConfig {

    @Value("${spring.kafka.bootstrap-servers:kafka:19092}")
    private String bootstrapServers;

    @Value("${spring.kafka.consumer.group-id:ledger-service}")
    private String groupId;

    @Bean
    public ConsumerFactory<String, TransferInitiatedEvent> transferInitiatedConsumerFactory() {

        JsonDeserializer<TransferInitiatedEvent> valueDeserializer =
                new JsonDeserializer<>(TransferInitiatedEvent.class);

        // ✅ CRITICAL FIX:
        // Ignore producer type headers (which contain payments package name)
        valueDeserializer.setUseTypeHeaders(false);

        // Allow deserialization for our package (dev mode)
        valueDeserializer.addTrustedPackages("*");

        Map<String, Object> props = new HashMap<String, Object>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

        return new DefaultKafkaConsumerFactory<>(
                props,
                new StringDeserializer(),
                valueDeserializer
        );
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, TransferInitiatedEvent>
    transferInitiatedKafkaListenerContainerFactory() {

        ConcurrentKafkaListenerContainerFactory<String, TransferInitiatedEvent> factory =
                new ConcurrentKafkaListenerContainerFactory<>();

        factory.setConsumerFactory(transferInitiatedConsumerFactory());

        return factory;
    }
}
