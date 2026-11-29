package com.example.backend.dtos;

import java.math.BigDecimal;

public record SummaryResponse(BigDecimal totalRevenue, long confirmedReservations,
                              long cancelledReservations, long seatsSold) { }