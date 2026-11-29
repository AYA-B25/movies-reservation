package com.example.backend.repositories;

import com.example.backend.entities.Reservation;
import com.example.backend.entities.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long>
{
    boolean existsByShowtimeId(Long id);

    // ne trouve la réservation que si elle appartient à cet utilisateur
    Optional<Reservation> findByIdAndUserEmail(Long id, String email);

    // charge la séance, le film et les sièges en une seule requête
    @EntityGraph(attributePaths = {"showtime.movie", "seats.seat"})
    List<Reservation> findByUserEmailOrderByCreatedAtDesc(String email);

    Page<Reservation> findByStatus(ReservationStatus status, Pageable pageable);

    @Query("select coalesce(sum(r.totalPrice), 0) from Reservation r where r.status = :status")
    BigDecimal sumTotalPriceByStatus(@Param("status") ReservationStatus status);

    long countByStatus(ReservationStatus status);
}
