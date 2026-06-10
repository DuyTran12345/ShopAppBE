package com.duytranth28_38.ShopApp.dto.response.coupon;

import com.duytranth28_38.ShopApp.entity.OrderEntity;
import com.duytranth28_38.ShopApp.entity.UseCouponEntity;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CouponResponse {
    Long id;
    String name;
    String code;
    String description;
    String discountType;
    Double discountValue;
    Double minOrderAmount;
    Double maxDiscountAmount;
    Integer usageLimitPerUser;
    Integer totalUsageLimit;
    Integer usedCount;
    Integer remainingCount;
    Date startDate;
    Date endDate;
    LocalDateTime createdTime;
    LocalDateTime updatedTime;
    List<OrderEntity> orders;
    List<UseCouponEntity> useCoupon;
}
