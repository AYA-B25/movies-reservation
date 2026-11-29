package com.example.backend.repositories;

import java.math.BigDecimal;

public interface MovieRevenueRow {

    Long getMovieId();

    String getTitle();

    Long getReservationCount();

    Long getSeatsSold();

    BigDecimal getRevenue();
}