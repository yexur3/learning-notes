package com.example.practice.services;

import com.example.practice.dto.EventDto;
import com.example.practice.entity.Event;
import com.example.practice.repository.EventRepository;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class EventService {

    private final StringRedisTemplate redisTemplate;
    private final EventRepository eventRepository;

    public EventService(StringRedisTemplate redisTemplate, EventRepository eventRepository) {
        this.redisTemplate = redisTemplate;
        this.eventRepository = eventRepository;
    }

    @Cacheable("events")
    public List<EventDto> getAllEvents() {
        List<Event> list = eventRepository.findAll();
        List<EventDto> result = new ArrayList<>();

        for (Event event : list) {
            result.add(new EventDto(event.getName(), event.getDate(), event.getTotalSeats()));
        }

        return result;
    }

    @CachePut(value = "events", key = "#id")
    public EventDto getOneEventById(Long id) {
        Optional<Event> optEvent = eventRepository.getEventById(id);

        if (optEvent.isEmpty()) {
            return null;
        }

        redisTemplate.opsForValue().increment("event_watching:" + id, 1);

        return new EventDto(optEvent.get().getName(), optEvent.get().getDate(), optEvent.get().getTotalSeats());
    }

    

}
