package com.duytranth28_38.ShopApp.repository;

import com.duytranth28_38.ShopApp.entity.BannerEntity;
import com.duytranth28_38.ShopApp.entity.CouponEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CouponRepository extends JpaRepository<CouponEntity, Long> {
    boolean existsByCodeAndDeletedAtIsNull(String code);
    Optional<CouponEntity> findByIdAndDeletedAtIsNull(Long id);
    List<CouponEntity> findAllByDeletedAtIsNull();

    Optional<CouponEntity> findByCodeAndDeletedAtIsNull(String code);
}
