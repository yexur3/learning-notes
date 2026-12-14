package com.example.backendPractice.kafka.consumers;

import com.example.backendPractice.kafka.configs.KafkaTopicConfig;
import com.example.backendPractice.kafka.events.TicketPurchasedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;


@Service
public class AnalyticsConsumer {

    private static final Logger log = LoggerFactory.getLogger(AnalyticsConsumer.class);
    private final StringRedisTemplate redisTemplate;

    public AnalyticsConsumer(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @KafkaListener(
            topics = KafkaTopicConfig.TICKET_PURCHASES_TOPIC,
            groupId = "analytics-group"
    )
    public void handleAnalytics(TicketPurchasedEvent event) {
        Long totalSold = redisTemplate.opsForValue().increment("analytics:tickets_sold");

        double price = event.price() != null ? event.price() : 0.0;
        Double totalRevenue = redisTemplate.opsForValue().increment("analytics:revenue", price);

        log.info("[ANALYTICS] Event '{}' sold! Total tickets: {}, Total revenue: {}",
                event.eventTitle(), totalSold, totalRevenue);
    }

}
