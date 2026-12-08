package com.example.backendPractice.service;

import com.example.backendPractice.dto.EventDto;
import jakarta.annotation.PostConstruct;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class EventService {

    private final Map<Long, EventDto> database = new ConcurrentHashMap<>();
    private final StringRedisTemplate redisTemplate;

    public EventService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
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

    @CachePut(value = "events", key = "#event.id()")
    public void updateEvent(EventDto event) {
        database.put(event.getId(), event);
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

    public List<EventDto> getTop3() {
        
    }


    public boolean buyTicket(Long id) {
        String lockKey = "lock:event:" + id;
        String leaderboardKey = "events:leaderboard:" + id;

        String lockToken = UUID.randomUUID().toString();

        Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent(lockKey, lockToken, Duration.ofSeconds(10));

        if (Boolean.FALSE.equals(acquired)) {
            return false;
        }

        EventDto eventDto = database.get(id);

        if(eventDto == null) {
            return false;
        }

        try {
            if (eventDto.getAvailableTickets() == 0) {
                return false;
            }

            Thread.sleep(3000);
            eventDto.setAvailableTickets(eventDto.getAvailableTickets() - 1);
            database.put(id, eventDto);

            redisTemplate.opsForZSet().incrementScore(leaderboardKey, eventDto.getTitle(), 1);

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
