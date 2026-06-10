package com.duytranth28_38.ShopApp.dto.response.cart;

import jakarta.validation.constraints.Min;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CartCreationResponse {
    Long id;
    Long userId;
    Long productId;
    @Min(value = 1, message = "Số lượng phải lớn hơn 0")
    Integer quantity;
    Double price;
    LocalDateTime createdTime;
}
