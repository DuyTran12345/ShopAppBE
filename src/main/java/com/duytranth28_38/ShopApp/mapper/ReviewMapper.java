package com.duytranth28_38.ShopApp.mapper;

import com.duytranth28_38.ShopApp.dto.request.review.ReviewCreationRequest;
import com.duytranth28_38.ShopApp.dto.response.review.ReviewCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.review.ReviewProductResponse;
import com.duytranth28_38.ShopApp.dto.response.review.ReviewResponse;
import com.duytranth28_38.ShopApp.dto.response.review.ReviewUpdatedResponse;
import com.duytranth28_38.ShopApp.entity.ReviewEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.springframework.stereotype.Component;

@Mapper(componentModel = "spring"
        ,nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ReviewMapper {

    ReviewEntity toReviewEntityCreation(ReviewCreationRequest request);

    ReviewCreationResponse toReviewCreationResponse(ReviewEntity review);

    ReviewResponse toReviewResponse(ReviewEntity review);

    ReviewUpdatedResponse toReviewUpdatedResponse(ReviewEntity review);

    ReviewProductResponse toReviewProductResponse(ReviewEntity toReviewEntity);
}
