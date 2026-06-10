package com.duytranth28_38.ShopApp.repository;

import com.duytranth28_38.ShopApp.entity.BannerEntity;
import com.duytranth28_38.ShopApp.entity.BrandEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BrandRepository extends JpaRepository<BrandEntity, Long> {
    Optional<BrandEntity> findByIdAndDeletedAtIsNull(Long id);

    List<BrandEntity> findAllByStatusAndDeletedAtIsNull(String status);

    Optional<BrandEntity> findByIdAndStatusAndDeletedAtIsNull(Long Id, String status);
}
