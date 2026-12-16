package com.example.backendPractice.dto;

import lombok.Data;

@Data

public class RequestRefundDto {

    private Long eventId;

    private String userId;

    private Double amount;

    public RequestRefundDto(Long eventId, String userId, Double amount) {
        this.eventId = eventId;
        this.userId = userId;
        this.amount = amount;
    }

}
