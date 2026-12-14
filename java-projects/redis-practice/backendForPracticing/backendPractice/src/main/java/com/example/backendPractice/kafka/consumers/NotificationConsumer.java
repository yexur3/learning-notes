package com.example.backendPractice.kafka.consumers;

import com.example.backendPractice.kafka.configs.KafkaTopicConfig;
import com.example.backendPractice.kafka.events.TicketPurchasedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class NotificationConsumer {

    private static final Logger log = LoggerFactory.getLogger(NotificationConsumer.class);
    private final StringRedisTemplate redisTemplate;

    public NotificationConsumer(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @RetryableTopic(attempts = "3", dltTopicSuffix = "-dlt")
    @KafkaListener(
            topics = KafkaTopicConfig.TICKET_PURCHASES_TOPIC,
            groupId = "notification-group"
    )
    public void handleTicketPurchased(TicketPurchasedEvent event) {
        String idempotencyKey = "processed:notification:" + event.eventUuid();
        Boolean isFirstTime = redisTemplate.opsForValue()
                .setIfAbsent(idempotencyKey, "1", Duration.ofHours(24));

        if (!Boolean.TRUE.equals(isFirstTime)) {
            log.warn("Duplicate event skipped: {}", event.eventUuid());
            return;
        }

        if ("error-user".equals(event.userId())) {
            redisTemplate.delete(idempotencyKey);
            log.error("Failed to send email [{}], triggering retry", event.userId());
            throw new RuntimeException("SMTP server unavailable");
        }

        log.info("[NOTIFICATION] Ticket sent to user [{}] for '{}' (UUID: {})",
                event.userId(), event.eventTitle(), event.eventUuid());
    }

    @DltHandler
    public void DltHandler(TicketPurchasedEvent event) {
        log.error("[DLT] Message removed to Dead Letter Topic after retries! Event UUID: {}, user: {}",
                event.eventUuid(), event.userId());
    }

}
