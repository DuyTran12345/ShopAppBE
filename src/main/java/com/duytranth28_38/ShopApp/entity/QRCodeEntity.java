package com.duytranth28_38.ShopApp.entity;

import jakarta.persistence.Column;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoId;

import java.time.LocalDateTime;
import java.util.UUID;

@Document("qr_code")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class QRCodeEntity {

    @MongoId
    @Builder.Default
    String id = UUID.randomUUID().toString();
    String userId;
    Long orderId;

    @CreatedDate
    LocalDateTime createdTime;

    @LastModifiedDate
    LocalDateTime updatedTime;
    String ipAddress;
    String status;
    String accountNumber;
    String accountName;
    String bankName;
    Double amount;
    String transactionContent;

    @Builder.Default
    String template = "TEMPLATE";

    @Builder.Default
    String download = "DOWNLOAD";
    String url;

    @Builder.Default
    boolean  deleted = false;

}
