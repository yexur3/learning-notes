package com.example.backendPractice.kafka;

import com.example.backendPractice.kafka.configs.KafkaTopicConfig;
import com.example.backendPractice.kafka.events.TicketPurchasedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class TicketEventProducer {

    private final KafkaTemplate<String, TicketPurchasedEvent> kafkaTemplate;

    public TicketEventProducer(KafkaTemplate<String, TicketPurchasedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendTicketPurchased(TicketPurchasedEvent event) {
        kafkaTemplate.send(
                KafkaTopicConfig.TICKET_PURCHASES_TOPIC,
                event.eventId().toString(),
                event
        );
    }

}
