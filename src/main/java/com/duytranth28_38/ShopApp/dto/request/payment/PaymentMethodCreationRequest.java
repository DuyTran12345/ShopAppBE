package com.duytranth28_38.ShopApp.dto.request.payment;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PaymentMethodCreationRequest {
    String name;
    String code;
    String description;
    Integer displayOrder;
    String status;
}
