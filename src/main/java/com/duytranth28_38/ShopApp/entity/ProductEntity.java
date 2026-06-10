package com.duytranth28_38.ShopApp.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "product")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductEntity extends BaseEntity {
    String name;
    @Column(columnDefinition = "MEDIUMTEXT")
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

    @Column(columnDefinition = "MEDIUMTEXT")
    String images;

    @ManyToOne
    @JoinColumn(name = "category_id")
    CategoryEntity category;

    @ManyToOne
    @JoinColumn(name = "brand_id")
    BrandEntity brand;

    @OneToMany(mappedBy = "product",fetch = FetchType.LAZY)
    List<ProductImagesEntity> productImages;

    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY)
    List<CartEntity> carts;

    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY)
    List<OrderDetailsEntity> orderDetails;
}
