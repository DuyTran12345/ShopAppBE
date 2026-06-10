package com.duytranth28_38.ShopApp.dto.response.category;

import com.duytranth28_38.ShopApp.entity.ProductEntity;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CategoryResponse {
    Long id;
    String name;
    String description;
    String img;
    String status;
    LocalDateTime createdTime;
//    List<ProductEntity> products;
}
