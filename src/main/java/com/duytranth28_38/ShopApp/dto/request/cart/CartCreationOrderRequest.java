package com.duytranth28_38.ShopApp.dto.request.cart;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CartCreationOrderRequest {
    List<Long> cartId;
    String code;
}
