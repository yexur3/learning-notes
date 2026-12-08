package com.example.backendPractice.dto;

import lombok.Getter;
import lombok.Setter;

public class EventDto {

    @Getter
    @Setter
    private Long id;

    @Getter
    @Setter
    private String title;

    @Getter
    @Setter
    private double price;

    @Getter
    @Setter
    private int availableTickets;

    public EventDto(Long id, String title, double price, int availableTickets) {
        this.id = id;
        this.title = title;
        this.price = price;
        this.availableTickets = availableTickets;
    }

}
