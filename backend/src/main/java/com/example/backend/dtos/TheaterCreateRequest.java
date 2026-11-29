package com.example.backend.dtos;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
public class TheaterCreateRequest {

    @NotBlank
    @Size(max = 100)
    private String name;

    @NotNull
    @Min(1)
    @Max(26)
    private Integer rows;

    @NotNull
    @Min(1)
    @Max(50)
    private Integer seatsPerRow;
}