
package com.templeconnect.controller;

import org.springframework.web.bind.annotation.*;

import com.templeconnect.entity.Temple;
import com.templeconnect.service.TempleService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/temples")
public class PublicTempleController {

    private final TempleService templeService;

    public PublicTempleController(TempleService templeService) {
        this.templeService = templeService;
    }

    // Public API: Get all temples
    @GetMapping
    public ResponseEntity<List<Temple>> getAllTemples() {
        return ResponseEntity.ok(templeService.getAllActiveTemples());
    }

    // Public API: Get temple by ID
    @GetMapping("/{id}")
    public ResponseEntity<Temple> getTempleById(@PathVariable Long id) {
        return ResponseEntity.ok(templeService.getTempleById(id));
    }

    // Search temples by name or city
@GetMapping("/search")
public ResponseEntity<List<Temple>> searchTemples(
        @RequestParam String keyword) {
    return ResponseEntity.ok(templeService.searchTemples(keyword));
}

    // Filter temples by city or state
    @GetMapping("/filter")
    public ResponseEntity<List<Temple>> filterTemples(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String state) {

        return ResponseEntity.ok(
                templeService.filterTemples(city, state)
        );
    }
}
