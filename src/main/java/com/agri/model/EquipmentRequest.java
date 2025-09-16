package com.agri.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EquipmentRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User farmer;

    @ManyToOne
    private Equipment equipment;

    private String ward;
    private String purpose;

    private LocalDate requestedAt;

    private Boolean approved; // null = pending, true = approved, false = rejected

    @ManyToOne
    private User approvedBy;
}
