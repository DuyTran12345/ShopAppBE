package com.duytranth28_38.ShopApp.dto.request.file;

import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FileUploadRequest {
    MultipartFile file;
    Boolean isPrimary;
    Integer displayOrder;
    String altText;
    String ownerId;
    String ownerType;
    LocalDateTime uploadAt;
    Long uploadBy;
}
