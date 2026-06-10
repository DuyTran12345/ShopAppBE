package com.duytranth28_38.ShopApp.repository;

import com.duytranth28_38.ShopApp.entity.BannerEntity;
import com.duytranth28_38.ShopApp.entity.InvalidatedTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface InvalidatedTokenRepository extends MongoRepository<InvalidatedTokenEntity, String> {
}
