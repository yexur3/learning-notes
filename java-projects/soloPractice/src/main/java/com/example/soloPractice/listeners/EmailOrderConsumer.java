package com.example.soloPractice.listeners;

import com.example.soloPractice.event.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class EmailOrderConsumer {

    private static final Logger log = LoggerFactory.getLogger(EmailOrderConsumer.class);

    @KafkaListener(topics = "order-events", groupId = "emails")
    public void handleOrder(OrderEvent event) {
        log.info("Mail: Order {} {}", event.orderId(), event.status());
    }

}
