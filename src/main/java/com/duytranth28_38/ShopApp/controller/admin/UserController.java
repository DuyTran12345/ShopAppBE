package com.duytranth28_38.ShopApp.controller.admin;

import com.duytranth28_38.ShopApp.dto.request.user.UpdateProfileRequest;
import com.duytranth28_38.ShopApp.dto.request.user.UserCreationRequest;
import com.duytranth28_38.ShopApp.dto.request.user.UserUpdatedRequest;
import com.duytranth28_38.ShopApp.dto.response.ApiResponse;
import com.duytranth28_38.ShopApp.dto.response.user.UserCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.user.UserResponse;
import com.duytranth28_38.ShopApp.dto.response.user.UserResponseReview;
import com.duytranth28_38.ShopApp.dto.response.user.UserUpdatedResponse;

import com.duytranth28_38.ShopApp.service.interfaces.IUserService;
import com.nimbusds.jose.JOSEException;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.text.ParseException;
import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserController {
    IUserService userService;

    @PostMapping
    ApiResponse<UserCreationResponse> createUser(@Valid @RequestBody UserCreationRequest request) {
        return ApiResponse.<UserCreationResponse>builder()
                .data(userService.createUser(request))
                .build();
    }
    @PutMapping("/{userId}")
    ApiResponse<UserUpdatedResponse> updateUser(@PathVariable Long userId,
                                                @Valid @RequestBody UserUpdatedRequest request) {
        return ApiResponse.<UserUpdatedResponse>builder()
                .data(userService.updateUser(userId,request))
                .build();
    }
    @GetMapping
    ApiResponse<List<UserResponse>> getAllUsers() {
        return ApiResponse.<List<UserResponse>>builder()
                .data(userService.getAllUsers())
                .build();
    }
    @GetMapping("/{userId}")
    ApiResponse<UserResponse> getUserById(@PathVariable Long userId) {
        return ApiResponse.<UserResponse>builder()
                .data(userService.getUserById(userId))
                .build();
    }
    @DeleteMapping("/{userId}")
    ResponseEntity<Void> deleteUserById(@PathVariable Long userId) {
        userService.deleteUserById(userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/profile")
    ApiResponse<UserResponse> loadUserFromToken(@RequestHeader("Authorization") String authHeader)
            throws ParseException, JOSEException {
        return ApiResponse.<UserResponse>builder()
                .data(userService.loadUserFromToken(authHeader))
                .build();
    }
    @PutMapping("/profile")
    ApiResponse<UserUpdatedResponse> updateProfile(@RequestHeader("Authorization") String authHeader,
                                                   @RequestPart(value = "avatar", required = false)
                                                   MultipartFile avatar,
                                                   @ModelAttribute UpdateProfileRequest request)
            throws ParseException, JOSEException, IOException {
        return ApiResponse.<UserUpdatedResponse>builder()
                .data(userService.updateProfile(authHeader,avatar,request))
                .build();
    }

    @GetMapping("/profile/{id}")
    ApiResponse<UserResponseReview> getUserReview(@PathVariable("id") Long id) {
        return ApiResponse.<UserResponseReview>builder()
                .data(userService.getUserReview(id))
                .build();
    }

    @PostMapping("/clone/{i}")
    ResponseEntity<String> cloneUser(@PathVariable("i") int i) {
        return ResponseEntity.ok(userService.cloneUser(i));
    }
    
}
