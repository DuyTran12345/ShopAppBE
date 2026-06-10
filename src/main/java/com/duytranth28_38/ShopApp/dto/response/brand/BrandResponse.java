package com.duytranth28_38.ShopApp.dto.response.brand;

import com.duytranth28_38.ShopApp.entity.ProductEntity;

import java.time.LocalDateTime;
import java.util.List;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BrandResponse {
    Long id;
    String name;
    String description;
    String logo;
    String status;
    LocalDateTime createdTime;

}
