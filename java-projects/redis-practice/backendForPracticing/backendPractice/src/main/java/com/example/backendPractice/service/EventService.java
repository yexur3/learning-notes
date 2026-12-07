package com.example.backendPractice.service;

import com.example.backendPractice.dto.EventDto;
import jakarta.annotation.PostConstruct;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class EventService {

    private final Map<Long, EventDto> database = new ConcurrentHashMap<>();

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


    public void buyTicket(Long id) {

    }

}
