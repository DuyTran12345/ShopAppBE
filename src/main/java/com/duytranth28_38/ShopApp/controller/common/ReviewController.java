package com.duytranth28_38.ShopApp.controller.common;

import com.duytranth28_38.ShopApp.dto.request.review.ReviewCreationRequest;
import com.duytranth28_38.ShopApp.dto.request.review.ReviewUpdatedRequest;
import com.duytranth28_38.ShopApp.dto.response.ApiResponse;
import com.duytranth28_38.ShopApp.dto.response.PageResponse;
import com.duytranth28_38.ShopApp.dto.response.review.ReviewCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.review.ReviewProductResponse;
import com.duytranth28_38.ShopApp.dto.response.review.ReviewResponse;
import com.duytranth28_38.ShopApp.dto.response.review.ReviewUpdatedResponse;
import com.duytranth28_38.ShopApp.service.interfaces.IReviewService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/review")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ReviewController {

    IReviewService reviewService;

    @PostMapping()
    ApiResponse<ReviewCreationResponse> creatReview(@RequestBody @Valid ReviewCreationRequest request) {
        return ApiResponse.<ReviewCreationResponse>builder()
                .data(reviewService.creatReview(request))
                .build();
    }

    @GetMapping("/{id}")
    ApiResponse<ReviewResponse> getReviewById(@PathVariable("id") String id) {
        return ApiResponse.<ReviewResponse>builder()
                .data(reviewService.getReviewById(id))
                .build();
    }

    @GetMapping
    ApiResponse<List<ReviewResponse>> getReviews() {
        return ApiResponse.<List<ReviewResponse>>builder()
                .data(reviewService.getReviews())
                .build();
    }

    @PutMapping("/{id}")
    ApiResponse<ReviewUpdatedResponse> updateReview(@PathVariable("id") String id,
                                                    @RequestBody @Valid ReviewUpdatedRequest request) {
        return ApiResponse.<ReviewUpdatedResponse>builder()
                .data(reviewService.updateReview(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteReviewById(@PathVariable("id") String id) {
        reviewService.deleteReviewById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/product/{id}")
    ApiResponse<PageResponse<ReviewProductResponse>> getReviewsProduct(
            @PathVariable("id") Long id,
            @RequestParam(value = "page",required = false, defaultValue = "1") int page,
            @RequestParam(value = "size",required = false, defaultValue = "3") int size) {

        return ApiResponse.<PageResponse<ReviewProductResponse>>builder()
                .data(reviewService.getReviewsProduct(id,page,size))
                .build();
    }
}
