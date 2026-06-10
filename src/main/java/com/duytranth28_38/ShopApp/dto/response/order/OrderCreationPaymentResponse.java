package com.duytranth28_38.ShopApp.dto.response.order;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderCreationPaymentResponse {
    Long id;
    String fullName;
    List<OrderDetailResponse> orderDetails;
    String shippingAddress;
    Double totalAmount;
    LocalDateTime createdTime;
    LocalDateTime paymentDeadline;
}
