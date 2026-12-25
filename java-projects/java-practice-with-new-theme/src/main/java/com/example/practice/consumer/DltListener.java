package com.example.practice.consumer;

import com.example.practice.event.BookingEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class DltListener {

    private static final Logger log = LoggerFactory.getLogger(DltListener.class);

    @KafkaListener(topics = "booking-events-dlt", groupId = "dlt")
    public void handlerError(BookingEvent event) {
        log.error("DLT: booking {} {}", event.bookingId(), event.status());
    }

}
