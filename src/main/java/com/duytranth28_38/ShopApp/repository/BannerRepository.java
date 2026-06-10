package com.duytranth28_38.ShopApp.repository;

import com.duytranth28_38.ShopApp.entity.BannerEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface BannerRepository extends MongoRepository<BannerEntity, String> {

    List<BannerEntity> findAllByOrderByDisplayOrderAsc();

}
