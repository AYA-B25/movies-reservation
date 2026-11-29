package com.example.backend.dtos;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ShowtimeSeatsResponse(Long showtimeId, String movieTitle, String theaterName,
                                    LocalDateTime startTime, BigDecimal price,
                                    int totalSeats, int availableSeats,
                                    List<SeatResponse> seats) { }
