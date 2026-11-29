package com.example.backend.controllers;
import com.example.backend.dtos.MovieDetailsResponse;
import com.example.backend.dtos.MovieRequest;
import com.example.backend.dtos.MovieResponse;
import com.example.backend.services.MovieService;
import jakarta.validation.Valid;
import lombok.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.* ;

import java.util.List;


@RestController
@RequestMapping("/api/admin/movies")
@RequiredArgsConstructor
public class AdminMovieController {

    private final MovieService movieService;

    @GetMapping
    public List<MovieResponse> findAll() {
        return movieService.searchMovies(null, null, null);
    }

    @GetMapping("/{id}")
    public MovieDetailsResponse findById(@PathVariable Long id) {
        return movieService.getMovieById(id);
    }

    @PostMapping
    public ResponseEntity<MovieDetailsResponse> create(@Valid @RequestBody MovieRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(movieService.createMovie(request));
    }

    @PutMapping("/{id}")
    public MovieDetailsResponse update(@PathVariable Long id,
                                       @Valid @RequestBody MovieRequest request) {
        return movieService.updateMovie(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        movieService.deleteMovie(id);
        return ResponseEntity.noContent().build();
    }
}