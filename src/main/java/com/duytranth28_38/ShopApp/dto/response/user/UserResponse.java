package com.duytranth28_38.ShopApp.dto.response.user;

import com.duytranth28_38.ShopApp.entity.RoleEntity;
import com.duytranth28_38.ShopApp.enums.Role;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.sql.Date;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserResponse {
    Long id;
    String username;
    String email;
    String phone;
    String firstName;
    String lastName;
    String avatar;
    Date dob;
    String address;
    LocalDateTime updatedTime;
    LocalDateTime createdTime;

    Set<RoleEntity> roles;
}
