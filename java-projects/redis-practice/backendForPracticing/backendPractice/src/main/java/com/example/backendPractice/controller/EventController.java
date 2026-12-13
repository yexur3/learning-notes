package com.example.backendPractice.controller;

import com.example.backendPractice.RedisLimiterService;
import com.example.backendPractice.dto.EventDto;
import com.example.backendPractice.service.EventService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/events")
public class EventController {

    private final EventService eventService;
    private final RedisLimiterService redisLimiterService;

    public EventController(EventService eventService, RedisLimiterService redisLimiterService) {
        this.eventService = eventService;
        this.redisLimiterService = redisLimiterService;
    }

    @GetMapping("/{id}")
    public EventDto getEventById(@PathVariable Long id){
        return eventService.getEventById(id);
    }

    @PutMapping
    public ResponseEntity<?> updateEvent(@RequestBody EventDto eventDto) {
        EventDto result = eventService.updateEvent(eventDto);
        return ResponseEntity.status(HttpStatus.OK).body(
                result
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<EventDto> deleteEvent(@PathVariable Long id) {
        EventDto eventDto = eventService.deleteEvent(id);
        return ResponseEntity.status(HttpStatus.OK).body(
                eventDto
        );
    }

    @PostMapping("/{id}/buy")
    public ResponseEntity<?> buyTicket(@PathVariable Long id, @RequestHeader String userId) {
        if (!redisLimiterService.isAllowed(userId)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body("Too many requests. Try again later");
        }

        if (eventService.buyTicket(id, userId)) {
            return ResponseEntity.ok().body("The ticket was successfully purchased");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Something happened. Try again later");
        }

    }

    @GetMapping("/top")
    public Map<String, Double> getLeaderboard() {
        return eventService.getTop3();
    }

}
