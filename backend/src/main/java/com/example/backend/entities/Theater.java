package com.example.backend.entities;

import lombok.NoArgsConstructor;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "theaters")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Theater {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;


    @Column(nullable = false)
    private int capacity;

    @OneToMany(mappedBy = "theater")
    private List<Seat> seats = new ArrayList<>();

    public void addSeat(Seat seat) {                       // AJOUT
        seats.add(seat);
        seat.setTheater(this);
    }
}