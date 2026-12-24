package com.example.practice.consumer;

import com.example.practice.event.BookingEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class StatsListener {

    private final static Logger log = LoggerFactory.getLogger(StatsListener.class);

    @KafkaListener(topics = "booking-events", groupId = "stats")
    public void handle(BookingEvent event) {
        log.info("STATS: booking {} {}", event.bookingId(), event.status());
    }
    
}
