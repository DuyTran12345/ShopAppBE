package com.duytranth28_38.ShopApp.dto.request.cart;

import jakarta.validation.constraints.Min;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CartUpdatedRequest {
    @Min(value = 1, message = "Số lượng phải lớn hơn 0")
    Integer quantity;
}
