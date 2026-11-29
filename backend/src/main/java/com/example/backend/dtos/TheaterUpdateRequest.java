package com.example.backend.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
public class TheaterUpdateRequest {

    @NotBlank
    @Size(max = 100)
    private String name;
}