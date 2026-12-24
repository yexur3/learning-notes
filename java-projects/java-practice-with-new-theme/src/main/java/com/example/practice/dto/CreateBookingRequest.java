package com.example.practice.dto;

import lombok.Data;

@Data
public class CreateBookingRequest {

    private Long eventId;
    private String email;
    private String status;

}
