package com.agri.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// ---------------- SEASON ----------------

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Season {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private SeasonName name;

    private Integer startDate;
    private Integer endDate;

    public enum SeasonName {
        LONG_RAINS,
        SHORT_RAINS,
        DRY_SEASON,
        OFF_SEASON // <-- Add this line
    }
}
