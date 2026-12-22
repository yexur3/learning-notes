package com.example.practice.services;

import com.example.practice.dto.EventDto;
import com.example.practice.entity.Event;
import com.example.practice.repository.EventRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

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



}
