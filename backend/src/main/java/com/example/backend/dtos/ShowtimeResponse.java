package com.example.backend.dtos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ShowtimeResponse (Long id, LocalDateTime startTime, LocalDateTime endTime, BigDecimal price, String theaterName){
}
