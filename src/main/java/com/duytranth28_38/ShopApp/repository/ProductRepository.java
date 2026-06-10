package com.duytranth28_38.ShopApp.repository;

import com.duytranth28_38.ShopApp.entity.CategoryEntity;
import com.duytranth28_38.ShopApp.entity.OrderEntity;
import com.duytranth28_38.ShopApp.entity.ProductEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<ProductEntity, Long> {
    Optional<ProductEntity> findByIdAndDeletedAtIsNull(Long id);
    List<ProductEntity> findAllByDeletedAtIsNull();
    Page<ProductEntity> findAllByStatusAndDeletedAtIsNull(String status,Pageable pageable);

    Page<ProductEntity> findAllByCategoryAndStatusAndDeletedAtIsNull(
            CategoryEntity category, String status, Pageable pageable);

    Optional<ProductEntity> findByIdAndStatusAndDeletedAtIsNull(Long id, String status);
}
