package com.duytranth28_38.ShopApp.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Entity
@Table(name = "otp")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OtpEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String id;


    Integer code;
    LocalDateTime expireTime;
    LocalDateTime verifyAt;
}
