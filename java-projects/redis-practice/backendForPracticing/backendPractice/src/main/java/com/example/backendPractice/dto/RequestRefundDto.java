package com.example.backendPractice.dto;

import lombok.Data;

@Data

public class RequestRefundDto {

    private Long eventId;

    private Double amount;

    public RequestRefundDto(Long eventId, Double amount) {
        this.eventId = eventId;
        this.amount = amount;
    }

}
