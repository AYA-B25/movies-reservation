package com.example.backend.repositories;


import com.example.backend.entities.Genre;
import com.example.backend.entities.Showtime;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

import java.util.List;
import java.util.Optional;

public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {

    @EntityGraph(attributePaths = "theater")
    List<Showtime> findByMovieIdAndStartTimeGreaterThanEqualAndStartTimeLessThanOrderByStartTimeAsc(
            Long movieId, LocalDateTime start, LocalDateTime end);
    boolean existsByMovieId(Long movieId);
    boolean existsByMovieIdAndStartTimeAfter(Long movieId, LocalDateTime time);
    boolean existsByTheaterId(Long id) ;
    @Query("""
    select count(s) from Showtime s
    where s.theater.id = :theaterId
      and s.startTime < :end
      and s.endTime > :start
      and (:excludeId is null or s.id <> :excludeId)
    """)
    long countOverlapping(@Param("theaterId") Long theaterId,
                          @Param("start") LocalDateTime start,
                          @Param("end") LocalDateTime end,
                          @Param("excludeId") Long excludeId);

    @Query("""
    select s from Showtime s
    join fetch s.movie
    join fetch s.theater
    order by s.startTime
    """)
    List<Showtime> findAllWithDetails();

    @Query("""
    select s from Showtime s
    join fetch s.movie
    join fetch s.theater
    where s.startTime >= :from and s.startTime < :to
    order by s.startTime
    """)
    List<Showtime> findBetweenWithDetails(@Param("from") LocalDateTime from,
                                          @Param("to") LocalDateTime to);


    @Query("""
    select s.id as showtimeId, m.title as movieTitle, t.name as theaterName,
           s.startTime as startTime, t.capacity as capacity, count(rs.id) as reservedSeats
    from Showtime s
    join s.movie m
    join s.theater t
    left join ReservationSeat rs on rs.showtime = s and rs.active = true
    where s.startTime >= :from and s.startTime < :to
    group by s.id, m.title, t.name, s.startTime, t.capacity
    order by s.startTime
    """)
    List<OccupancyRow> findOccupancy(@Param("from") LocalDateTime from,
                                     @Param("to") LocalDateTime to);
}
