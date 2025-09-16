package com.agri.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


// ---------------- ANNOUNCEMENT ----------------
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Announcement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String message;

    @Enumerated(EnumType.STRING)
    private Audience visibleTo;

    @ManyToOne
    private User createdBy;

    private LocalDateTime createdAt;

    public enum Audience {
        ALL, OFFICER, FARMER
    }
}