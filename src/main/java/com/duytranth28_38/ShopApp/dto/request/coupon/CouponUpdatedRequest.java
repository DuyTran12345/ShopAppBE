package com.duytranth28_38.ShopApp.dto.request.coupon;

import java.util.Date;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CouponUpdatedRequest {
    String name;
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
