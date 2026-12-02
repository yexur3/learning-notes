package com.example.practiceSoloCodeWithoutAi;

import com.example.practiceSoloCodeWithoutAi.dto.MovieDto;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/movies")
public class Controller {

    private final MovieService movieService;

    public Controller(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping("/{id}")
    public MovieDto getMovie(@PathVariable Long id){
        return movieService.getMovieById(id);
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
