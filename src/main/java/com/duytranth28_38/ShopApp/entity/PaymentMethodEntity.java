package com.duytranth28_38.ShopApp.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "payment_method")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PaymentMethodEntity extends BaseEntity{
    String name;

    @Column(name = "code", nullable = false, unique = true)
    String code;
    @Column(columnDefinition = "MEDIUMTEXT")
    String description;


    boolean online = true;
    String status;
    Integer displayOrder;

    @OneToMany(mappedBy = "paymentMethod", fetch = FetchType.LAZY)
    List<OrderEntity> orders;

}
