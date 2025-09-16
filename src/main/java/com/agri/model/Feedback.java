package com.agri.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User farmer;

    @ManyToOne
    private Season season;

    @Column(columnDefinition = "TEXT")
    private String content;

    private LocalDateTime createdAt;
    private Boolean approved;

    // Remove these incorrect setters
    // public void setUser(User user) { this.user = user; }
    // public void setTimestamp(LocalDate timestamp) { this.timestamp = timestamp; }
}
