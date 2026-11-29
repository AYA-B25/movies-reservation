package com.example.backend.services;

import com.example.backend.dtos.SeatResponse;
import com.example.backend.dtos.ShowtimeSeatsResponse;
import com.example.backend.entities.Showtime;
import com.example.backend.exceptions.InvalidReservationException;
import com.example.backend.exceptions.ShowtimeNotFoundException;
import com.example.backend.repositories.ReservationSeatRepository;
import com.example.backend.repositories.SeatRepository;
import com.example.backend.repositories.ShowtimeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class SeatService {

    private final ShowtimeRepository showtimeRepository;
    private final SeatRepository seatRepository;
    private final ReservationSeatRepository reservationSeatRepository;

    // Tous les sièges de la salle, avec leur disponibilité pour cette séance
    @Transactional(readOnly = true)
    public ShowtimeSeatsResponse getShowtimeSeats(Long showtimeId) {
        Showtime showtime = showtimeRepository.findById(showtimeId)
                .orElseThrow(() -> new ShowtimeNotFoundException(
                        "Showtime not found: " + showtimeId));

        // même règle que pour la réservation
        if (!showtime.getStartTime().isAfter(LocalDateTime.now())) {
            throw new InvalidReservationException("The showtime has already started");
        }

        Set<Long> reservedIds = reservationSeatRepository.findReservedSeatIds(showtimeId);

        List<SeatResponse> seats = seatRepository
                .findByTheaterIdOrderByRowLabelAscNumberAsc(showtime.getTheater().getId()).stream()
                .map(seat -> new SeatResponse(seat.getId(), seat.getRowLabel(), seat.getNumber(),
                        !reservedIds.contains(seat.getId())))
                .toList();

        int availableSeats = (int) seats.stream().filter(SeatResponse::available).count();

        return new ShowtimeSeatsResponse(showtime.getId(),
                showtime.getMovie().getTitle(), showtime.getTheater().getName(),
                showtime.getStartTime(), showtime.getPrice(),
                seats.size(), availableSeats, seats);
    }
}
