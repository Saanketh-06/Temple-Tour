
package com.templeconnect.service;

import com.templeconnect.entity.Temple;
import com.templeconnect.repository.TempleRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TempleService {

    private final TempleRepository templeRepository;

    public TempleService(TempleRepository templeRepository) {
        this.templeRepository = templeRepository;
    }

    // Add a new temple
    public Temple addTemple(Temple temple) {
        return templeRepository.save(temple);
    }

    // Get all temples for admin
public List<Temple> getAllTemples() {
    return templeRepository.findAll();
}

    // Get only active temples for public users
    public List<Temple> getAllActiveTemples() {
        return templeRepository.findByActiveTrue();
    }

    // Get temple by ID
    public Temple getTempleById(Long id) {
        return templeRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Temple not found with ID: " + id
                        ));
    }

    // Update temple
    public Temple updateTemple(Long id, Temple updatedTemple) {
        Temple existingTemple = getTempleById(id);

        existingTemple.setName(updatedTemple.getName());
        existingTemple.setCity(updatedTemple.getCity());
        existingTemple.setState(updatedTemple.getState());
        existingTemple.setAddress(updatedTemple.getAddress());
        existingTemple.setDescription(updatedTemple.getDescription());
        existingTemple.setOfficialBookingUrl(
                updatedTemple.getOfficialBookingUrl()
        );
        existingTemple.setImageUrl(updatedTemple.getImageUrl());
        existingTemple.setActive(updatedTemple.isActive());

        return templeRepository.save(existingTemple);
    }

    // Delete temple
    public void deleteTemple(Long id) {
        Temple temple = getTempleById(id);
        templeRepository.delete(temple);
    }


// Activate or deactivate a temple
public Temple updateTempleStatus(Long id, boolean active) {
    Temple temple = getTempleById(id);

    temple.setActive(active);

    return templeRepository.save(temple);
}


    // Search temples by name or city
    public List<Temple> searchTemples(String keyword) {
        return templeRepository
                .findByNameContainingIgnoreCaseOrCityContainingIgnoreCaseOrStateContainingIgnoreCase(
                        keyword,
                        keyword,
                        keyword
                );
    }

    // Filter active temples by city or state
public List<Temple> filterTemples(String city, String state) {

    return getAllActiveTemples().stream()
            .filter(temple ->
                    (city == null || city.isBlank()
                            || (temple.getCity() != null
                            && temple.getCity().toLowerCase()
                            .contains(city.toLowerCase())))
                    &&
                    (state == null || state.isBlank()
                            || (temple.getState() != null
                            && temple.getState().toLowerCase()
                            .contains(state.toLowerCase())))
            )
            .toList();
}
}

