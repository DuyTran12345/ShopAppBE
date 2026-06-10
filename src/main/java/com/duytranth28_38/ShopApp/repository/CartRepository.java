package com.duytranth28_38.ShopApp.repository;

import com.duytranth28_38.ShopApp.entity.BannerEntity;
import com.duytranth28_38.ShopApp.entity.CartEntity;
import com.duytranth28_38.ShopApp.entity.ProductEntity;
import com.duytranth28_38.ShopApp.entity.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<CartEntity, Long> {
    Optional<CartEntity> findByIdAndUserAndDeletedAtIsNull(Long id, UserEntity user);
    List<CartEntity> findAllByDeletedAtIsNull();

    CartEntity findByProductAndUserAndDeletedAtIsNull(ProductEntity product, UserEntity user);
    Optional<CartEntity> findByUserAndDeletedAtIsNull(UserEntity user);
    Optional<CartEntity> findByIdAndDeletedAtIsNull(Long id);

    List<CartEntity> findAllByUserAndDeletedAtIsNull(UserEntity userEntity);

    int countByUserAndDeletedAtIsNull(UserEntity user);

    Page<CartEntity> findAllByUserAndDeletedAtIsNull(UserEntity user, Pageable pageable);

    List<CartEntity> findAllByIdInAndUserAndDeletedAtIsNull(List<Long> ids, UserEntity user);

}
