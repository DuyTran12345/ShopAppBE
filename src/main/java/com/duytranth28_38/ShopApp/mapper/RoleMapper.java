package com.duytranth28_38.ShopApp.mapper;

import com.duytranth28_38.ShopApp.dto.response.role.RoleResponse;
import com.duytranth28_38.ShopApp.entity.RoleEntity;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface RoleMapper {
    RoleResponse toRoleResponse(RoleEntity entity);
}
