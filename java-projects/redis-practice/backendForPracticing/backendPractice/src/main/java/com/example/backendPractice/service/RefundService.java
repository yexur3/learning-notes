package com.example.backendPractice.service;

import com.example.backendPractice.kafka.configs.RefundsTopicConfig;
import com.example.backendPractice.kafka.events.TicketRefundRequestEvent;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
public class RefundService {

    private final StringRedisTemplate redisTemplate;
    private final KafkaTemplate<String, TicketRefundRequestEvent> kafkaTemplate;

    public RefundService(StringRedisTemplate redisTemplate, KafkaTemplate<String, TicketRefundRequestEvent> kafkaTemplate) {
        this.redisTemplate = redisTemplate;
        this.kafkaTemplate = kafkaTemplate;
    }

    public boolean isAllowed(String userId) {
        String rateKey = "rate_limit:" + userId;

        Long currentRequest = redisTemplate.opsForValue().increment(rateKey);

        if (currentRequest != null && currentRequest == 1) {
            redisTemplate.expire(rateKey, Duration.ofMinutes(1));
        }

        return currentRequest != null && currentRequest <= 3;
    }

    public void sendRefund(Long eventId, String userId, Double amount) {
        TicketRefundRequestEvent event = new TicketRefundRequestEvent(UUID.randomUUID().toString(), eventId, userId, amount, Instant.now());

        kafkaTemplate.send(
                RefundsTopicConfig.KAFKA_REFUND_TOPIC,
                eventId.toString(),
                event
        );
    }

}
