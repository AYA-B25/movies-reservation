package com.example.backend.services;

import com.example.backend.dtos.AdminShowtimeResponse;
import com.example.backend.dtos.ShowtimeRequest;
import com.example.backend.entities.Movie;
import com.example.backend.entities.Showtime;
import com.example.backend.entities.Theater;
import com.example.backend.exceptions.InvalidRequestException;
import com.example.backend.exceptions.ResourceInUseException;
import com.example.backend.exceptions.ResourceNotFoundException;
import com.example.backend.exceptions.ShowtimeOverlapException;
import com.example.backend.repositories.MovieRepository;
import com.example.backend.repositories.ReservationRepository;
import com.example.backend.repositories.ShowtimeRepository;
import com.example.backend.repositories.TheaterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminShowtimeService {

    private final ShowtimeRepository showtimeRepository;
    private final MovieRepository movieRepository;
    private final TheaterRepository theaterRepository;
    private final ReservationRepository reservationRepository;

    @Transactional(readOnly = true)
    public List<AdminShowtimeResponse> findAll(LocalDate date) {
        List<Showtime> showtimes = (date == null)
                ? showtimeRepository.findAllWithDetails()
                : showtimeRepository.findBetweenWithDetails(
                date.atStartOfDay(), date.plusDays(1).atStartOfDay());
        return showtimes.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AdminShowtimeResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional
    public AdminShowtimeResponse create(ShowtimeRequest request) {
        Showtime showtime = new Showtime();
        apply(showtime, request, null);
        return toResponse(showtimeRepository.save(showtime));
    }

    @Transactional
    public AdminShowtimeResponse update(Long id, ShowtimeRequest request) {
        Showtime showtime = getOrThrow(id);
        if (reservationRepository.existsByShowtimeId(id)) {
            throw new ResourceInUseException(
                    "Cette séance a des réservations : elle ne peut plus être modifiée");
        }
        apply(showtime, request, id);
        return toResponse(showtime);          // pas de save : l'entité est suivie par la transaction
    }

    @Transactional
    public void delete(Long id) {
        Showtime showtime = getOrThrow(id);
        if (reservationRepository.existsByShowtimeId(id)) {
            throw new ResourceInUseException(
                    "Cette séance a des réservations : elle ne peut pas être supprimée");
        }
        showtimeRepository.delete(showtime);
    }

    // Vérifie les règles et remplit la séance (partagé par create et update)
    private void apply(Showtime showtime, ShowtimeRequest request, Long excludeId) {
        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Film introuvable : " + request.getMovieId()));
        Theater theater = theaterRepository.findById(request.getTheaterId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Salle introuvable : " + request.getTheaterId()));

        LocalDateTime start = request.getStartTime();
        if (!start.isAfter(LocalDateTime.now())) {
            throw new InvalidRequestException("La séance doit commencer dans le futur");
        }
        LocalDateTime end = start.plusMinutes(movie.getDurationMinutes());

        if (showtimeRepository.countOverlapping(theater.getId(), start, end, excludeId) > 0) {
            throw new ShowtimeOverlapException(
                    "Cette salle est déjà occupée sur ce créneau");
        }

        showtime.setMovie(movie);
        showtime.setTheater(theater);
        showtime.setStartTime(start);
        showtime.setEndTime(end);
        showtime.setPrice(request.getPrice());
    }

    private Showtime getOrThrow(Long id) {
        return showtimeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Séance introuvable : " + id));
    }

    private AdminShowtimeResponse toResponse(Showtime s) {
        return new AdminShowtimeResponse(s.getId(),
                s.getMovie().getId(), s.getMovie().getTitle(),
                s.getTheater().getId(), s.getTheater().getName(),
                s.getStartTime(), s.getEndTime(), s.getPrice());
    }
}