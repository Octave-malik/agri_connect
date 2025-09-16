package com.agri.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(name = "first_name", length = 100)
    private String firstName;  // New field

    @Column(name = "last_name", length = 100)
    private String lastName;   // New field

    @Column(name = "ward", length = 100)
    private String ward;

    public enum Role {
        FARMER, OFFICER, ADMIN
    }
}
