package com.example.backendPractice.kafka.configs;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    public static final String TICKET_PURCHASES_TOPIC = "ticket-purchase";

    @Bean
    public NewTopic ticketPurchasesTopic() {
        return TopicBuilder.name(TICKET_PURCHASES_TOPIC)
                .partitions(2)
                .replicas(1)
                .build();
    }

}
