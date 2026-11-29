package com.example.backend.repositories;

import java.time.LocalDateTime;

public interface OccupancyRow {
    Long getShowtimeId();
    String getMovieTitle();
    String getTheaterName();
    LocalDateTime getStartTime();
    Integer getCapacity();
    Long getReservedSeats();
}