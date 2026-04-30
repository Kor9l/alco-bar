package com.app.repository;

import com.app.domain.NotificationSubscription;
import com.app.domain.TargetType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationSubscriptionRepository extends JpaRepository<NotificationSubscription, Long> {
    List<NotificationSubscription> findByUserId(Long userId);
    Optional<NotificationSubscription> findByUserIdAndTargetTypeAndTargetId(Long userId, TargetType targetType, Long targetId);
}
