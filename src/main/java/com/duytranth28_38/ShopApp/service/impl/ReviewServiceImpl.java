package com.duytranth28_38.ShopApp.service.impl;

import com.duytranth28_38.ShopApp.dto.request.review.ReviewCreationRequest;
import com.duytranth28_38.ShopApp.dto.request.review.ReviewUpdatedRequest;
import com.duytranth28_38.ShopApp.dto.response.PageResponse;
import com.duytranth28_38.ShopApp.dto.response.review.ReviewCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.review.ReviewProductResponse;
import com.duytranth28_38.ShopApp.dto.response.review.ReviewResponse;
import com.duytranth28_38.ShopApp.dto.response.review.ReviewUpdatedResponse;
import com.duytranth28_38.ShopApp.entity.ReviewEntity;
import com.duytranth28_38.ShopApp.entity.UserEntity;
import com.duytranth28_38.ShopApp.enums.Status;
import com.duytranth28_38.ShopApp.exception.AppException;
import com.duytranth28_38.ShopApp.exception.ErrorCode;
import com.duytranth28_38.ShopApp.mapper.ReviewMapper;
import com.duytranth28_38.ShopApp.repository.ReviewRepository;
import com.duytranth28_38.ShopApp.repository.UserRepository;
import com.duytranth28_38.ShopApp.service.interfaces.IReviewService;
import com.duytranth28_38.ShopApp.utils.SecurityUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ReviewServiceImpl implements IReviewService {

    ReviewRepository reviewRepository;
    ReviewMapper reviewMapper;

    SecurityUtils securityUtils;
    UserRepository userRepository;

    @Override
    @Transactional
    public ReviewCreationResponse creatReview(ReviewCreationRequest request) {

        Long userId = Long.valueOf(securityUtils.getCurrentUserId());
        ReviewEntity review = reviewMapper.toReviewEntityCreation(request);
        review.setUserId(userId);
        review.setStatus(Status.ACTIVE.name());
        review.setCreatedTime(LocalDateTime.now());

        return reviewMapper.toReviewCreationResponse(reviewRepository.save(review));
    }

    @Override
    public ReviewResponse getReviewById(String id) {
        Long userId = Long.valueOf(securityUtils.getCurrentUserId());
        ReviewEntity review = getUser(userId)
                ? reviewRepository.findById(id)
                    .orElseThrow(() -> new AppException(ErrorCode.REVIEW_NOT_FOUND))
                : reviewRepository.findByIdAndUserId(id,userId)
                    .orElseThrow(() -> new AppException(ErrorCode.REVIEW_NOT_FOUND));
        return reviewMapper.toReviewResponse(review);
    }

    @Override
    public List<ReviewResponse> getReviews() {
        Long userId = Long.valueOf(securityUtils.getCurrentUserId());
        List<ReviewEntity> reviews = getUser(userId)
                ? reviewRepository.findAll()
                : reviewRepository.findAllByUserId(userId);
        if (reviews.isEmpty()) throw new AppException(ErrorCode.REVIEW_NOT_FOUND);

        return reviews.stream()
                .map(reviewMapper::toReviewResponse)
                .toList();
    }

    @Override
    @Transactional
    public ReviewUpdatedResponse updateReview(String id, ReviewUpdatedRequest request) {
        Long userId = Long.valueOf(securityUtils.getCurrentUserId());
        ReviewEntity review = getUser(userId)
                ? reviewRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.REVIEW_NOT_FOUND))
                : reviewRepository.findByIdAndUserId(id,userId)
                .orElseThrow(() -> new AppException(ErrorCode.REVIEW_NOT_FOUND));

        review.setRating(request.getRating());
        review.setTitle(request.getTitle());
        review.setContent(request.getContent());
        review.setUpdatedTime(LocalDateTime.now());
        return reviewMapper.toReviewUpdatedResponse(reviewRepository.save(review));
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteReviewById(String id) {
        var review = reviewRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.REVIEW_NOT_FOUND));
        reviewRepository.delete(review);
    }

    private boolean getUser(Long userId) {
        UserEntity user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        return user.getRoles()
                .stream()
                .anyMatch(role -> role.getName().equals("ADMIN"));
    }

    @Override
    public PageResponse<ReviewProductResponse> getReviewsProduct(Long id, int page, int size) {

        Sort sort = Sort.by("createdTime").descending();
        Pageable pageable = PageRequest.of(page - 1, size, sort);
        var pageData = reviewRepository.findAllByProductIdAndStatus(id,Status.ACTIVE.name(),pageable);
        pageData.stream()
                .findAny()
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_HAS_NO_REVIEW));

        return PageResponse.<ReviewProductResponse>builder()
                .currentPage(page)
                .pageSize(pageData.getSize())
                .totalPage(pageData.getTotalPages())
                .totalElement(pageData.getTotalElements())
                .data(pageData.stream()
                        .map(reviewMapper::toReviewProductResponse)
                        .toList())
                .build();
    }
}
