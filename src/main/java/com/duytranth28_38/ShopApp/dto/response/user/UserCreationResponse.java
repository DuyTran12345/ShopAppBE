package com.duytranth28_38.ShopApp.dto.response.user;

import com.duytranth28_38.ShopApp.entity.RoleEntity;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserCreationResponse {
    String username;
    String email;
    Set<RoleEntity> roles;
}
