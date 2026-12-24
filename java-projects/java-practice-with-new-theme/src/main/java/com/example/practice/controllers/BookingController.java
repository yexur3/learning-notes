package com.example.practice.controllers;

import com.example.practice.dto.CreateBookingRequest;
import com.example.practice.services.BookingService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public Long createBooking(@RequestBody CreateBookingRequest request) {
        return bookingService.createBooking(request);
    }

}
