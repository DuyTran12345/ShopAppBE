package com.duytranth28_38.ShopApp.mapper;

import com.duytranth28_38.ShopApp.dto.response.authentication.RegisterResponse;
import com.duytranth28_38.ShopApp.entity.UserEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AuthenticationMapper {
    RegisterResponse toRegisterResponse(UserEntity user);
}
