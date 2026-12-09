package com.meteo.user_service.services;

import com.meteo.user_service.dto.PreferenceRequest;
import com.meteo.user_service.entities.Preference;
import com.meteo.user_service.exceptions.ResourceNotFoundException;
import com.meteo.user_service.repositories.PreferenceRepository;
import com.meteo.user_service.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PreferenceService {

    private final PreferenceRepository preferenceRepository;
    private final UserRepository userRepository;

    public Preference findByUserId(Long userId) {
        checkUser(userId);
        return preferenceRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Preference of user", userId));
    }

    /** Creates or updates the single preference of the user. */
    public Preference save(Long userId, PreferenceRequest request) {
        checkUser(userId);
        Preference preference = preferenceRepository.findByUserId(userId).orElseGet(Preference::new);
        preference.setUserId(userId);
        preference.setTemperatureUnit(request.temperatureUnit());
        preference.setLanguage(request.language());
        preference.setNotificationsEnabled(request.notificationsEnabled());
        return preferenceRepository.save(preference);
    }

    private void checkUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", userId);
        }
    }
}
