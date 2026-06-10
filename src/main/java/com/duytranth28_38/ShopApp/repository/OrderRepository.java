package com.duytranth28_38.ShopApp.repository;

import com.duytranth28_38.ShopApp.entity.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {
    OrderEntity findByCouponAndUserAndDeletedAtIsNull(CouponEntity coupon, UserEntity user);

    Optional<OrderEntity> findByIdAndUserAndDeletedAtIsNull(Long id, UserEntity user);

    List<OrderEntity> findAllByUserAndDeletedAtIsNull(UserEntity user);

    Optional<OrderEntity> findByIdAndDeletedAtIsNull(Long id);

    Optional<OrderEntity> findByIdAndUserAndStatusAndDeletedAtIsNull(Long id, UserEntity user, String status);

    Optional<OrderEntity> findByIdAndUserAndPaymentMethod(Long id, UserEntity user, PaymentMethodEntity paymentMethod);

    Page<OrderEntity> findByUserAndDeletedAtIsNull(UserEntity user, Pageable pageable);

    Page<OrderEntity> findByUserAndStatusAndDeletedAtIsNull(UserEntity user, String status, Pageable pageable);


    int countByUserAndDeletedAtIsNull(UserEntity user);
    int countByUserAndStatusAndDeletedAtIsNull(UserEntity user, String status);

}
