package com.duytranth28_38.ShopApp.repository;

import com.duytranth28_38.ShopApp.entity.BannerEntity;
import com.duytranth28_38.ShopApp.entity.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<CategoryEntity, Long> {
    Optional<CategoryEntity> findByIdAndDeletedAtIsNull(Long id);
    List<CategoryEntity> findAllByStatusAndDeletedAtIsNull(String status);

    Optional<CategoryEntity> findByIdAndStatusAndDeletedAtIsNull(Long id, String status);
}
