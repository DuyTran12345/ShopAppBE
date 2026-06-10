package com.duytranth28_38.ShopApp.service.impl;

import com.duytranth28_38.ShopApp.dto.request.role.RoleRequest;
import com.duytranth28_38.ShopApp.dto.response.role.RoleResponse;
import com.duytranth28_38.ShopApp.entity.RoleEntity;
import com.duytranth28_38.ShopApp.exception.AppException;
import com.duytranth28_38.ShopApp.exception.ErrorCode;
import com.duytranth28_38.ShopApp.mapper.RoleMapper;
import com.duytranth28_38.ShopApp.repository.PermissionRepository;
import com.duytranth28_38.ShopApp.repository.RoleRepository;
import com.duytranth28_38.ShopApp.service.interfaces.IRoleService;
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

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RoleServiceImpl implements IRoleService {

    RoleRepository roleRepository;
    PermissionRepository permissionRepository;

    RoleMapper roleMapper;

    @PersistenceContext
    @NonFinal
    EntityManager entityManager;

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public RoleResponse createRole(RoleRequest request) {
        var permission = permissionRepository.findAllById(request.getPermission());
        RoleEntity role = RoleEntity.builder()
                .name(request.getName())
                .description(request.getDescription())
                .permissions(new HashSet<>(permission))
                .build();
        try {
            entityManager.persist(role);
            entityManager.flush();
            return roleMapper.toRoleResponse(role);
        } catch (DataIntegrityViolationException | PersistenceException e) {
            throw new AppException(ErrorCode.ROLE_EXISTED);
        }

    }
    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public RoleResponse getRoleById(String id) {
        RoleEntity role = roleRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_FOUND));

        return roleMapper.toRoleResponse(role);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public List<RoleResponse> getAllRoles() {
        List<RoleEntity> roles = roleRepository.findAll();
        if (roles.isEmpty()) throw new AppException(ErrorCode.ROLE_NOT_FOUND);

        return roles.stream()
                .map(roleMapper::toRoleResponse)
                .toList();
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public RoleResponse updateRole(RoleRequest request) {
        RoleEntity role = roleRepository.findById(request.getName())
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_FOUND));

        role.setDescription(request.getDescription());
        return roleMapper.toRoleResponse(roleRepository.save(role));
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteRoleById(String id) {
        RoleEntity role = roleRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_FOUND));
        roleRepository.delete(role);
    }
}
