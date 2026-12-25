package com.example.practice.consumer;

import com.example.practice.entity.ProcessedEvent;
import com.example.practice.event.BookingEvent;
import com.example.practice.repository.ProcessedEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class EmailListener {

    private static final Logger log = LoggerFactory.getLogger(EmailListener.class);
    private final ProcessedEventRepository processedEventRepository;

    public EmailListener(ProcessedEventRepository processedEventRepository) {
        this.processedEventRepository = processedEventRepository;
    }

    @KafkaListener(topics = "booking-events", groupId = "emails")
    public void handle(BookingEvent event) {
        String key = "emails:" + event.bookingId() + ":" + event.status();

        if (processedEventRepository.existsById(key)) {
            log.info("Repeat, skip {}", key);
            return;
        }

        log.info("Mail: booking {} {}", event.bookingId(), event.status());
        processedEventRepository.save(new ProcessedEvent(key));
    }

}
