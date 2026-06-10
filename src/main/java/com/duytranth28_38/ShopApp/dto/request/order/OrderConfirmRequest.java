package com.duytranth28_38.ShopApp.dto.request.order;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderConfirmRequest
{
    String fullName;
    String phone;
    String email;
    String note;
    String shippingAddress;
    String couponCode;
    String paymentMethodCode;
}
