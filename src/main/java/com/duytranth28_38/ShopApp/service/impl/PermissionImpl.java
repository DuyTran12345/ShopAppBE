package com.duytranth28_38.ShopApp.service.impl;

import com.duytranth28_38.ShopApp.dto.request.permission.PermissionRequest;
import com.duytranth28_38.ShopApp.dto.response.permission.PermissionResponse;
import com.duytranth28_38.ShopApp.entity.PermissionEntity;
import com.duytranth28_38.ShopApp.exception.AppException;
import com.duytranth28_38.ShopApp.exception.ErrorCode;
import com.duytranth28_38.ShopApp.mapper.PermissionMapper;
import com.duytranth28_38.ShopApp.repository.PermissionRepository;
import com.duytranth28_38.ShopApp.service.interfaces.IPermissionService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PermissionImpl implements IPermissionService {

    PermissionRepository permissionRepository;

    PermissionMapper permissionMapper;

    @PersistenceContext
    @NonFinal
    EntityManager entityManager;

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public PermissionResponse createPermission(PermissionRequest request) {
        PermissionEntity permission = PermissionEntity.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();
        try {
            entityManager.persist(permission);
            entityManager.flush();
            return permissionMapper.toPermissionResponse(permission);
        } catch (DataIntegrityViolationException | PersistenceException e) {
            throw new AppException(ErrorCode.PERMISSION_EXISTED);
        }
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public PermissionResponse getPermissionById(String id) {
        PermissionEntity permission = permissionRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PERMISSION_NOT_FOUND));
        return permissionMapper.toPermissionResponse(permission);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public List<PermissionResponse> getAllPermissions() {
        List<PermissionEntity> permissions = permissionRepository.findAll();
        if (permissions.isEmpty()) throw new AppException(ErrorCode.PERMISSION_NOT_FOUND);

        return permissions.stream()
                .map(permissionMapper::toPermissionResponse)
                .toList();
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public PermissionResponse updatePermission(PermissionRequest request) {
        PermissionEntity permission = permissionRepository.findById(request.getName())
                .orElseThrow(() -> new AppException(ErrorCode.PERMISSION_NOT_FOUND));

        permission.setDescription(request.getDescription());
        return permissionMapper.toPermissionResponse(permissionRepository.save(permission));
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deletePermission(String id) {
        PermissionEntity permission = permissionRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PERMISSION_NOT_FOUND));
        permissionRepository.delete(permission);
    }
}
