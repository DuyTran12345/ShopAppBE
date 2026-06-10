package com.duytranth28_38.ShopApp.service.interfaces;

import com.duytranth28_38.ShopApp.dto.request.role.RoleRequest;
import com.duytranth28_38.ShopApp.dto.response.role.RoleResponse;

import java.util.List;

public interface IRoleService {
    RoleResponse createRole(RoleRequest request);

    RoleResponse getRoleById(String id);

    List<RoleResponse> getAllRoles();

    RoleResponse updateRole(RoleRequest request);

    void deleteRoleById(String id);
}
