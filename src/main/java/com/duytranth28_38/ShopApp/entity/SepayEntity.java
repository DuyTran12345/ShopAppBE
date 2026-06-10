package com.duytranth28_38.ShopApp.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoId;

import java.time.LocalDateTime;
import java.util.UUID;

@Document("sepay_transaction")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SepayEntity {

    @MongoId
    String id = UUID.randomUUID().toString();
    Long sePayTransactionId;
    String gateway;
    LocalDateTime transactionDate;
    String accountNumber;
    String subAccount;
    Long amountIn;
    Long amountOut;
    Long accumulated;
    String code;
    String transferType;
    String transactionContent;

    @Indexed(unique = true)
    String referenceNumber;
    String body;
    LocalDateTime createdAt;

    @Builder.Default
    boolean deleted = false;
}
