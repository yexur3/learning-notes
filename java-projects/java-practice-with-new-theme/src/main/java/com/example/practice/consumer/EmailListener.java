package com.example.practice.consumer;

import com.example.practice.event.BookingEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class EmailListener {

    private static final Logger log = LoggerFactory.getLogger(EmailListener.class);

    @KafkaListener(topics = "booking-events", groupId = "emails")
    public void handle(BookingEvent event) {
        log.info("Mail: booking {} {}", event.bookingId(), event.status());
        throw new RuntimeException("mail server is down");
    }

}
