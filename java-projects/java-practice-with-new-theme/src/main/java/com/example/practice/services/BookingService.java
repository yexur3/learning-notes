package com.example.practice.services;

import com.example.practice.event.BookingEvent;
import com.example.practice.producer.BookingEventProducer;
import org.springframework.stereotype.Service;

@Service
public class BookingService {

    private final BookingEventProducer bookingEventProducer;

    public BookingService(BookingEventProducer bookingEventProducer) {
        this.bookingEventProducer = bookingEventProducer;
    }

    public void createBooking(BookingEvent event) {

    }

}
