package com.example.backend.dtos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AdminShowtimeResponse(Long id,
                                    Long movieId, String movieTitle,
                                    Long theaterId, String theaterName,
                                    LocalDateTime startTime, LocalDateTime endTime,
                                    BigDecimal price) { }
