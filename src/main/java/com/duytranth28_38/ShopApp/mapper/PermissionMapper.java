package com.duytranth28_38.ShopApp.mapper;

import com.duytranth28_38.ShopApp.dto.response.permission.PermissionResponse;
import com.duytranth28_38.ShopApp.entity.PermissionEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PermissionMapper {
    PermissionResponse toPermissionResponse(PermissionEntity permission);
}
