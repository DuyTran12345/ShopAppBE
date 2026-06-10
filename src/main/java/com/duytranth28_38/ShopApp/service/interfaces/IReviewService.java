package com.duytranth28_38.ShopApp.service.interfaces;

import com.duytranth28_38.ShopApp.dto.request.review.ReviewCreationRequest;
import com.duytranth28_38.ShopApp.dto.request.review.ReviewUpdatedRequest;
import com.duytranth28_38.ShopApp.dto.response.PageResponse;
import com.duytranth28_38.ShopApp.dto.response.review.ReviewCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.review.ReviewProductResponse;
import com.duytranth28_38.ShopApp.dto.response.review.ReviewResponse;
import com.duytranth28_38.ShopApp.dto.response.review.ReviewUpdatedResponse;
import jakarta.validation.Valid;

import java.util.List;

public interface IReviewService {
    ReviewCreationResponse creatReview(@Valid ReviewCreationRequest request);

    ReviewResponse getReviewById(String id);

    List<ReviewResponse> getReviews();

    ReviewUpdatedResponse updateReview(String id,@Valid ReviewUpdatedRequest request);

    void deleteReviewById(String id);

    PageResponse<ReviewProductResponse> getReviewsProduct(Long id, int page, int size);
}
