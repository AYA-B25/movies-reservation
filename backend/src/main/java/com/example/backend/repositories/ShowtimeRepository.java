package com.example.backend.repositories;


import com.example.backend.entities.Genre;
import com.example.backend.entities.Showtime;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {

    @EntityGraph(attributePaths = "theater")
    List<Showtime> findByMovieIdAndStartTimeGreaterThanEqualAndStartTimeLessThanOrderByStartTimeAsc(
            Long movieId, LocalDateTime start, LocalDateTime end);
}
