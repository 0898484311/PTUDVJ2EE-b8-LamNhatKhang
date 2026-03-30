package com.example.boilerplate.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "users")
@Data
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    private String password;

    private String email;

    @Column(nullable = false)
    private String role = "USER"; // Default value when registering is USER

    @Column(nullable = false)
    private String provider = "LOCAL"; // LOCAL or GOOGLE
}
