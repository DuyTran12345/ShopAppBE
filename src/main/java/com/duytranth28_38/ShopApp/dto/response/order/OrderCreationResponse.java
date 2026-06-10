package com.duytranth28_38.ShopApp.dto.response.order;

import com.duytranth28_38.ShopApp.entity.OrderDetailsEntity;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderCreationResponse {
    Long id;
    String username;
    String shippingAddress;
    String shippingMethod;
    Double shippingFee;
    Double subtotal;
    String couponCode;
    Double discountAmount;
    Double totalAmount;
    String status;
    String note;
    String paymentMethodCode;
    LocalDateTime paymentDeadline;
    boolean paymentStatus;
    List<OrderDetailResponse> orderDetails;
    LocalDateTime createdTime;
}
