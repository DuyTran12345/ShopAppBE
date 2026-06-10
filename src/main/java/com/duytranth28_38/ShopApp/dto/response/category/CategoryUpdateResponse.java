package com.duytranth28_38.ShopApp.dto.response.category;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CategoryUpdateResponse {
    Long id;
    String name;
    String description;
    String img;
    String status;
    LocalDateTime createdTime;
    LocalDateTime updatedTime;
}
