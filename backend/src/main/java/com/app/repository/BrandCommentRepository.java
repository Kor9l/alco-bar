package com.app.repository;

import com.app.domain.BrandComment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BrandCommentRepository extends JpaRepository<BrandComment, Long> {
    List<BrandComment> findByBrandId(Long brandId);
}
