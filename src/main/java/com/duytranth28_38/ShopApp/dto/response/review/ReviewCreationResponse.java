package com.duytranth28_38.ShopApp.dto.response.review;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReviewCreationResponse
{
    String id;
    Long userId;
    Long productId;
    Double rating;
    String title;
    String content;
    String status;
    LocalDateTime createdTime;
}
