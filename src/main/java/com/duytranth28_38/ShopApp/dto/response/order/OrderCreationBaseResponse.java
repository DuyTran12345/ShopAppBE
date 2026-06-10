package com.duytranth28_38.ShopApp.dto.response.order;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)

public class OrderCreationBaseResponse {
    Long id;
    Double subtotal;
    Double discountAmount;
    Double totalAmount;
    Double shippingFee;

    String code;

    List<OrderDetailResponse> orderDetails;
    LocalDateTime createdTime;
}
