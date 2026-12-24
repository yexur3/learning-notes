package com.example.practice.services;

import com.example.practice.dto.CreateBookingRequest;
import com.example.practice.entity.Booking;
import com.example.practice.event.BookingEvent;
import com.example.practice.producer.BookingEventProducer;
import com.example.practice.repository.BookingRepository;
import org.springframework.stereotype.Service;

@Service
public class BookingService {

    private final BookingEventProducer bookingEventProducer;
    private final BookingRepository bookingRepository;

    public BookingService(BookingEventProducer bookingEventProducer, BookingRepository bookingRepository) {
        this.bookingEventProducer = bookingEventProducer;
        this.bookingRepository = bookingRepository;
    }

    public Long createBooking(CreateBookingRequest request) {
        Booking booking = new Booking();
        booking.setEventId(request.getEventId());
        booking.setEmail(request.getEmail());
        booking.setStatus(request.getStatus());
        bookingRepository.save(booking);

        bookingEventProducer.send(new BookingEvent(booking.getId(), booking.getEventId(), "CREATED"));

        return booking.getId();
    }

}
