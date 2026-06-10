package com.duytranth28_38.ShopApp.repository;

import com.duytranth28_38.ShopApp.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByIdAndDeletedAtIsNull(Long userId);
    List<UserEntity> findAllByDeletedAtIsNull();
    Optional<UserEntity> findByUsernameAndDeletedAtIsNull(String username);
    Optional<UserEntity> findByUsernameAndEmailAndDeletedAtIsNull(String username, String email);
    boolean existsByEmail(String email);

    Optional<UserEntity> findByUsername(String userName);

    Optional<UserEntity> findByEmail(String email);
}
