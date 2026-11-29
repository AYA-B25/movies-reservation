package com.example.backend.dtos;

import java.util.Set;

public record MovieResponse (Long id, String title, String posterImageUrl,
                             int durationMinutes, Set<String> genres){
}
