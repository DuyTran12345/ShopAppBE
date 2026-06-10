package com.duytranth28_38.ShopApp.mapper;

import com.duytranth28_38.ShopApp.dto.request.user.UpdateProfileRequest;
import com.duytranth28_38.ShopApp.dto.response.user.UserCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.user.UserResponse;
import com.duytranth28_38.ShopApp.dto.response.user.UserResponseReview;
import com.duytranth28_38.ShopApp.dto.response.user.UserUpdatedResponse;
import com.duytranth28_38.ShopApp.entity.UserEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserCreationResponse toUserCreationResponse(UserEntity user);
    UserUpdatedResponse toUserUpdatedResponse(UserEntity user);
    UserResponse toResponse(UserEntity user);

    UserEntity toUserEntityUpdateProfile(UpdateProfileRequest request);

    UserResponseReview toUserResponseReview(UserEntity user);

}
