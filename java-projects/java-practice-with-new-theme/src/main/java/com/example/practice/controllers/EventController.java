package com.example.practice.controllers;

import com.example.practice.dto.EventDto;
import com.example.practice.services.EventService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public List<EventDto> getAllEvents() {
        return eventService.getAllEvents();
    }

    @GetMapping("/{id}")
    public EventDto getOneEventById(@PathVariable Long id) {
        EventDto event = eventService.getOneEventById(id);
        eventService.registerView(id);
        return event;
    }

    @PostMapping
    public EventDto createEvent(@RequestBody EventDto eventDto) {
        return eventService.createEvent(eventDto);
    }

    @PutMapping("/{id}")
    public EventDto updateEvent(@PathVariable Long id, @RequestBody EventDto eventDto) {
        return eventService.changeEvent(id, eventDto);
    }

    @GetMapping("/{id}/views")
    public String getViews(@PathVariable Long id) {
        return eventService.getViews(id);
    }

}
