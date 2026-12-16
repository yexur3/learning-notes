package com.example.backendPractice.kafka.consumers;

import com.example.backendPractice.kafka.configs.RefundsTopicConfig;
import com.example.backendPractice.kafka.events.TicketRefundRequestEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class RefundProcessorConsumer {

    private static final Logger log = LoggerFactory.getLogger(RefundProcessorConsumer.class);
    private final StringRedisTemplate redisTemplate;

    public RefundProcessorConsumer(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @RetryableTopic(attempts = "3", dltTopicSuffix = "-dlt")
    @KafkaListener(
            topics = RefundsTopicConfig.KAFKA_REFUND_TOPIC,
            groupId = "refund-processor-group"
    )
    public void handleTicketRefund(TicketRefundRequestEvent event) {
        Boolean isFirstTime = redisTemplate.opsForValue()
                .setIfAbsent("processed:refund:" + event.refundUuid(), "1", Duration.ofHours(24));

        if (!Boolean.TRUE.equals(isFirstTime)) {
            log.warn("Duplicate event, but it continued: {}", event.refundUuid());
            return;
        }

        if (event.amount() > 500) {
            redisTemplate.delete("processed:refund:" + event.refundUuid());
            throw new RuntimeException("Error of payment");
        } else {
            redisTemplate.opsForValue().increment("stats:refund_amount", event.amount());
            log.info("[Refund] Refund {} successfully refunded", event.refundUuid());
        }
    }

    @DltHandler
    public void DltHandler(TicketRefundRequestEvent event) {
        log.error("[DLT] Message removed to Dead Letter Topic after retries! Event UUID: {}, user: {}",
                event.refundUuid(), event.userId());
    }

}
