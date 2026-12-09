package com.meteo.user_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Requetes et reponses de l'authentification (connexion, inscription, mot de passe oublie). */
public final class AuthDtos {

    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank String firstName,
            @NotBlank String lastName,
            @NotBlank @Email String email,
            String phoneNumber,
            @NotBlank @Size(min = 6, message = "must contain at least 6 characters") String password) {
    }

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password) {
    }

    public record ForgotPasswordRequest(@NotBlank @Email String email) {
    }

    public record ResetPasswordRequest(
            @NotBlank @Email String email,
            @NotBlank String code,
            @NotBlank @Size(min = 6, message = "must contain at least 6 characters") String newPassword) {
    }

    public record ChangePasswordRequest(
            String currentPassword,
            @NotBlank @Size(min = 6, message = "must contain at least 6 characters") String newPassword) {
    }

    /**
     * Reponse de "mot de passe oublie".
     * Le projet n'a pas de serveur e-mail : le code est renvoye ici (demoCode) et affiche dans la console.
     */
    public record ForgotPasswordResponse(String message, String demoCode, int expiresInMinutes) {
    }
}
