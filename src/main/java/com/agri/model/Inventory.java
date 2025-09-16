package com.agri.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// ---------------- INVENTORY ----------------
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Inventory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Equipment equipment;

    @ManyToOne
    private Warehouse warehouse;

    @ManyToOne
    private Season season;

    private Double quantityAvailable;
    private LocalDateTime lastUpdated;
}