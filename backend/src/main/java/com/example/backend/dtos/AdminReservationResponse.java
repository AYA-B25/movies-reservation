package com.example.backend.dtos;

import com.example.backend.entities.ReservationStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AdminReservationResponse(
        Long id, String userEmail,
        Long showtimeId, String movieTitle, LocalDateTime startTime,
        int seatCount, BigDecimal totalPrice,
        ReservationStatus status, LocalDateTime createdAt, LocalDateTime cancelledAt) { }
