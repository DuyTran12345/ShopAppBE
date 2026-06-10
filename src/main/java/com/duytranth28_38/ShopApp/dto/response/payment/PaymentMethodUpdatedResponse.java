package com.duytranth28_38.ShopApp.dto.response.payment;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PaymentMethodUpdatedResponse {
    Long id;
    String name;
    String code;
    String description;
    Integer displayOrder;
    String status;
    boolean online;
    LocalDateTime createdTime;
    LocalDateTime updatedTime;
}
