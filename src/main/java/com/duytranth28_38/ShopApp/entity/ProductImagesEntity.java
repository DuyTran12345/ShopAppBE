package com.duytranth28_38.ShopApp.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Entity
@Table(name = "product_images")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductImagesEntity extends BaseEntity {
    String contentType;
    Long size;
    String md5Checksum;
    String path;
    String altText;
    boolean isPrimary;
    Integer displayOrder;
    String uploadBy;

    @ManyToOne
    @JoinColumn(name = "product_id")
    ProductEntity product;
}
