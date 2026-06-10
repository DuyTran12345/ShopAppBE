package com.duytranth28_38.ShopApp.repository.file;

import com.duytranth28_38.ShopApp.entity.FileManagementEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FileManagementRepository extends MongoRepository<FileManagementEntity, String> {
}
