package com.example.practice.controllers;

import com.example.practice.config.RateLimiter;
import com.example.practice.dto.EventDto;
import com.example.practice.services.EventService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/events")
public class EventController {

    private final EventService eventService;
    private final RateLimiter rateLimiter;

    public EventController(EventService eventService, RateLimiter rateLimiter) {
        this.eventService = eventService;
        this.rateLimiter = rateLimiter;
    }

    @GetMapping
    public ResponseEntity<?> getAllEvents(@RequestHeader String clientId) {
        if (!rateLimiter.isAllowed(clientId)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body("Too many requests. Try again later");
        }
        return ResponseEntity.ok(eventService.getAllEvents());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getOneEventById(@PathVariable Long id, @RequestHeader String clientId) {
        if (!rateLimiter.isAllowed(clientId)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body("Too many requests. Try again later");
        }

        EventDto event = eventService.getOneEventById(id);
        eventService.registerView(id);
        return ResponseEntity.ok(event);
    }

    @PostMapping
    public ResponseEntity<?> createEvent(@RequestBody EventDto eventDto, @RequestHeader String clientId) {
        if (!rateLimiter.isAllowed(clientId)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body("Too many requests. Try again later");
        }

        return ResponseEntity.ok(eventService.createEvent(eventDto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateEvent(@PathVariable Long id, @RequestBody EventDto eventDto, @RequestHeader String clientId) {
        if (!rateLimiter.isAllowed(clientId)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body("Too many requests. Try again later");
        }

        return ResponseEntity.ok(eventService.changeEvent(id, eventDto));
    }

    @GetMapping("/{id}/views")
    public ResponseEntity<String> getViews(@PathVariable Long id, @RequestHeader String clientId) {
        if (!rateLimiter.isAllowed(clientId)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body("Too many requests. Try again later");
        }

        return ResponseEntity.ok(eventService.getViews(id));
    }

}
