package com.app.repository;

import com.app.domain.Photo;
import com.app.domain.TargetType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PhotoRepository extends JpaRepository<Photo, Long> {
    List<Photo> findByTargetTypeAndTargetId(TargetType targetType, Long targetId);
}
