package com.duytranth28_38.ShopApp.dto.response.product;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductUpdatedResponse {
    Long id;
    String name;
    String description;
    Double price;
    Double salePrice;
    String sku;
    String screenSize;
    String processor;
    String ram;
    String storage;
    String battery;
    String chargingPower;
    String operatingSystem;
    String graphicsCard;
    String keyboardType;
    String cameraMain;
    String cameraFront;
    String networkSupport;
    String weight;
    String dimensions;
    String color;
    String caseMaterial;
    String warrantyPeriod;
    Integer stockQuantity;
    Integer minStockLevel;
    String status;
    Boolean isFeatured;

    Long categoryId;
    Long brandId;
    List<String> images;
    LocalDateTime createdTime;
    LocalDateTime updatedTime;
}
