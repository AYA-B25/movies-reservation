package com.example.backend.dtos;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.*;

import java.util.List;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
public class MovieRequest {

    @NotBlank
    @Size(max = 255)
    private String title;

    @NotBlank @Size(max = 2000)
    private String description;

    @NotBlank @Size(max = 2048)
    private String posterImageUrl;

    @NotNull
    @Min(1)
    private Integer durationMinutes;

    @NotEmpty
    private Set<Long> genreIds;
}

