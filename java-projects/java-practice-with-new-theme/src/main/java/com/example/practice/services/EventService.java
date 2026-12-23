package com.example.practice.services;

import com.example.practice.dto.EventDto;
import com.example.practice.entity.Event;
import com.example.practice.repository.EventRepository;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class EventService {

    private final StringRedisTemplate redisTemplate;
    private final EventRepository eventRepository;
    private final CacheManager cacheManager;

    public EventService(StringRedisTemplate redisTemplate, EventRepository eventRepository, CacheManager cacheManager) {
        this.redisTemplate = redisTemplate;
        this.eventRepository = eventRepository;
        this.cacheManager = cacheManager;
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

    @Cacheable(value = "event", key = "#id")
    public EventDto getOneEventById(Long id) {
        Optional<Event> optEvent = eventRepository.getEventById(id);

        if (optEvent.isEmpty()) throw new NoSuchElementException("Event with id " + id + " not founded");

        return new EventDto(optEvent.get().getName(), optEvent.get().getDate(), optEvent.get().getTotalSeats());
    }

    @CacheEvict(value = {"events", "event"}, allEntries = true)
    public EventDto createEvent(EventDto eventDto) {
        if (eventDto == null) {
            throw new IllegalArgumentException("There is no data to save");
        }

        Event event = new Event();
        event.setName(eventDto.name());
        event.setDate(eventDto.date());
        event.setTotalSeats(eventDto.totalSeats());
        eventRepository.save(event);

        return eventDto;
    }

    @CacheEvict(value = {"events", "event"}, allEntries = true)
    public EventDto changeEvent(Long id, EventDto eventDto) {
        Optional<Event> optEvent = eventRepository.getEventById(id);

        if (optEvent.isEmpty()) throw new NoSuchElementException("Event with id " + id + " not founded");

        Event event = optEvent.get();

        event.setName(eventDto.name());
        event.setDate(eventDto.date());
        event.setTotalSeats(eventDto.totalSeats());

        eventRepository.save(event);

        return eventDto;
    }

    public String getViews(Long id) {
        return redisTemplate.opsForValue().get("event_watching:" + id);
    }

    public void registerView(Long id) {
        redisTemplate.opsForValue().increment("event_watching:" + id);
    }

}
