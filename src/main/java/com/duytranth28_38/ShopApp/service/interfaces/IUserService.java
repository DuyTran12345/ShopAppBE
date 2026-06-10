package com.duytranth28_38.ShopApp.service.interfaces;

import com.duytranth28_38.ShopApp.dto.request.user.UpdateProfileRequest;
import com.duytranth28_38.ShopApp.dto.request.user.UserCreationRequest;
import com.duytranth28_38.ShopApp.dto.request.user.UserUpdatedRequest;
import com.duytranth28_38.ShopApp.dto.response.user.UserCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.user.UserResponse;
import com.duytranth28_38.ShopApp.dto.response.user.UserResponseReview;
import com.duytranth28_38.ShopApp.dto.response.user.UserUpdatedResponse;
import com.nimbusds.jose.JOSEException;
import jakarta.validation.Valid;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.text.ParseException;
import java.util.List;

public interface IUserService {
    UserCreationResponse createUser(@Valid UserCreationRequest request);

    UserUpdatedResponse updateUser(Long userId, @Valid UserUpdatedRequest request);

    List<UserResponse> getAllUsers();

    UserResponse getUserById(Long userId);

    void deleteUserById(Long userId);

    UserResponse loadUserFromToken(String authHeader) throws ParseException, JOSEException;

    UserUpdatedResponse updateProfile(String authHeader, MultipartFile avatar, UpdateProfileRequest request)
            throws ParseException, JOSEException, IOException;

    UserResponseReview getUserReview(Long id);

    String cloneUser(int i);
}
