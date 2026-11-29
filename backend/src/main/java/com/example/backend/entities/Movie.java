package com.example.backend.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.BatchSize;

import java.util.ArrayList;
import java.util.Collection;

@Entity
@Table(name = "movies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(nullable = false, length = 2048)
    private String posterImageUrl;

    @Column(nullable = false)
    private int durationMinutes;

    @BatchSize(size = 20)
    @ManyToMany(fetch = FetchType.LAZY)
    private Collection<Genre> genres = new ArrayList<>();
}