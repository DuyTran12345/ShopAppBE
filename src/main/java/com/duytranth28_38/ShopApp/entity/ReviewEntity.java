package com.duytranth28_38.ShopApp.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoId;

import java.time.LocalDateTime;

@Document
@Table(name = "review")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReviewEntity {
    @MongoId
    String id;
    Long userId;
    Long productId;
    Long orderId;

    @DecimalMin(value = "1.0", message = "Tối thiểu 1 sao!")
    @DecimalMax(value = "5.0", message = "Tối đa 5 sao!")
    Double rating;
    String title;
    String content;
    String status;
    LocalDateTime createdTime;
    LocalDateTime updatedTime;
}
