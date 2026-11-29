package com.example.backend.controllers;

import com.example.backend.dtos.MovieRevenueResponse;
import com.example.backend.dtos.ShowtimeOccupancyResponse;
import com.example.backend.dtos.SummaryResponse;
import com.example.backend.services.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/admin/reports")
@RequiredArgsConstructor
public class AdminReportController {

    private final ReportService reportService;

    @GetMapping("/summary")
    public SummaryResponse summary() {
        return reportService.summary();
    }

    @GetMapping("/movies")
    public List<MovieRevenueResponse> revenueByMovie() {
        return reportService.revenueByMovie();
    }

    @GetMapping("/occupancy")
    public List<ShowtimeOccupancyResponse> occupancy(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return reportService.occupancy(from, to);
    }
}
