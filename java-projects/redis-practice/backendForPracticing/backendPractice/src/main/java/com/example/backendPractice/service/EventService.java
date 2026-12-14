package com.example.backendPractice.service;

import com.example.backendPractice.dto.EventDto;
import com.example.backendPractice.kafka.TicketEventProducer;
import com.example.backendPractice.kafka.events.TicketPurchasedEvent;
import jakarta.annotation.PostConstruct;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class EventService {

    private final Map<Long, EventDto> database = new ConcurrentHashMap<>();
    private final StringRedisTemplate redisTemplate;
    private final CacheManager cacheManager;
    private final TicketEventProducer ticketEventProducer;

    public EventService(StringRedisTemplate redisTemplate, CacheManager cacheManager, TicketEventProducer ticketEventProducer) {
        this.redisTemplate = redisTemplate;
        this.cacheManager = cacheManager;
        this.ticketEventProducer = ticketEventProducer;
    }

    @PostConstruct
    public void inserts() {
        database.put(1L, new EventDto(1L, "Imagine Dragons Concert", 150.0, 2));
        database.put(2L, new EventDto(2L, "Stand-up Night", 45.0, 10));
        database.put(3L, new EventDto(3L, "Java Conference", 200.0, 5));
    }

    @Cacheable(value = "events", key = "#id")
    public EventDto getEventById(Long id) {
        simulateQueryToDatabase();
        return database.get(id);
    }

    @CachePut(value = "events", key = "#event.getId()")
    public EventDto updateEvent(EventDto event) {
        if (!database.containsKey(event.getId())) {
            return null;
        }
        database.put(event.getId(), event);
        return event;
    }

    @CacheEvict(value = "events", key = "#id")
    public EventDto deleteEvent(Long id) {
         return database.remove(id);
    }

    public void simulateQueryToDatabase() {
        try {
            Thread.sleep(1500);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    public Map<String, Double> getTop3() {
        Map<String, Double> result = new LinkedHashMap<>();

        var list = redisTemplate.opsForZSet()
                .reverseRangeWithScores("events:leaderboard", 0, 2);

        if (list == null) return Map.of();

        for (var item : list) {
            result.put(item.getValue(), item.getScore());
        }
        return result;
    }


    public boolean buyTicket(Long id, String userId) {
        String lockKey = "lock:event:" + id;

        String lockToken = UUID.randomUUID().toString();

        Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent(lockKey, lockToken, Duration.ofSeconds(10));

        if (Boolean.FALSE.equals(acquired)) {
            return false;
        }

        try {
            EventDto eventDto = database.get(id);

            if(eventDto == null) {
                return false;
            }

            if (eventDto.getAvailableTickets() == 0) {
                return false;
            }

            Thread.sleep(3000);
            eventDto.setAvailableTickets(eventDto.getAvailableTickets() - 1);
            database.put(id, eventDto);

            Cache eventsCache = cacheManager.getCache("events");
            if (eventsCache != null) {
                eventsCache.put(id, eventDto);
            }

            redisTemplate.opsForZSet().incrementScore("events:leaderboard", eventDto.getTitle(), 1);

            ticketEventProducer.sendTicketPurchased(
                    new TicketPurchasedEvent(id, UUID.randomUUID().toString(), eventDto.getTitle(), userId, eventDto.getPrice(), Instant.now())
            );

            return true;

        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return false;
        } finally {
            String currentToken = redisTemplate.opsForValue().get(lockKey);
            if (lockToken.equals(currentToken)) {
                redisTemplate.delete(lockKey);
            }
        }
    }

}
