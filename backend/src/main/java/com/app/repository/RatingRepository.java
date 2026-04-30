package com.app.repository;

import com.app.domain.Rating;
import com.app.domain.TargetType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RatingRepository extends JpaRepository<Rating, Long> {
    Optional<Rating> findByUserIdAndTargetTypeAndTargetId(Long userId, TargetType targetType, Long targetId);
}
