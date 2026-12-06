
package com.templeconnect.repository;

import com.templeconnect.entity.Temple;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TempleRepository extends JpaRepository<Temple, Long> {

    // Get only active temples
    List<Temple> findByActiveTrue();

    // Search temples by name, city, or state
    List<Temple> findByNameContainingIgnoreCaseOrCityContainingIgnoreCaseOrStateContainingIgnoreCase(
            String name,
            String city,
            String state
    );
}
