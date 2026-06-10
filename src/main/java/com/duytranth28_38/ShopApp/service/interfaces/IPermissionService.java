package com.duytranth28_38.ShopApp.service.interfaces;

import com.duytranth28_38.ShopApp.dto.request.permission.PermissionRequest;
import com.duytranth28_38.ShopApp.dto.response.permission.PermissionResponse;

import java.util.List;

public interface IPermissionService {
    PermissionResponse createPermission(PermissionRequest request);

    PermissionResponse getPermissionById(String id);

    List<PermissionResponse> getAllPermissions();

    PermissionResponse updatePermission(PermissionRequest request);

    void deletePermission(String id);
}
