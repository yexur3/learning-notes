package com.example.practiceSoloCodeWithoutAi;

import com.example.practiceSoloCodeWithoutAi.dto.MovieDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/movies")
public class Controller {

    private final MovieService movieService;
    private final RateLimiterService rateLimiterService;

    public Controller(MovieService movieService,
                      RateLimiterService rateLimiterService) {
        this.movieService = movieService;
        this.rateLimiterService = rateLimiterService;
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

}
