package com.meteo.user_service.repositories;

import com.meteo.user_service.entities.FavoriteLocation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FavoriteLocationRepository extends JpaRepository<FavoriteLocation, Long> {

    List<FavoriteLocation> findByUserId(Long userId);

    List<FavoriteLocation> findByCityId(Long cityId);

    Optional<FavoriteLocation> findByIdAndUserId(Long id, Long userId);

    boolean existsByUserIdAndCityId(Long userId, Long cityId);

    void deleteByUserId(Long userId);
}
