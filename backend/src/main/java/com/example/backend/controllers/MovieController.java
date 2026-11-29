package com.example.backend.controllers;

import com.example.backend.dtos.MovieDetailsResponse;
import com.example.backend.dtos.MovieResponse;
import com.example.backend.dtos.ShowtimeResponse;
import com.example.backend.services.MovieService;
import com.example.backend.services.ShowtimeService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("api/movies")
@RequiredArgsConstructor
public class MovieController {

    private final MovieService movieService;
    private final ShowtimeService showtimeService;

    @GetMapping
    public ResponseEntity<List<MovieResponse>> fetchMovies(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(movieService.searchMovies(title, genre, date));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovieDetailsResponse> fetchMovieById(@PathVariable Long id){
        MovieDetailsResponse movie = movieService.getMovieById(id);
        return ResponseEntity.ok(movie);
    }

    @GetMapping("/{id}/showtimes")
    public ResponseEntity<List<ShowtimeResponse>> fetchMovieShowtimes(
            @PathVariable Long id,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date){

        List<ShowtimeResponse> showtimeResponses = showtimeService.getShowtimesByMovie(id, date);
        return ResponseEntity.ok(showtimeResponses);
    }


}
