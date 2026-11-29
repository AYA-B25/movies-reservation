package com.example.backend.repositories;

import com.example.backend.entities.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Long> {

    boolean existsByGenresId(Long genreId);

    @Query("""                                                                                                                                        
      SELECT m                                                                                                                                      
      FROM Showtime s JOIN s.movie m                                                                                                                
      WHERE s.startTime >= :start AND s.startTime < :end
            AND LOWER(m.title) LIKE LOWER(CONCAT('%', :title, '%'))
            AND (:genre IS NULL OR EXISTS (
                  SELECT g FROM m.genres g WHERE g.name = :genre))
      GROUP BY m
      ORDER BY MIN(s.startTime)
      """)
    List<Movie> findMovies(@Param("title") String title, @Param("genre") String genre,
                               @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
