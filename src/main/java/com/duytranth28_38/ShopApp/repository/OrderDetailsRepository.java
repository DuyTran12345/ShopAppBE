package com.duytranth28_38.ShopApp.repository;

import com.duytranth28_38.ShopApp.entity.BannerEntity;
import com.duytranth28_38.ShopApp.entity.OrderDetailsEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderDetailsRepository extends JpaRepository<OrderDetailsEntity, Long> {
//    List<OrderDetailsEntity> findAllByOrderAndDeletedAtIsNull();

}
