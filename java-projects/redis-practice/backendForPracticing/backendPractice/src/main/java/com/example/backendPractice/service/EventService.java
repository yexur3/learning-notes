package com.example.backendPractice.service;

import com.example.backendPractice.dto.EventDto;
import jakarta.annotation.PostConstruct;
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

}
