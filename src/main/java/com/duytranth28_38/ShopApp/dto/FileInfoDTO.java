package com.duytranth28_38.ShopApp.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FileInfoDTO {
    String name;
    String originalFilename;
    String ownerId;
    String ownerType;
    String contentType;
    Long size;
    String md5CheckSum;
    String path;
    String url;
    Boolean isPrimary;
    Integer displayOrder;
    String altText;
    LocalDateTime uploadAt;
    Long uploadBy;
}
