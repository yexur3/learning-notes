package com.example.practiceSoloCodeWithoutAi;

import com.example.practiceSoloCodeWithoutAi.dto.MovieDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.awt.print.Book;

@RestController
@RequestMapping("/movies")
public class Controller {

    private final MovieService movieService;
    private final RateLimiterService rateLimiterService;
    private final TicketBookingService ticketBookingService;

    public Controller(MovieService movieService,
                      RateLimiterService rateLimiterService, TicketBookingService ticketBookingService) {
        this.movieService = movieService;
        this.rateLimiterService = rateLimiterService;
        this.ticketBookingService = ticketBookingService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getMovie(@PathVariable Long id){
        if (!rateLimiterService.isAllowed("user-1")) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body("To many requests. Try again later");
        }

        return ResponseEntity.ok(movieService.getMovieById(id));
    }

    @PutMapping
    public MovieDto updateMovie(@RequestBody MovieDto movie) {
        return movieService.updateMovie(movie);
    }

    @DeleteMapping("/{id}")
    public void deleteMovie(@PathVariable Long id) {
        movieService.deleteMovie(id);
    }

    @PostMapping("/{id}/book")
    public ResponseEntity<String> bookTicket(@PathVariable Long id){
        boolean success = ticketBookingService.bookLastTicket(id);

        if (!success) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("This ticket is already in purchasing by another user. Try again later");
        }
        return ResponseEntity.ok("Ticket successfully booked");
    }

}
