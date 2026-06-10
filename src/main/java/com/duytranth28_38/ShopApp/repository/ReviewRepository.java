package com.duytranth28_38.ShopApp.repository;

import com.duytranth28_38.ShopApp.entity.ReviewEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends MongoRepository<ReviewEntity, String> {
    Optional<ReviewEntity> findByIdAndUserId(String id, Long userId);

    List<ReviewEntity> findAllByUserId(Long userId);

    Optional<ReviewEntity> findByProductId(Long productId);

    Page<ReviewEntity> findAllByProductIdAndStatus(Long productId, String status,
                                                   Pageable pageable);
}
