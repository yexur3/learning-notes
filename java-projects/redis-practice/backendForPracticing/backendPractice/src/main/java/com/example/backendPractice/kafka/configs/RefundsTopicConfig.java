package com.example.backendPractice.kafka.configs;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class RefundsTopicConfig {

    private final static String KAFKA_REFUND_TOPIC = "ticket-refund";

    @Bean
    public NewTopic newRefundTopic() {
        return TopicBuilder.name(KAFKA_REFUND_TOPIC)
                .partitions(2)
                .replicas(1)
                .build();
    }

}
