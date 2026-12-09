package com.meteo.user_service.repositories;

import com.meteo.user_service.entities.Preference;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PreferenceRepository extends JpaRepository<Preference, Long> {

    Optional<Preference> findByUserId(Long userId);

    void deleteByUserId(Long userId);
}
