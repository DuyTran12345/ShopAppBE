package com.duytranth28_38.ShopApp.dto.response.brand;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BrandUpdateResponse {
    Long id;
    String name;
    String description;
    String logo;
    String status;
    LocalDateTime createdTime;
    LocalDateTime updatedTime;
}
