package com.agri.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// ---------------- EQUIPMENT ----------------
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Equipment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private Category category;

    private String unit;
    private Boolean isReusable;
    private String description;

    public enum Category {
    SEED,
    FERTILIZER,
    PLOUGH,
    MACHINERY,
    PESTICIDE,
    TOOL,
    TRACTOR,
    SPRAYER
    }

}