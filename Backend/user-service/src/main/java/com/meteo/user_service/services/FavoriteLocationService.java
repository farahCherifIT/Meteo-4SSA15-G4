package com.meteo.user_service.services;

import com.meteo.user_service.dto.FavoriteLocationRequest;
import com.meteo.user_service.entities.FavoriteLocation;
import com.meteo.user_service.exceptions.ConflictException;
import com.meteo.user_service.exceptions.ResourceNotFoundException;
import com.meteo.user_service.repositories.FavoriteLocationRepository;
import com.meteo.user_service.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FavoriteLocationService {

    private final FavoriteLocationRepository favoriteRepository;
    private final UserRepository userRepository;
    private final ReferenceChecker references;

    public List<FavoriteLocation> findByUserId(Long userId) {
        checkUser(userId);
        return favoriteRepository.findByUserId(userId);
    }

    public FavoriteLocation add(Long userId, FavoriteLocationRequest request) {
        checkUser(userId);
        references.requireCity(request.cityId());
        if (favoriteRepository.existsByUserIdAndCityId(userId, request.cityId())) {
            throw new ConflictException("City " + request.cityId() + " is already a favorite of user " + userId);
        }
        FavoriteLocation favorite = new FavoriteLocation();
        favorite.setUserId(userId);
        favorite.setCityId(request.cityId());
        favorite.setAddedAt(LocalDateTime.now());
        return favoriteRepository.save(favorite);
    }

    public void remove(Long userId, Long favoriteId) {
        checkUser(userId);
        FavoriteLocation favorite = favoriteRepository.findByIdAndUserId(favoriteId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("FavoriteLocation", favoriteId));
        favoriteRepository.delete(favorite);
    }

    private void checkUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", userId);
        }
    }
}
