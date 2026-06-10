package com.duytranth28_38.ShopApp.dto.response.cart;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CartCalculationResponse {
    Double subtotal;
    Double discount;
    Double totalAmount;
}
