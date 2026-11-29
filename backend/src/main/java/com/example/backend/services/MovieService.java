package com.example.backend.services;

import com.example.backend.dtos.MovieDetailsResponse;
import com.example.backend.dtos.MovieResponse;
import com.example.backend.entities.Movie;
import com.example.backend.exceptions.MovieNotFoundException;
import com.example.backend.mappers.MovieMapper;
import com.example.backend.repositories.MovieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class MovieService {

    private final MovieRepository movieRepository;
    private final MovieMapper movieMapper;

    @Transactional(readOnly = true)
    public List<MovieResponse> searchMovies(String title, String genre, LocalDate date){
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = now;
        LocalDateTime end = now.plusYears(1);   // limit when no date is chosen

        if (date != null) {
            end = date.plusDays(1).atStartOfDay();
            if (date.atStartOfDay().isAfter(now)) {
                start = date.atStartOfDay();
            }
        }

        String titleFilter = (title == null) ? "" : title.trim();   // "" matches every title
        String genreFilter = (genre == null || genre.isBlank()) ? null : genre.trim();

        List<Movie> movieList = movieRepository.findMovies(titleFilter, genreFilter, start, end);

        return movieMapper.toResponseList(movieList);

    }

    @Transactional(readOnly = true)
    public MovieDetailsResponse getMovieById(Long id){

        Movie movie = movieRepository.findById(id).orElseThrow(() ->
                new MovieNotFoundException("Movie not found"));

        return movieMapper.toDetailsResponse(movie);
    }

}

