package com.duytranth28_38.ShopApp.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "orders")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderEntity extends BaseEntity{
    @ManyToOne
    @JoinColumn(name = "user_id")
    UserEntity user;
    String shippingAddress;
    String shippingMethod;
    Double shippingFee;
    Double subtotal;

    @ManyToOne
    @JoinColumn(name = "coupon_id")
    CouponEntity coupon;
    Double discountAmount;
    Double totalAmount;
    String status;
    String note;

    @ManyToOne
    @JoinColumn(name = "payment_method_id")
    PaymentMethodEntity paymentMethod;

    LocalDateTime paymentDeadline;
    LocalDateTime paymentDate;
    boolean paymentStatus = false;
    String cartId;

    String fullName;
    String phone;
    String email;

    @OneToMany(mappedBy = "order",cascade = CascadeType.ALL,fetch = FetchType.LAZY)
    List<OrderDetailsEntity> orderDetails;

}
