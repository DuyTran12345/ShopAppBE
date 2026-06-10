package com.duytranth28_38.ShopApp.dto.response.coupon;

import jakarta.persistence.Column;

import java.time.LocalDateTime;
import java.util.Date;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CouponCreationResponse {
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
}
