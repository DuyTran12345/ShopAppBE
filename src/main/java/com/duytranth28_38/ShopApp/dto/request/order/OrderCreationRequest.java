package com.duytranth28_38.ShopApp.dto.request.order;

import com.duytranth28_38.ShopApp.enums.Status;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderCreationRequest {

    List<OrderItemRequest> item;
    String paymentMethodCode;
    String shippingAddress;
    String shippingMethod;
    Double shippingFee;

    String couponCode;

    @Builder.Default
    String status = Status.PENDING.name();
    String note;


}
