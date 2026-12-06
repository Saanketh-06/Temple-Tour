
package com.templeconnect.service;

import com.templeconnect.entity.Favorite;
import com.templeconnect.entity.Temple;
import com.templeconnect.entity.User;

import com.templeconnect.repository.FavoriteRepository;
import com.templeconnect.repository.TempleRepository;
import com.templeconnect.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    private final TempleRepository templeRepository;

    public FavoriteService(
            FavoriteRepository favoriteRepository,
            UserRepository userRepository,
            TempleRepository templeRepository) {

        this.favoriteRepository = favoriteRepository;
        this.userRepository = userRepository;
        this.templeRepository = templeRepository;
    }

    // Add a temple to favourites
    @Transactional
    public Favorite addFavorite(String email, Long templeId) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Temple temple = templeRepository.findById(templeId)
                .orElseThrow(() ->
                        new RuntimeException("Temple not found"));

        if (!temple.isActive()) {
            throw new RuntimeException("Temple is not active");
        }

        if (favoriteRepository.existsByUserAndTempleId(
                user, templeId)) {
            throw new RuntimeException(
                    "Temple is already in favourites");
        }

        Favorite favorite = new Favorite(user, temple);

        return favoriteRepository.save(favorite);
    }

    // Get all favourites of a user
    @Transactional(readOnly = true)
    public List<Favorite> getUserFavorites(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        return favoriteRepository.findByUser(user);
    }

    // Remove a temple from favourites
    @Transactional
    public void removeFavorite(String email, Long templeId) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Favorite favorite = favoriteRepository
                .findByUserAndTempleId(user, templeId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Favorite temple not found"));

        favoriteRepository.delete(favorite);
    }
}
