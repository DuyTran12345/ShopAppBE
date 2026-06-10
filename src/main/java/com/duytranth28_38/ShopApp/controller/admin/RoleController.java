package com.duytranth28_38.ShopApp.controller.admin;

import com.duytranth28_38.ShopApp.dto.request.role.RoleRequest;
import com.duytranth28_38.ShopApp.dto.response.ApiResponse;
import com.duytranth28_38.ShopApp.dto.response.role.RoleResponse;
import com.duytranth28_38.ShopApp.service.interfaces.IRoleService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.kafka.shaded.com.google.protobuf.Api;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/roles")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RoleController {

    IRoleService roleService;

    @PostMapping
    ApiResponse<RoleResponse> createRole(@RequestBody RoleRequest request) {
        return ApiResponse.<RoleResponse>builder()
                .data(roleService.createRole(request))
                .build();
    }

    @GetMapping("/{id}")
    ApiResponse<RoleResponse> getRoleById(@PathVariable String id) {
        return ApiResponse.<RoleResponse>builder()
                .data(roleService.getRoleById(id))
                .build();
    }

    @GetMapping
    ApiResponse<List<RoleResponse>> getAllRoles() {
        return ApiResponse.<List<RoleResponse>>builder()
                .data(roleService.getAllRoles())
                .build();
    }

    @PutMapping
    ApiResponse<RoleResponse> updateRole(@RequestBody RoleRequest request) {
        return ApiResponse.<RoleResponse>builder()
                .data(roleService.updateRole(request))
                .build();
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteRole(@PathVariable String id) {
        roleService.deleteRoleById(id);
        return ResponseEntity.noContent().build();
    }
}
