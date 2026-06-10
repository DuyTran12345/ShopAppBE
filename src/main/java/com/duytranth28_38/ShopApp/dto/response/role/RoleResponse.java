package com.duytranth28_38.ShopApp.dto.response.role;

import com.duytranth28_38.ShopApp.entity.PermissionEntity;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RoleResponse {
    String name;
    String description;
    Set<PermissionEntity> permissions;
}
