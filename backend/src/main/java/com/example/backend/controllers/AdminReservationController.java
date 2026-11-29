package com.example.backend.controllers;

import com.example.backend.dtos.AdminReservationResponse;
import com.example.backend.dtos.PageResponse;
import com.example.backend.entities.ReservationStatus;
import com.example.backend.services.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/reservations")
@RequiredArgsConstructor
public class AdminReservationController {

    private final ReservationService reservationService;

    @GetMapping
    public PageResponse<AdminReservationResponse> findAll(
            @RequestParam(required = false) ReservationStatus status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return reservationService.getAllReservations(status, pageable);
    }
}