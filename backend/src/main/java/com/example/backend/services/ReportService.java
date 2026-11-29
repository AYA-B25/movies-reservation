package com.example.backend.services;


import com.example.backend.dtos.MovieRevenueResponse;
import com.example.backend.dtos.ShowtimeOccupancyResponse;
import com.example.backend.dtos.SummaryResponse;
import com.example.backend.entities.ReservationStatus;
import com.example.backend.exceptions.InvalidRequestException;
import com.example.backend.repositories.ReservationRepository;
import com.example.backend.repositories.ReservationSeatRepository;
import com.example.backend.repositories.ShowtimeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReservationRepository reservationRepository;
    private final ReservationSeatRepository reservationSeatRepository;
    private final ShowtimeRepository showtimeRepository;

    @Transactional(readOnly = true)
    public SummaryResponse summary() {
        return new SummaryResponse(
                reservationRepository.sumTotalPriceByStatus(ReservationStatus.CONFIRMED),
                reservationRepository.countByStatus(ReservationStatus.CONFIRMED),
                reservationRepository.countByStatus(ReservationStatus.CANCELLED),
                reservationSeatRepository.countByActiveTrue());
    }
    @Transactional(readOnly = true)
    public List<MovieRevenueResponse> revenueByMovie() {
        return reservationSeatRepository.findRevenueByMovie(ReservationStatus.CONFIRMED).stream()
                .map(row -> new MovieRevenueResponse(row.getMovieId(), row.getTitle(),
                        row.getReservationCount(), row.getSeatsSold(), row.getRevenue()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ShowtimeOccupancyResponse> occupancy(LocalDate from, LocalDate to) {
        LocalDate start = (from != null) ? from : LocalDate.now();
        LocalDate end = (to != null) ? to : start.plusDays(30);
        if (end.isBefore(start)) {
            throw new InvalidRequestException("The end date is before the start date");
        }


        return showtimeRepository
                .findOccupancy(start.atStartOfDay(), end.plusDays(1).atStartOfDay()).stream()
                .map(row -> {
                    double rate = row.getCapacity() == 0
                            ? 0
                            : row.getReservedSeats() * 100.0 / row.getCapacity();
                    return new ShowtimeOccupancyResponse(row.getShowtimeId(), row.getMovieTitle(),
                            row.getTheaterName(), row.getStartTime(), row.getCapacity(),
                            row.getReservedSeats(), Math.round(rate * 10) / 10.0);
                })
                .toList();
    }
}

