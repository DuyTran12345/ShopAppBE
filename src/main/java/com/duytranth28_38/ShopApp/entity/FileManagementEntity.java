package com.duytranth28_38.ShopApp.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document("file_management")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FileManagementEntity {
    @Id
    String id;
    String ownerId;
    String ownerType;
    String originalFilename;
    String contentType;
    String altText;
    Long size;
    String md5CheckSum;
    String path;
    Integer displayOrder;
    Boolean isPrimary;
    LocalDateTime uploadAt;
    Long uploadBy;
}
