package com.example.practice.event;

public record BookingEvent(Long bookingId, Long eventId, String email, String status) {
}
