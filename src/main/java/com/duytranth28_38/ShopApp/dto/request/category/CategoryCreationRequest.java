package com.duytranth28_38.ShopApp.dto.request.category;

import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.web.multipart.MultipartFile;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CategoryCreationRequest {
    String name;
    String description;
    MultipartFile img;

    @Builder.Default
    Boolean isPrimary = false;

    @Builder.Default
    Integer displayOrder = 0;
    String altText;
}
