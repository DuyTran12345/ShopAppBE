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

public class OrderUserResponse {
    Long id;
    Double subtotal;
    Double discountAmount;
    Double totalAmount;
    String status;

    LocalDateTime paymentDeadline;

    LocalDateTime createdTime;
    List<OrderDetailResponse> orderDetails;
}
