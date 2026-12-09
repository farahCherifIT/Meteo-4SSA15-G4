package com.meteo.user_service.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String firstName;
    private String lastName;

    @Column(unique = true)
    private String email;

    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    private Role role;

    private Boolean enabled;
    private LocalDateTime createdAt;

    // ---------- Authentification (jamais renvoye dans le JSON) ----------
    /** Mot de passe chiffre avec BCrypt. */
    @JsonIgnore
    private String password;

    /** Code de reinitialisation du mot de passe (mot de passe oublie). */
    @JsonIgnore
    private String resetCode;

    @JsonIgnore
    private LocalDateTime resetCodeExpiresAt;

    private LocalDateTime lastLoginAt;
}
