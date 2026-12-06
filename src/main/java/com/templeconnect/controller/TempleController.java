
package com.templeconnect.controller;

import com.templeconnect.entity.Temple;
import com.templeconnect.service.TempleService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/temples")
public class TempleController {

    private final TempleService templeService;

    public TempleController(TempleService templeService) {
        this.templeService = templeService;
    }

    // Add a new temple
    @PostMapping
    public ResponseEntity<Temple> addTemple(@RequestBody Temple temple) {
        Temple savedTemple = templeService.addTemple(temple);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedTemple);
    }

    // Get all temples
    @GetMapping
    public ResponseEntity<List<Temple>> getAllTemples() {
        return ResponseEntity.ok(templeService.getAllTemples());
    }

    // Get temple by ID
    @GetMapping("/{id}")
    public ResponseEntity<Temple> getTempleById(@PathVariable Long id) {
        return ResponseEntity.ok(templeService.getTempleById(id));
    }

    // Update temple
    @PutMapping("/{id}")
    public ResponseEntity<Temple> updateTemple(
            @PathVariable Long id,
            @RequestBody Temple temple) {

        return ResponseEntity.ok(
                templeService.updateTemple(id, temple)
        );
    }

    // Delete temple
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteTemple(@PathVariable Long id) {
        templeService.deleteTemple(id);
        return ResponseEntity.ok("Temple deleted successfully!");
    }

    // Activate or deactivate a temple
@PutMapping("/{id}/status")
public ResponseEntity<Temple> updateTempleStatus(
        @PathVariable Long id,
        @RequestParam boolean active) {

    return ResponseEntity.ok(
            templeService.updateTempleStatus(id, active)
    );
}
}
