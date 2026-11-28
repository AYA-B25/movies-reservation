package com.example.backend.dtos;

import java.util.Set;

public record MovieDetailsResponse(Long id, String title, String posterImageUrl,
                                   int durationMinutes,String description,
                                   Set<String> genres) {
}
