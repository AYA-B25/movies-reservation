package com.example.backend.config;

import com.example.backend.entities.*;
import com.example.backend.repositories.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

/**
 * Données de démonstration, uniquement pour le développement (APP_DEMO_DATA=true).
 * Les films viennent de resources/seed/movies.json (voir backend/scripts/fetch-movies.mjs).
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.demo-data", havingValue = "true")
public class DemoDataSeeder implements CommandLineRunner {

    private static final String USER_PASSWORD = "Demo1234";
    private static final int SCHEDULED_DAYS = 14;
    private static final LocalTime FIRST_SHOW = LocalTime.of(11, 0);
    private static final LocalTime LAST_SHOW = LocalTime.of(21, 30);

    // nom, rangées, sièges par rangée, prix
    private record TheaterSeed(String name, int rows, int seatsPerRow, String price) { }

    private static final List<TheaterSeed> THEATERS = List.of(
            new TheaterSeed("Grand Hall", 8, 14, "60.00"),
            new TheaterSeed("Studio", 5, 8, "50.00"),
            new TheaterSeed("VIP Lounge", 3, 6, "90.00"));

    private record MovieSeed(String title, String description, String posterImageUrl,
                             int durationMinutes, List<String> genres) { }

    private final MovieRepository movieRepository;
    private final GenreRepository genreRepository;
    private final TheaterRepository theaterRepository;
    private final SeatRepository seatRepository;
    private final ShowtimeRepository showtimeRepository;
    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public void run(String... args) throws IOException {
        if (movieRepository.count() == 0) {
            seedMovies();
        }
        if (theaterRepository.count() == 0) {
            seedTheaters();
        }
        List<User> users = List.of(
                demoUser("demo1@cinebook.test", "Sara"),
                demoUser("demo2@cinebook.test", "Adam"));

        scheduleMissingDays();

        if (reservationRepository.count() == 0) {
            seedReservations(users);
        }
        log.info("Demo data is ready.");
    }

    private void seedMovies() throws IOException {
        MovieSeed[] seeds;
        try (InputStream input = new ClassPathResource("seed/movies.json").getInputStream()) {
            seeds = objectMapper.readValue(input, MovieSeed[].class);
        }
        Map<String, Genre> genres = new HashMap<>();
        for (MovieSeed seed : seeds) {
            Movie movie = new Movie();
            movie.setTitle(seed.title());
            movie.setDescription(seed.description());
            movie.setPosterImageUrl(seed.posterImageUrl());
            movie.setDurationMinutes(seed.durationMinutes());
            for (String name : seed.genres()) {
                movie.getGenres().add(genres.computeIfAbsent(name, this::findOrCreateGenre));
            }
            movieRepository.save(movie);
        }
    }

    private Genre findOrCreateGenre(String name) {
        return genreRepository.findGenreByName(name).orElseGet(() -> {
            Genre genre = new Genre();
            genre.setName(name);
            return genreRepository.save(genre);
        });
    }

    private void seedTheaters() {
        for (TheaterSeed seed : THEATERS) {
            Theater theater = new Theater();
            theater.setName(seed.name());
            for (int row = 0; row < seed.rows(); row++) {
                for (int number = 1; number <= seed.seatsPerRow(); number++) {
                    Seat seat = new Seat();
                    seat.setRowLabel(String.valueOf((char) ('A' + row)));
                    seat.setNumber(number);
                    theater.addSeat(seat);
                }
            }
            theater.setCapacity(theater.getSeats().size());
            theaterRepository.save(theater);
        }
    }

    private User demoUser(String email, String firstName) {
        return userRepository.findByEmail(email).orElseGet(() -> {
            User user = new User();
            user.setEmail(email);
            user.setFirstName(firstName);
            user.setLastName("Demo");
            user.setPasswordHash(passwordEncoder.encode(USER_PASSWORD));
            return userRepository.save(user);
        });
    }

    // Programme les jours (parmi les 14 prochains) qui n'ont encore aucune séance.
    // Un redémarrage garde ainsi des dates à jour sans créer de doublons.
    private void scheduleMissingDays() {
        List<Movie> movies = movieRepository.findAll();
        List<Theater> theaters = theaterRepository.findAll();
        if (movies.isEmpty()) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();

        for (int offset = 0; offset < SCHEDULED_DAYS; offset++) {
            LocalDate day = now.toLocalDate().plusDays(offset);
            if (!showtimeRepository.findBetweenWithDetails(
                    day.atStartOfDay(), day.plusDays(1).atStartOfDay()).isEmpty()) {
                continue;
            }
            // chaque jour commence à un autre film de la liste
            int next = Math.floorMod(day.toEpochDay() * 7, movies.size());

            for (Theater theater : theaters) {
                LocalDateTime start = day.atTime(FIRST_SHOW);
                while (!start.isAfter(day.atTime(LAST_SHOW))) {
                    Movie movie = movies.get(next++ % movies.size());
                    LocalDateTime end = start.plusMinutes(movie.getDurationMinutes());
                    if (start.isAfter(now)) {
                        saveShowtime(movie, theater, start, end);
                    }
                    start = nextQuarter(end.plusMinutes(20));     // pause pour le ménage
                }
            }
        }
    }

    private LocalDateTime nextQuarter(LocalDateTime time) {
        int extra = (15 - time.getMinute() % 15) % 15;
        return time.plusMinutes(extra);
    }

    private Showtime saveShowtime(Movie movie, Theater theater,
                                  LocalDateTime start, LocalDateTime end) {
        Showtime showtime = new Showtime();
        showtime.setMovie(movie);
        showtime.setTheater(theater);
        showtime.setStartTime(start);
        showtime.setEndTime(end);
        showtime.setPrice(priceOf(theater));
        return showtimeRepository.save(showtime);
    }

    private BigDecimal priceOf(Theater theater) {
        return THEATERS.stream()
                .filter(seed -> seed.name().equals(theater.getName()))
                .map(seed -> new BigDecimal(seed.price()))
                .findFirst()
                .orElse(new BigDecimal("50.00"));
    }

    private void seedReservations(List<User> users) {
        LocalDateTime now = LocalDateTime.now();
        List<Showtime> upcoming = showtimeRepository.findBetweenWithDetails(now, now.plusDays(7));

        // une réservation sur trois séances ; une sur cinq est ensuite annulée
        for (int i = 0; i < Math.min(upcoming.size(), 48); i += 3) {
            int index = i / 3;
            Reservation reservation = reserve(users.get(index % users.size()), upcoming.get(i),
                    index * 5, 2 + index % 5, now.minusHours(index + 1));
            if (index % 5 == 4) {          // les deux utilisateurs ont des annulations
                reservation.cancel(now.minusMinutes(index));
            }
        }

        // une séance passée, pour tester "mes réservations"
        Movie movie = movieRepository.findAll().getFirst();
        Theater theater = theaterRepository.findAll().getFirst();
        LocalDateTime start = now.toLocalDate().minusDays(1).atTime(18, 0);
        Showtime past = saveShowtime(movie, theater, start,
                start.plusMinutes(movie.getDurationMinutes()));
        reserve(users.getFirst(), past, 0, 2, start.minusDays(1));
    }

    private Reservation reserve(User user, Showtime showtime, int firstSeat, int count,
                                LocalDateTime createdAt) {
        List<Seat> seats = seatRepository
                .findByTheaterIdOrderByRowLabelAscNumberAsc(showtime.getTheater().getId());
        int total = Math.min(count, seats.size());

        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setShowtime(showtime);
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation.setCreatedAt(createdAt);
        reservation.setTotalPrice(showtime.getPrice().multiply(BigDecimal.valueOf(total)));

        for (int i = 0; i < total; i++) {
            ReservationSeat reservationSeat = new ReservationSeat();
            reservationSeat.setSeat(seats.get((firstSeat + i) % seats.size()));
            reservationSeat.setShowtime(showtime);
            reservationSeat.setPrice(showtime.getPrice());
            reservation.addSeat(reservationSeat);
        }
        return reservationRepository.save(reservation);
    }
}
