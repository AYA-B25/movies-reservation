package com.example.backend.services;

import java.time.LocalDate;
import java.time.LocalDateTime;

// Période des séances visibles par le public : la même pour la liste des films et leurs séances
record ShowtimeWindow(LocalDateTime start, LocalDateTime end) {

    static ShowtimeWindow upcoming(LocalDate date) {
        LocalDateTime now = LocalDateTime.now();
        if (date == null) {
            return new ShowtimeWindow(now, now.plusYears(1));
        }
        // jamais de séance passée, même si la date demandée est aujourd'hui
        LocalDateTime start = date.atStartOfDay().isAfter(now) ? date.atStartOfDay() : now;
        return new ShowtimeWindow(start, date.plusDays(1).atStartOfDay());
    }
}
