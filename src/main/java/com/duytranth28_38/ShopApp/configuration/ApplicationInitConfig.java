package com.duytranth28_38.ShopApp.configuration;

import com.duytranth28_38.ShopApp.entity.PermissionEntity;
import com.duytranth28_38.ShopApp.entity.RoleEntity;
import com.duytranth28_38.ShopApp.entity.UserEntity;
import com.duytranth28_38.ShopApp.enums.Role;
import com.duytranth28_38.ShopApp.repository.PermissionRepository;
import com.duytranth28_38.ShopApp.repository.RoleRepository;
import com.duytranth28_38.ShopApp.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;

@Slf4j
@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ApplicationInitConfig {

    PasswordEncoder passwordEncoder;
    RoleRepository roleRepository;
    PermissionRepository permissionRepository;
    UserRepository userRepository;

    @Bean
    ApplicationRunner applicationRunner() {

        return args -> {
            log.info("Init application...");
            createDefaultPermissions();
            createDefaultRoles();
            createDefaultAdmin();
        };
    }
    private void createDefaultPermissions() {
        List<String> defaultPermissions = Arrays.asList(
                "CREATE_USER", "READ_USER", "UPDATE_USER", "DELETE_USER",
                "CREATE_ROLE", "READ_ROLE", "UPDATE_ROLE", "DELETE_ROLE",
                "CREATE_PERMISSION", "READ_PERMISSION", "UPDATE_PERMISSION", "DELETE_PERMISSION"
        );

        for (String permission : defaultPermissions) {
            if (permissionRepository.findById(permission).isEmpty()) {
                PermissionEntity permissionEntity = PermissionEntity.builder()
                        .name(permission)
                        .description("Default " + permission + " permission")
                        .build();
                permissionRepository.save(permissionEntity);
                log.info("Created permission: {}", permission);
            }
        }
    }
    private void createDefaultRoles() {
        if (roleRepository.findById(Role.ADMIN.name()).isEmpty()) {
            Set<PermissionEntity> adminPermissions = new HashSet<>(
                    permissionRepository.findAll()
            );

            List<RoleEntity> rolesToCreate = Arrays.asList(
                    RoleEntity.builder()
                            .name(Role.ADMIN.name())
                            .description("Administrator role with full permissions")
                            .permissions(adminPermissions)
                            .build(),

                    RoleEntity.builder()
                            .name(Role.USER.name())
                            .description("User role with basic permissions")
                            .permissions(Collections.emptySet())
                            .build()
            );
            roleRepository.saveAll(rolesToCreate);
            log.info("Created {} default roles. ADMIN role has {} permissions",
                    rolesToCreate.size(), adminPermissions.size());
        }
    }
    private void createDefaultAdmin() {
        if (userRepository.findByUsername("admin").isEmpty()) {
            var roles = new HashSet<RoleEntity>();
            roleRepository.findById(Role.ADMIN.name()).ifPresent(roles::add);

            UserEntity user = UserEntity.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin"))
                    .email("duyprivate205@gmail.com")
                    .roles(roles)
                    .active(true)
                    .build();

            userRepository.save(user);
            log.warn("Tạo thành công tài khoản admin, mật khẩu mặc định là: admin, hãy đổi mật khẩu ngay");
        }
    }
}
