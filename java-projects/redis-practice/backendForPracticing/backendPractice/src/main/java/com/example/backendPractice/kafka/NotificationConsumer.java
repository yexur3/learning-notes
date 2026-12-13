package com.example.backendPractice.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class NotificationConsumer {

    private static final Logger log = LoggerFactory.getLogger(NotificationConsumer.class);

    @KafkaListener(
            topics = KafkaTopicConfig.TICKET_PURCHASES_TOPIC,
            groupId = "notification-group"
    )
    public void handleTicketPurchased(TicketPurchasedEvent event) {
        try {
            Thread.sleep(1000);
            log.info("Ticket sent to user [{}] for event '{}' (ID: {}) at {}",
                    event.userId(), event.eventTitle(), event.eventId(), event.purchasedAt());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

}
