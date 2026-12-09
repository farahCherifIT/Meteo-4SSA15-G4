package com.meteo.user_service.services;

import com.meteo.user_service.dto.UserRequest;
import com.meteo.user_service.entities.FavoriteLocation;
import com.meteo.user_service.entities.Preference;
import com.meteo.user_service.entities.Role;
import com.meteo.user_service.entities.TemperatureUnit;
import com.meteo.user_service.entities.User;
import com.meteo.user_service.events.UserEventPublisher;
import com.meteo.user_service.exceptions.ConflictException;
import com.meteo.user_service.exceptions.ResourceNotFoundException;
import com.meteo.user_service.repositories.FavoriteLocationRepository;
import com.meteo.user_service.repositories.PreferenceRepository;
import com.meteo.user_service.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PreferenceRepository preferenceRepository;
    private final FavoriteLocationRepository favoriteRepository;
    private final UserEventPublisher eventPublisher;

    public List<User> findAll() {
        return userRepository.findAll();
    }

    /** Enabled users who saved the city as favorite and accept notifications (used by notification-service). */
    public List<User> findSubscribersByCity(Long cityId) {
        List<Long> userIds = favoriteRepository.findByCityId(cityId).stream()
                .map(FavoriteLocation::getUserId)
                .distinct()
                .toList();
        return userRepository.findAllById(userIds).stream()
                .filter(user -> Boolean.TRUE.equals(user.getEnabled()))
                .filter(user -> preferenceRepository.findByUserId(user.getId())
                        .map(p -> Boolean.TRUE.equals(p.getNotificationsEnabled()))
                        .orElse(true))
                .toList();
    }

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    /** Creates the user and its default preference (User 1 - 1 Preference). */
    @Transactional
    public User create(UserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("Email " + request.email() + " already exists");
        }
        User user = new User();
        user.setCreatedAt(LocalDateTime.now());
        User saved = userRepository.save(apply(user, request));

        Preference preference = new Preference();
        preference.setUserId(saved.getId());
        preference.setTemperatureUnit(TemperatureUnit.CELSIUS);
        preference.setLanguage("fr");
        preference.setNotificationsEnabled(true);
        preferenceRepository.save(preference);
        eventPublisher.publishUserCreated(saved);
        return saved;
    }

    public User update(Long id, UserRequest request) {
        User user = findById(id);
        if (userRepository.existsByEmailAndIdNot(request.email(), id)) {
            throw new ConflictException("Email " + request.email() + " already exists");
        }
        return userRepository.save(apply(user, request));
    }

    /** Deleting a user also deletes its preference and favorite locations. */
    @Transactional
    public void delete(Long id) {
        User user = findById(id);
        preferenceRepository.deleteByUserId(id);
        favoriteRepository.deleteByUserId(id);
        userRepository.delete(user);
    }

    private User apply(User user, UserRequest r) {
        user.setFirstName(r.firstName());
        user.setLastName(r.lastName());
        user.setEmail(r.email());
        user.setPhoneNumber(r.phoneNumber());
        user.setRole(r.role() == null ? Role.USER : r.role());
        user.setEnabled(r.enabled() == null || r.enabled());
        return user;
    }
}
