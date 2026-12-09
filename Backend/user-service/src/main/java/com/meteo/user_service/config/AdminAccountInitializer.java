package com.meteo.user_service.config;

import com.meteo.user_service.dto.UserRequest;
import com.meteo.user_service.entities.Role;
import com.meteo.user_service.repositories.UserRepository;
import com.meteo.user_service.services.AuthService;
import com.meteo.user_service.services.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Cree le compte administrateur au premier demarrage (identifiants dans application.yaml). */
@Configuration
public class AdminAccountInitializer {

    private static final Logger log = LoggerFactory.getLogger(AdminAccountInitializer.class);

    @Bean
    ApplicationRunner createAdminAccount(UserRepository users, UserService userService, AuthService authService,
                                         @Value("${app.admin.email:admin@meteo.tn}") String email,
                                         @Value("${app.admin.password:admin123}") String password) {
        return args -> {
            if (users.findByEmailIgnoreCase(email).isPresent()) {
                return;
            }
            var admin = userService.create(new UserRequest("Admin", "Meteo", email, null, Role.ADMIN, true));
            authService.setPassword(admin, password);
            log.info("Admin account created: {}", email);
        };
    }
}
