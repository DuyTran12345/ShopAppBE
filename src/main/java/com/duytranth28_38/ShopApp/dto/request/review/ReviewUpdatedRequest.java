package com.duytranth28_38.ShopApp.dto.request.review;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReviewUpdatedRequest {

    @DecimalMin(value = "1.0", message = "REVIEW_RATING_TOO_LOW")
    @DecimalMax(value = "5.0", message = "REVIEW_RATING_TOO_HIGH")
    Double rating;
    String title;
    String content;
}
