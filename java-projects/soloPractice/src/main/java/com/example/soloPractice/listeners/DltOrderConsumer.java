package com.example.soloPractice.listeners;

import com.example.soloPractice.event.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class DltOrderConsumer {

    private static final Logger log = LoggerFactory.getLogger(DltOrderConsumer.class);

    @KafkaListener(topics = "order-events-dlt", groupId = "dlt")
    public void errorHandle(OrderEvent event) {
        log.error("Error -> DLT: order {} {}", event.orderId(), event.status());
    }

}
