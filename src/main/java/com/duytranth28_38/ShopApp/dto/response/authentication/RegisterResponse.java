package com.duytranth28_38.ShopApp.dto.response.authentication;

import java.time.LocalDateTime;
import java.util.Set;

import com.duytranth28_38.ShopApp.entity.RoleEntity;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RegisterResponse {
    Long id;
    String username;
    String email;
    LocalDateTime createdTime;
    Set<RoleEntity> roles;
}
