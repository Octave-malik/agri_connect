package com.agri.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// ---------------- DISTRIBUTION ----------------
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Distribution {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User farmer;

    @ManyToOne
    private Equipment equipment;

    @ManyToOne
    private Warehouse warehouse;

    @ManyToOne
    private Season season;

    private Double quantityGiven;
    private LocalDate dateDistributed;
    private LocalDate expectedReturnDate;
    private Boolean returned;
}