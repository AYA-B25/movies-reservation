package com.example.backend.controllers;

import com.example.backend.dtos.ShowtimeSeatsResponse;
import com.example.backend.services.SeatService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/showtimes")
@RequiredArgsConstructor
public class ShowtimeController {

    private final SeatService seatService;

    @GetMapping("/{id}/seats")
    public ShowtimeSeatsResponse findSeats(@PathVariable Long id) {
        return seatService.getShowtimeSeats(id);
    }
}
