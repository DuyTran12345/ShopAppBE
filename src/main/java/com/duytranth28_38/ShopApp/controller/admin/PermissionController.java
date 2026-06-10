package com.duytranth28_38.ShopApp.controller.admin;

import com.duytranth28_38.ShopApp.dto.request.permission.PermissionRequest;
import com.duytranth28_38.ShopApp.dto.response.ApiResponse;
import com.duytranth28_38.ShopApp.dto.response.permission.PermissionResponse;
import com.duytranth28_38.ShopApp.service.interfaces.IPermissionService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/permissions")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PermissionController {

    IPermissionService permissionService;

    @PostMapping
    ApiResponse<PermissionResponse> createPermission(@RequestBody PermissionRequest request) {
        return ApiResponse.<PermissionResponse>builder()
                .data(permissionService.createPermission(request))
                .build();
    }

    @GetMapping("/{id}")
    ApiResponse<PermissionResponse> getPermissionById(@PathVariable String id) {
        return ApiResponse.<PermissionResponse>builder()
                .data(permissionService.getPermissionById(id))
                .build();
    }

    @GetMapping
    ApiResponse<List<PermissionResponse>> getAllPermissions() {
        return ApiResponse.<List<PermissionResponse>>builder()
                .data(permissionService.getAllPermissions())
                .build();
    }

    @PutMapping
    ApiResponse<PermissionResponse> updatePermission(@RequestBody PermissionRequest request) {
        return ApiResponse.<PermissionResponse>builder()
                .data(permissionService.updatePermission(request))
                .build();
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> deletePermission(@PathVariable String id) {
        permissionService.deletePermission(id);
        return ResponseEntity.noContent().build();
    }
}
