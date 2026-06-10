package com.duytranth28_38.ShopApp.dto.response.cart;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CartResponse {
    Long id;
    Long userId;
    Long productId;
    Integer quantity;
    Double price;
    LocalDateTime createdTime;
    LocalDateTime updatedTime;
}
