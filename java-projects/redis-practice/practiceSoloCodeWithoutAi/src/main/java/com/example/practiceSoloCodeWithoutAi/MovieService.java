package com.example.practiceSoloCodeWithoutAi;

import com.example.practiceSoloCodeWithoutAi.dto.MovieDto;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class MovieService {

    @Cacheable(value = "movies", key = "#id")
    public MovieDto getMovieById(Long id) {
        simulationOfLongSqlQuery();
        return new MovieDto(id, "Openheimer", "fantastic", 9.0);
    }

    @CachePut(value = "movies", key = "#movie.id()")
    public MovieDto updateMovie(MovieDto movie) {
        return movie;
    }

    @CacheEvict(value = "movies", key = "#id")
    public void deleteMovie(Long id) {

    }

    public void simulationOfLongSqlQuery() {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException ex){
            Thread.currentThread().interrupt();
        }
    }

}
