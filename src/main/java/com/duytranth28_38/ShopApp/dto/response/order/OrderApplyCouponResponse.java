package com.duytranth28_38.ShopApp.dto.response.order;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderApplyCouponResponse {
    String code;
    Double discountAmount;
    Double totalAmount;
}
