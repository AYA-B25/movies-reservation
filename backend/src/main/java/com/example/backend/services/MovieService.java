package com.example.backend.services;

import com.example.backend.dtos.MovieDetailsResponse;
import com.example.backend.dtos.MovieRequest;
import com.example.backend.dtos.MovieResponse;
import com.example.backend.entities.Genre;
import com.example.backend.entities.Movie;
import com.example.backend.exceptions.MovieNotFoundException;
import com.example.backend.exceptions.ResourceInUseException;
import com.example.backend.exceptions.ResourceNotFoundException;
import com.example.backend.mappers.MovieMapper;
import com.example.backend.repositories.GenreRepository;
import com.example.backend.repositories.MovieRepository;
import com.example.backend.repositories.ShowtimeRepository;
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

    private final GenreRepository genreRepository;
    private final ShowtimeRepository showtimeRepository;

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

    @Transactional
    public MovieDetailsResponse createMovie(MovieRequest request) {
        Movie movie = new Movie();
        applyRequest(movie, request);
        Movie saved = movieRepository.save(movie);
        return getMovieById(saved.getId());
    }

    @Transactional
    public MovieDetailsResponse updateMovie(Long id, MovieRequest request) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Film introuvable : " + id));
        applyRequest(movie, request);
        return getMovieById(id);
    }

    @Transactional
    public void deleteMovie(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Film introuvable : " + id));
        if (showtimeRepository.existsByMovieId(id)) {
            throw new ResourceInUseException("Ce film a des séances : supprime-les d'abord");
        }
        movieRepository.delete(movie);
    }

    // Remplit un film à partir de la requête (partagé par createMovie et updateMovie)
    private void applyRequest(Movie movie, MovieRequest request) {
        Set<Genre> genres = new HashSet<>(genreRepository.findAllById(request.getGenreIds()));
        if (genres.size() != request.getGenreIds().size()) {
            throw new ResourceNotFoundException("Un ou plusieurs genres sont introuvables");
        }
        movie.setTitle(request.getTitle().trim());
        movie.setDescription(request.getDescription().trim());
        movie.setPosterImageUrl(request.getPosterImageUrl().trim());
        movie.setDurationMinutes(request.getDurationMinutes());
        movie.getGenres().clear();
        movie.getGenres().addAll(genres);
    }
}

