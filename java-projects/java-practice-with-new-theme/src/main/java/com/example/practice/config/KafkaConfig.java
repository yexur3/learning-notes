package com.example.practice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConfig {

    @Bean
    NewTopic bookingsEvent() {
        return TopicBuilder.name("booking-events").partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic bookingsEventDlt() {
        return TopicBuilder.name("booking-events-dlt").partitions(3).replicas(1).build();
    }

    @Bean
    DefaultErrorHandler errorHandler(KafkaTemplate<?, ?> kafkaTemplate) {
        var recover = new DeadLetterPublishingRecoverer(kafkaTemplate);
        return new DefaultErrorHandler(recover, new FixedBackOff(1000L, 2L));
    }

}
