package com.duytranth28_38.ShopApp.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Entity
@Table(name = "brand")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BrandEntity extends BaseEntity{
    String name;
    @Column(columnDefinition = "MEDIUMTEXT")
    String description;
    String logo;
    String status;

    @OneToMany(mappedBy = "brand", fetch = FetchType.LAZY)
    List<ProductEntity> products;
}
