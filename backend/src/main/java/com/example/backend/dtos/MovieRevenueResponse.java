package com.example.backend.dtos;

import java.math.BigDecimal;

public record MovieRevenueResponse(Long movieId, String title, long reservationCount,
                                   long seatsSold, BigDecimal revenue) { }