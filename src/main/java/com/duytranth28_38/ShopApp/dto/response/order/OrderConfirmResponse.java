package com.duytranth28_38.ShopApp.dto.response.order;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderConfirmResponse {
    Long id;
    Double subtotal;
    Double discountAmount;
    Double totalAmount;
    LocalDateTime createdTime;
    String status;
    String paymentMethodName;
    boolean paymentStatus;
    LocalDateTime paymentDeadline;
}
