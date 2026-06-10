package com.duytranth28_38.ShopApp.repository;

import com.duytranth28_38.ShopApp.entity.PaymentMethodEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentMethodRepository extends JpaRepository<PaymentMethodEntity, Long> {

    Optional<PaymentMethodEntity> findByCode(String code);
    Optional<PaymentMethodEntity> findByCodeAndDeletedAtIsNull(String code);
    Optional<PaymentMethodEntity> findByIdAndDeletedAtIsNull(Long id);
    List<PaymentMethodEntity> findAllByDeletedAtIsNull();

    List<PaymentMethodEntity> findAllByDeletedAtIsNullOrderByDisplayOrderAsc();

}
