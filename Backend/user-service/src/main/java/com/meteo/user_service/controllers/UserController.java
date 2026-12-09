package com.meteo.user_service.controllers;

import com.meteo.user_service.dto.FavoriteLocationRequest;
import com.meteo.user_service.dto.PreferenceRequest;
import com.meteo.user_service.dto.UserRequest;
import com.meteo.user_service.entities.FavoriteLocation;
import com.meteo.user_service.entities.Preference;
import com.meteo.user_service.entities.User;
import com.meteo.user_service.services.FavoriteLocationService;
import com.meteo.user_service.services.PreferenceService;
import com.meteo.user_service.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final PreferenceService preferenceService;
    private final FavoriteLocationService favoriteService;

    // ---------- User ----------
    @GetMapping
    public List<User> getAll() {
        return userService.findAll();
    }

    @GetMapping("/subscribers/city/{cityId}")
    public List<User> getSubscribersByCity(@PathVariable Long cityId) {
        return userService.findSubscribersByCity(cityId);
    }

    @GetMapping("/{id}")
    public User getById(@PathVariable Long id) {
        return userService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public User create(@Valid @RequestBody UserRequest request) {
        return userService.create(request);
    }

    @PutMapping("/{id}")
    public User update(@PathVariable Long id, @Valid @RequestBody UserRequest request) {
        return userService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        userService.delete(id);
    }

    // ---------- Preference (1 per user) ----------
    @GetMapping("/{id}/preference")
    public Preference getPreference(@PathVariable Long id) {
        return preferenceService.findByUserId(id);
    }

    @PutMapping("/{id}/preference")
    public Preference savePreference(@PathVariable Long id, @Valid @RequestBody PreferenceRequest request) {
        return preferenceService.save(id, request);
    }

    // ---------- Favorite locations (0..* per user) ----------
    @GetMapping("/{id}/favorites")
    public List<FavoriteLocation> getFavorites(@PathVariable Long id) {
        return favoriteService.findByUserId(id);
    }

    @PostMapping("/{id}/favorites")
    @ResponseStatus(HttpStatus.CREATED)
    public FavoriteLocation addFavorite(@PathVariable Long id, @Valid @RequestBody FavoriteLocationRequest request) {
        return favoriteService.add(id, request);
    }

    @DeleteMapping("/{id}/favorites/{favoriteId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeFavorite(@PathVariable Long id, @PathVariable Long favoriteId) {
        favoriteService.remove(id, favoriteId);
    }
}
