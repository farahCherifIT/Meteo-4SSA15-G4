package com.meteo.user_service.services;

import com.meteo.user_service.dto.AuthDtos.ChangePasswordRequest;
import com.meteo.user_service.dto.AuthDtos.ForgotPasswordResponse;
import com.meteo.user_service.dto.AuthDtos.LoginRequest;
import com.meteo.user_service.dto.AuthDtos.RegisterRequest;
import com.meteo.user_service.dto.AuthDtos.ResetPasswordRequest;
import com.meteo.user_service.dto.UserRequest;
import com.meteo.user_service.entities.Role;
import com.meteo.user_service.entities.User;
import com.meteo.user_service.exceptions.UnauthorizedException;
import com.meteo.user_service.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

/** Inscription, connexion, mot de passe oublie et changement de mot de passe. */
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final int RESET_CODE_MINUTES = 15;

    private final UserRepository userRepository;
    private final UserService userService;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final SecureRandom random = new SecureRandom();

    /** Cree un compte USER (avec sa preference par defaut et l'evenement UserCreated) puis enregistre le mot de passe. */
    @Transactional
    public User register(RegisterRequest r) {
        User user = userService.create(new UserRequest(
                r.firstName(), r.lastName(), r.email(), r.phoneNumber(), Role.USER, true));
        user.setPassword(encoder.encode(r.password()));
        return userRepository.save(user);
    }

    public User login(LoginRequest r) {
        User user = userRepository.findByEmailIgnoreCase(r.email())
                .orElseThrow(() -> new UnauthorizedException("Incorrect email or password"));
        if (user.getPassword() == null) {
            throw new UnauthorizedException(
                    "This account has no password yet: use \"Forgot password\" to create one");
        }
        if (!encoder.matches(r.password(), user.getPassword())) {
            throw new UnauthorizedException("Incorrect email or password");
        }
        if (!Boolean.TRUE.equals(user.getEnabled())) {
            throw new UnauthorizedException("This account is disabled");
        }
        user.setLastLoginAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    /**
     * Genere un code a 6 chiffres valable 15 minutes.
     * Pas de serveur e-mail dans le projet : le code est affiche dans la console et renvoye (demoCode).
     * Si l'e-mail est inconnu, la reponse est la meme mais sans code.
     */
    public ForgotPasswordResponse forgotPassword(String email) {
        String message = "If this email exists, a reset code has been generated (valid "
                + RESET_CODE_MINUTES + " minutes)";
        return userRepository.findByEmailIgnoreCase(email).map(user -> {
            String code = String.format("%06d", random.nextInt(1_000_000));
            user.setResetCode(encoder.encode(code));
            user.setResetCodeExpiresAt(LocalDateTime.now().plusMinutes(RESET_CODE_MINUTES));
            userRepository.save(user);
            log.info("Password reset code for {} : {}", user.getEmail(), code);
            return new ForgotPasswordResponse(message, code, RESET_CODE_MINUTES);
        }).orElse(new ForgotPasswordResponse(message, null, RESET_CODE_MINUTES));
    }

    public void resetPassword(ResetPasswordRequest r) {
        User user = userRepository.findByEmailIgnoreCase(r.email())
                .orElseThrow(() -> new UnauthorizedException("Invalid or expired code"));
        boolean valid = user.getResetCode() != null
                && user.getResetCodeExpiresAt() != null
                && user.getResetCodeExpiresAt().isAfter(LocalDateTime.now())
                && encoder.matches(r.code(), user.getResetCode());
        if (!valid) {
            throw new UnauthorizedException("Invalid or expired code");
        }
        user.setPassword(encoder.encode(r.newPassword()));
        user.setResetCode(null);
        user.setResetCodeExpiresAt(null);
        userRepository.save(user);
    }

    /** Changement depuis l'espace utilisateur : l'ancien mot de passe est demande s'il existe. */
    public void changePassword(Long userId, ChangePasswordRequest r) {
        User user = userService.findById(userId);
        if (user.getPassword() != null
                && (r.currentPassword() == null || !encoder.matches(r.currentPassword(), user.getPassword()))) {
            throw new UnauthorizedException("Current password is incorrect");
        }
        user.setPassword(encoder.encode(r.newPassword()));
        userRepository.save(user);
    }

    /** Utilise au demarrage pour creer le compte administrateur. */
    public void setPassword(User user, String rawPassword) {
        user.setPassword(encoder.encode(rawPassword));
        userRepository.save(user);
    }
}
