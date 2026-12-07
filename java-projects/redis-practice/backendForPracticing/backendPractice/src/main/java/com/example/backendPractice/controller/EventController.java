package com.example.backendPractice.controller;

import com.example.backendPractice.dto.EventDto;
import com.example.backendPractice.service.EventService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping("/{id}")
    public EventDto getEventById(@PathVariable Long id){
        return eventService.getEventById(id);
    }

    @PutMapping
    public ResponseEntity<?> updateEvent(@RequestBody EventDto eventDto) {
        eventService.updateEvent(eventDto);
        return ResponseEntity.status(HttpStatus.OK).body(
                "Event update successfully"
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<EventDto> deleteEvent(@PathVariable Long id) {
        EventDto eventDto = eventService.deleteEvent(id);
        return ResponseEntity.status(HttpStatus.OK).body(
                eventDto
        );
    }

}
