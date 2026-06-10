package com.duytranth28_38.ShopApp.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.sql.Date;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "user")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserEntity extends BaseEntity{

    @NotBlank(message = "username is required")
    @Column(name = "username", unique = true)
    String username;

    @NotBlank(message = "password is required")
    String password;

    @Builder.Default
    Integer money = 0;

    @NotBlank(message = "email is required")
    @Column(name = "email", unique = true)
    String email;

//    @NotBlank
    @Size(max = 10, message = "phone number max 10 length")
    @Column(name = "phone", unique = true)
    String phone;

    String firstName;
    String lastName;
    String avatar;
    Date dob;
    String address;
    LocalDateTime lastTimeLogin;
    LocalDateTime lastTimeLogout;
    LocalDateTime lastPasswordChange;
    LocalDateTime passwordResetLinkExpirationTime;
    boolean isResetPassword;

    boolean active;
    boolean ban;

    String ipAddress;
    String userAgent;

    String passNewRS;


    @OneToOne(cascade = CascadeType.PERSIST,orphanRemoval = true)
    @JoinColumn(name = "otp_id")
    OtpEntity otpEntity;

    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    Set<RoleEntity> roles;

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    List<CartEntity> carts;

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    List<OrderEntity> orders;

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    List<UseCouponEntity> useCoupons;

}
