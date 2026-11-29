package com.example.backend.dtos;


import java.time.LocalDateTime;

public record ShowtimeOccupancyResponse(Long showtimeId, String movieTitle, String theaterName,
                                        LocalDateTime startTime, int capacity,
                                        long reservedSeats, double occupancyRate) { }