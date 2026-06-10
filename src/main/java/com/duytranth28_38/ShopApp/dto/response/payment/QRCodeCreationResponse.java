package com.duytranth28_38.ShopApp.dto.response.payment;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class QRCodeCreationResponse {
    String url;
    String accountNumber;
    String accountName;
    String bankName;
    Double amount;
    String transactionContent;
}
