package com.duytranth28_38.ShopApp.dto.request.payment;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SepayWebhookRequest {
    Long id;
    String gateway;
    String transactionDate;
    String accountNumber;
    String code;
    String content;
    String transferType;
    Long transferAmount;
    Long accumulated;
    String subAccount;
    String referenceCode;
    String description;
}
