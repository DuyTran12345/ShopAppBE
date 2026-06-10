package com.duytranth28_38.ShopApp.dto.request.order;

import java.util.List;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderCreationBaseRequest {
    List<OrderItemRequest> item;
}
