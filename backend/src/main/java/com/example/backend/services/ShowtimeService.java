package com.example.backend.services;

import com.example.backend.dtos.ShowtimeResponse;
import com.example.backend.entities.Showtime;
import com.example.backend.exceptions.MovieNotFoundException;
import com.example.backend.mappers.ShowtimeMapper;
import com.example.backend.repositories.MovieRepository;
import com.example.backend.repositories.ShowtimeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ShowtimeService {

    private final ShowtimeRepository showtimeRepository;
    private final ShowtimeMapper showtimeMapper;
    private final MovieRepository movieRepository;


    @Transactional(readOnly = true)
    public List<ShowtimeResponse> getShowtimesByMovie(Long movieId){

        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException("Movie not found");
        }

        LocalDateTime start = LocalDateTime.now();
        LocalDateTime end = start.plusDays(7);

        List<Showtime> showtimeList = showtimeRepository.findByMovieIdAndStartTimeGreaterThanEqualAndStartTimeLessThanOrderByStartTimeAsc(
                 movieId,  start, end);

        return showtimeMapper.toResponseList(showtimeList);
    }
}
