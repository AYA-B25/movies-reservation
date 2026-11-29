package com.example.backend.services ;
import com.example.backend.dtos.AdminReservationResponse;
import com.example.backend.dtos.PageResponse;
import com.example.backend.dtos.ReservationRequest;
import com.example.backend.dtos.ReservationResponse;
import com.example.backend.entities.*;
import com.example.backend.exceptions.*;
import com.example.backend.repositories.*;


import  lombok.* ;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ReservationService {

    // Champs autorisés pour le tri de la liste admin
    private static final Set<String> SORTABLE_FIELDS =
            Set.of("id", "createdAt", "totalPrice", "status");

    private final UserRepository userRepository;
    private final ShowtimeRepository showtimeRepository;
    private final SeatRepository seatRepository;
    private final ReservationSeatRepository reservationSeatRepository;
    private final ReservationRepository reservationRepository;

    @Transactional
    public ReservationResponse createReservation(String userEmail, ReservationRequest request) {

        // 1. L'utilisateur connecté
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        // 2. La séance
        Showtime showtime = showtimeRepository.findById(request.getShowtimeId())
                .orElseThrow(() -> new ShowtimeNotFoundException(
                        "Showtime not found: " + request.getShowtimeId()));

        // 3. La séance doit être dans le futur
        if (!showtime.getStartTime().isAfter(LocalDateTime.now())) {
            throw new InvalidReservationException("The showtime has already started");
        }

        // 4. Pas de siège demandé deux fois
        Set<Long> seatIds = new HashSet<>(request.getSeatIds());
        if (seatIds.size() != request.getSeatIds().size()) {
            throw new InvalidReservationException("A seat is requested more than once");
        }

        // 5. Tous les sièges existent et sont dans la salle de la séance
        List<Seat> seats = seatRepository.findByIdInAndTheaterId(
                seatIds, showtime.getTheater().getId());
        if (seats.size() != seatIds.size()) {
            throw new InvalidReservationException(
                    "One or more seats do not exist in this theater");
        }

        // 6. Aucun siège déjà pris pour cette séance
        if (reservationSeatRepository.existsByShowtimeIdAndSeatIdInAndActiveTrue(
                showtime.getId(), seatIds)) {
            throw new SeatAlreadyReservedException("One or more seats are already reserved");
        }

        // 7. Construire la réservation
        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setShowtime(showtime);
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation.setCreatedAt(LocalDateTime.now());
        reservation.setTotalPrice(
                showtime.getPrice().multiply(BigDecimal.valueOf(seats.size())));

        for (Seat seat : seats) {
            ReservationSeat reservationSeat = new ReservationSeat();
            reservationSeat.setSeat(seat);
            reservationSeat.setShowtime(showtime);
            reservationSeat.setPrice(showtime.getPrice());
            reservation.addSeat(reservationSeat);
        }

        // 8. Enregistrer, en protégeant contre deux réservations simultanées
        Reservation saved;
        try {
            saved = reservationRepository.saveAndFlush(reservation);
        } catch (DataIntegrityViolationException e) {
            throw new SeatAlreadyReservedException("One or more seats have just been reserved");
        }

        // 9. Convertir en DTO
        return toResponse(saved);
    }

    // Les réservations de l'utilisateur connecté, la plus récente d'abord
    @Transactional(readOnly = true)
    public List<ReservationResponse> getUserReservations(String userEmail) {
        return reservationRepository.findByUserEmailOrderByCreatedAtDesc(userEmail).stream()
                .map(this::toResponse)
                .toList();
    }

    // Annulation : uniquement sa propre réservation, et avant le début de la séance
    @Transactional
    public ReservationResponse cancelReservation(String userEmail, Long reservationId) {
        Reservation reservation = reservationRepository
                .findByIdAndUserEmail(reservationId, userEmail)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reservation not found: " + reservationId));

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new InvalidReservationException("This reservation is already cancelled");
        }
        LocalDateTime now = LocalDateTime.now();
        if (!reservation.getShowtime().getStartTime().isAfter(now)) {
            throw new InvalidReservationException(
                    "Only upcoming reservations can be cancelled");
        }

        reservation.cancel(now);      // pas de save : l'entité est suivie par la transaction
        return toResponse(reservation);
    }

    private ReservationResponse toResponse(Reservation reservation) {
        // tri par rangée puis par numéro : A2 avant A10
        List<String> seatLabels = reservation.getSeats().stream()
                .map(ReservationSeat::getSeat)
                .sorted(Comparator.comparing(Seat::getRowLabel).thenComparingInt(Seat::getNumber))
                .map(seat -> seat.getRowLabel() + seat.getNumber())
                .toList();

        Showtime showtime = reservation.getShowtime();

        return new ReservationResponse(
                reservation.getId(),
                reservation.getStatus(),
                showtime.getMovie().getTitle(),
                showtime.getStartTime(),
                seatLabels,
                reservation.getTotalPrice(),
                reservation.getCreatedAt(),
                reservation.getCancelledAt());
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminReservationResponse> getAllReservations(ReservationStatus status,
                                                                     Pageable pageable) {
        if (pageable.getSort().stream()
                .anyMatch(order -> !SORTABLE_FIELDS.contains(order.getProperty()))) {
            throw new InvalidRequestException(
                    "Sorting is only allowed on: id, createdAt, totalPrice, status");
        }
        Page<Reservation> page = (status == null)
                ? reservationRepository.findAll(pageable)
                : reservationRepository.findByStatus(status, pageable);
        return PageResponse.of(page.map(this::toAdminResponse));
    }

    private AdminReservationResponse toAdminResponse(Reservation r) {
        Showtime s = r.getShowtime();
        return new AdminReservationResponse(r.getId(), r.getUser().getEmail(),
                s.getId(), s.getMovie().getTitle(), s.getStartTime(),
                r.getSeats().size(), r.getTotalPrice(), r.getStatus(),
                r.getCreatedAt(), r.getCancelledAt());
    }
}




