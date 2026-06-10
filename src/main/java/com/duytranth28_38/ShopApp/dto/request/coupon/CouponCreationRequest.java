package com.duytranth28_38.ShopApp.dto.request.coupon;

import jakarta.persistence.Column;

import java.util.Date;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CouponCreationRequest {
    String name;
    String code;
    String description;
    String discountType;
    Double discountValue;
    Double minOrderAmount;
    Double maxDiscountAmount;
    Integer usageLimitPerUser;
    Integer totalUsageLimit;
    Date startDate;
    Date endDate;
}
