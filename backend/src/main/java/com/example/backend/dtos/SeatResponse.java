package com.example.backend.dtos;

public record SeatResponse(Long id, String rowLabel, int number, boolean available) { }
