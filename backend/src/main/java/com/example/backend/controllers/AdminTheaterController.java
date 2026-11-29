package com.example.backend.controllers;

import com.example.backend.dtos.TheaterCreateRequest;
import com.example.backend.dtos.TheaterResponse;
import com.example.backend.dtos.TheaterUpdateRequest;
import com.example.backend.services.TheaterService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/theaters")
@RequiredArgsConstructor
public class AdminTheaterController {

    private final TheaterService theaterService;

    @PostMapping
    public ResponseEntity<TheaterResponse> create(@Valid @RequestBody TheaterCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(theaterService.create(request));
    }

    @GetMapping
    public List<TheaterResponse> findAll() {
        return theaterService.findAll();
    }

    @GetMapping("/{id}")
    public TheaterResponse findById(@PathVariable Long id) {
        return theaterService.findById(id);
    }

    @PutMapping("/{id}")
    public TheaterResponse update(@PathVariable Long id,
                                  @Valid @RequestBody TheaterUpdateRequest request) {
        return theaterService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        theaterService.delete(id);
        return ResponseEntity.noContent().build();
    }
}