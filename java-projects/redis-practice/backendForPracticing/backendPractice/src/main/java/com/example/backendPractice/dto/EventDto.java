package com.example.backendPractice.dto;

import lombok.Getter;

public class EventDto {

    @Getter
    private Long id;

    private String title;

    private double price;

    private int availableTickets;

    public EventDto(Long id, String title, double price, int availableTickets) {
        this.id = id;
        this.title = title;
        this.price = price;
        this.availableTickets = availableTickets;
    }

}
