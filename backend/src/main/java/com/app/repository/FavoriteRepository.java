package com.app.repository;

import com.app.domain.Favorite;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    List<Favorite> findByUserId(Long userId);
    Optional<Favorite> findByUserIdAndTargetTypeAndTargetId(Long userId, com.app.domain.TargetType targetType, Long targetId);
}
