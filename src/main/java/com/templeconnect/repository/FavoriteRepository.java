
package com.templeconnect.repository;

import com.templeconnect.entity.Favorite;
import com.templeconnect.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository
        extends JpaRepository<Favorite, Long> {

    List<Favorite> findByUser(User user);

    Optional<Favorite> findByUserAndTempleId(
            User user,
            Long templeId
    );

    boolean existsByUserAndTempleId(
            User user,
            Long templeId
    );
}
