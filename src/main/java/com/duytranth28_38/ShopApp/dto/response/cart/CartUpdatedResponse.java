package com.duytranth28_38.ShopApp.dto.response.cart;

import java.time.LocalDateTime;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CartUpdatedResponse {
    Long id;
    Long userId;
    Long productId;
    Integer quantity;
    Double price;
    LocalDateTime createdTime;
    LocalDateTime updatedTime;
}
