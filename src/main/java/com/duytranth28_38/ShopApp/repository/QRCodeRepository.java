package com.duytranth28_38.ShopApp.repository;

import com.duytranth28_38.ShopApp.entity.QRCodeEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface QRCodeRepository extends MongoRepository<QRCodeEntity, String> {
    Optional<QRCodeEntity> findByUserIdAndUrlAndDeletedFalse(String userId, String url);

    Optional<QRCodeEntity> findByTransactionContentAndDeletedFalse(String transactionContent);
}
