package com.duytranth28_38.ShopApp.repository;


import com.duytranth28_38.ShopApp.entity.OtpEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OtpRepository extends JpaRepository<OtpEntity, String> {
    OtpEntity findByCode(Integer code);
}
