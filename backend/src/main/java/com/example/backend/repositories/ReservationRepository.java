package com.example.backend.repositories;

import com.example.backend.entities.Reservation;
import com.example.backend.entities.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface ReservationRepository extends JpaRepository<Reservation, Long>
{
    boolean existsByShowtimeId(Long id);

    Page<Reservation> findByStatus(ReservationStatus status, Pageable pageable);

    @Query("select coalesce(sum(r.totalPrice), 0) from Reservation r where r.status = :status")
    BigDecimal sumTotalPriceByStatus(@Param("status") ReservationStatus status);

    long countByStatus(ReservationStatus status);
}
