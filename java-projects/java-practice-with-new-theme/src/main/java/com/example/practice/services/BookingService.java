package com.example.practice.services;

import com.example.practice.dto.CreateBookingRequest;
import com.example.practice.entity.Booking;
import com.example.practice.event.BookingEvent;
import com.example.practice.producer.BookingEventProducer;
import com.example.practice.repository.BookingRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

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

    public void deleteBooking(Long id){
        Optional<Booking> optionalBooking = bookingRepository.findById(id);

        if (optionalBooking.isEmpty()) {
            return;
        }

        Booking booking = optionalBooking.get();

        booking.setStatus("CANCELED");

        bookingEventProducer.send(new BookingEvent(booking.getId(), booking.getEventId(), "CANCELED"));

        bookingRepository.save(booking);
    }

}
