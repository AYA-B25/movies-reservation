package com.example.backend.repositories;

import com.example.backend.entities.ReservationSeat;
import com.example.backend.entities.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface ReservationSeatRepository extends JpaRepository<ReservationSeat, Long> {

    boolean existsByShowtimeIdAndSeatIdIn(Long showtimeId, Collection<Long> seatIds);

    @Query("""
        select m.id as movieId, m.title as title,
               count(distinct r.id) as reservationCount,
               count(rs.id) as seatsSold,
               sum(rs.price) as revenue
        from ReservationSeat rs
        join rs.reservation r
        join rs.showtime s
        join s.movie m
        where r.status = :status
        group by m.id, m.title
        order by sum(rs.price) desc
        """)
    List<MovieRevenueRow> findRevenueByMovie(@Param("status") ReservationStatus status);
}