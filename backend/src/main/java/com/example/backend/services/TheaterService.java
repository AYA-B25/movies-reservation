package com.example.backend.services;

import com.example.backend.dtos.TheaterCreateRequest;
import com.example.backend.dtos.TheaterResponse;
import com.example.backend.dtos.TheaterUpdateRequest;
import com.example.backend.entities.Seat;
import com.example.backend.entities.Theater;
import com.example.backend.exceptions.DuplicateResourceException;
import com.example.backend.exceptions.ResourceInUseException;
import com.example.backend.exceptions.ResourceNotFoundException;
import com.example.backend.repositories.ShowtimeRepository;
import com.example.backend.repositories.TheaterRepository;

import lombok.*;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TheaterService {

    private final TheaterRepository theaterRepository;
    private final ShowtimeRepository showtimeRepository;

    @Transactional
    public TheaterResponse create(TheaterCreateRequest request) {
        String name = request.getName().trim();
        if (theaterRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Cette salle existe déjà : " + name);
        }

        Theater theater = new Theater();
        theater.setName(name);
        theater.setCapacity(request.getRows() * request.getSeatsPerRow());

        for (int r = 0; r < request.getRows(); r++) {
            String rowLabel = String.valueOf((char) ('A' + r));
            for (int number = 1; number <= request.getSeatsPerRow(); number++) {
                Seat seat = new Seat();
                seat.setRowLabel(rowLabel);
                seat.setNumber(number);
                theater.addSeat(seat);
            }
        }
        return toResponse(theaterRepository.save(theater));     // la cascade enregistre les sièges
    }

    @Transactional(readOnly = true)
    public List<TheaterResponse> findAll() {
        return theaterRepository.findAll(Sort.by("name")).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public TheaterResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional
    public TheaterResponse update(Long id, TheaterUpdateRequest request) {
        Theater theater = getOrThrow(id);
        String name = request.getName().trim();
        if (theaterRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new DuplicateResourceException("Cette salle existe déjà : " + name);
        }
        theater.setName(name);
        return toResponse(theater);
    }

    @Transactional
    public void delete(Long id) {
        Theater theater = getOrThrow(id);
        if (showtimeRepository.existsByTheaterId(id)) {
            throw new ResourceInUseException("Cette salle a des séances : supprime-les d'abord");
        }
        theaterRepository.delete(theater);                       // la cascade supprime les sièges
    }

    private Theater getOrThrow(Long id) {
        return theaterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Salle introuvable : " + id));
    }

    private TheaterResponse toResponse(Theater theater) {
        return new TheaterResponse(theater.getId(), theater.getName(), theater.getCapacity());
    }
}