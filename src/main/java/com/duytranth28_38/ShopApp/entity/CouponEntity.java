package com.duytranth28_38.ShopApp.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Date;
import java.util.List;

@Entity
@Table(name = "coupon")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CouponEntity extends BaseEntity{
    String name;

    @Column(name = "code", nullable = false, unique = true)
    String code;

    String description;
    String discountType;
    Double discountValue;
    Double minOrderAmount;
    Double maxDiscountAmount;

    @Min(value = 1, message = "Tổng số lượt sử dụng / user phải là số dương")
    Integer usageLimitPerUser;

    @Min(value = 1, message = "Tổng số lượt sử dụng phải là số dương")
    Integer totalUsageLimit;
    @Builder.Default
    Integer usedCount = 0;
    Integer remainingCount;
    Date startDate;
    Date endDate;

    @OneToMany(mappedBy = "coupon", fetch = FetchType.LAZY)
    List<OrderEntity> orders;

    @OneToMany(mappedBy = "coupon", fetch = FetchType.LAZY)
    List<UseCouponEntity> useCoupon;

}
