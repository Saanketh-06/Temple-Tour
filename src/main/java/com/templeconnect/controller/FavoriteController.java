
package com.templeconnect.controller;

import com.templeconnect.entity.Favorite;
import com.templeconnect.entity.Temple;
import com.templeconnect.service.FavoriteService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    // Add temple to favourites
    @PostMapping("/{templeId}")
    public ResponseEntity<?> addFavorite(
            Authentication authentication,
            @PathVariable Long templeId) {

        try {
            Favorite favorite = favoriteService.addFavorite(
                    authentication.getName(), templeId);

            return ResponseEntity.ok(
                    Map.of(
                            "message", "Temple added to favourites!",
                            "favoriteId", favorite.getId(),
                            "templeId", favorite.getTemple().getId()
                    )
            );

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }

    // Get logged-in user's favourites
    @GetMapping
    public ResponseEntity<?> getFavorites(
            Authentication authentication) {

        List<Favorite> favorites = favoriteService.getUserFavorites(
                authentication.getName());

        List<Map<String, Object>> response = favorites.stream()
                .map(favorite -> {
                    Temple temple = favorite.getTemple();

                    return Map.<String, Object>of(
                            "favoriteId", favorite.getId(),
                            "templeId", temple.getId(),
                            "name", temple.getName(),
                            "city", temple.getCity(),
                            "state", temple.getState()
                    );
                })
                .toList();

        return ResponseEntity.ok(response);
    }

    // Remove temple from favourites
    @DeleteMapping("/{templeId}")
    public ResponseEntity<?> removeFavorite(
            Authentication authentication,
            @PathVariable Long templeId) {

        try {
            favoriteService.removeFavorite(
                    authentication.getName(), templeId);

            return ResponseEntity.ok(
                    Map.of("message", "Temple removed from favourites!")
            );

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }
}
