package com.example.backend.services;

import com.example.backend.dtos.GenreRequest;
import com.example.backend.dtos.GenreResponse;
import com.example.backend.entities.Genre;
import com.example.backend.exceptions.DuplicateResourceException;
import com.example.backend.exceptions.ResourceNotFoundException;
import com.example.backend.repositories.GenreRepository;

import lombok.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GenreService {

    private final GenreRepository genreRepository;

    @Transactional
    public GenreResponse create(GenreRequest request) {
        String name = request.getName().trim();
        if (genreRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Ce genre existe déjà : " + name);
        }
        Genre genre = new Genre();
        genre.setName(name);
        return toResponse(genreRepository.save(genre));
    }

    @Transactional(readOnly = true)
    public List<GenreResponse> findAll() {
        return genreRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public GenreResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional
    public GenreResponse update(Long id, GenreRequest request) {
        Genre genre = getOrThrow(id);
        String name = request.getName().trim();
        if (genreRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new DuplicateResourceException("Ce genre existe déjà : " + name);
        }
        genre.setName(name);
        return toResponse(genre);          // pas de save : l'entité est déjà suivie par la transaction
    }

    @Transactional
    public void delete(Long id) {
        genreRepository.delete(getOrThrow(id));
    }

    private Genre getOrThrow(Long id) {
        return genreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Genre introuvable : " + id));
    }

    private GenreResponse toResponse(Genre genre) {
        return new GenreResponse(genre.getId(), genre.getName());
    }
}