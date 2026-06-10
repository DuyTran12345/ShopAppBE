package com.duytranth28_38.ShopApp.service.impl;

import com.duytranth28_38.ShopApp.dto.request.coupon.CouponCreationRequest;
import com.duytranth28_38.ShopApp.dto.request.coupon.CouponUpdatedRequest;
import com.duytranth28_38.ShopApp.dto.response.coupon.CouponCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.coupon.CouponResponse;
import com.duytranth28_38.ShopApp.dto.response.coupon.CouponUpdatedResponse;
import com.duytranth28_38.ShopApp.entity.CouponEntity;
import com.duytranth28_38.ShopApp.exception.AppException;
import com.duytranth28_38.ShopApp.exception.ErrorCode;
import com.duytranth28_38.ShopApp.mapper.CouponMapper;
import com.duytranth28_38.ShopApp.repository.CouponRepository;
import com.duytranth28_38.ShopApp.service.interfaces.ICouponService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,  makeFinal = true)
public class CouponServiceImpl implements ICouponService {

    CouponRepository couponRepository;
    CouponMapper couponMapper;

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public CouponCreationResponse createCoupon(CouponCreationRequest request) {

        checkDateCoupon(request.getStartDate(), request.getEndDate());
        CouponEntity coupon = couponMapper.toCouponCreation(request);
        try {
            coupon.setRemainingCount(request.getTotalUsageLimit() - coupon.getUsedCount());
            couponRepository.save(coupon);
            return couponMapper.toCouponCreationResponse(coupon);
        } catch (DataIntegrityViolationException e) {
            throw new AppException(ErrorCode.COUPON_EXISTED);
        }

    }

    @Override
    public CouponResponse getCouponById(Long id) {
        var coupon = couponRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(()-> new AppException(ErrorCode.COUPON_NOT_FOUND));
        return couponMapper.toCouponResponse(coupon);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public List<CouponResponse> getAllCoupons() {
        var coupons = couponRepository.findAllByDeletedAtIsNull();
        if (coupons.isEmpty()) throw new AppException(ErrorCode.COUPON_NOT_FOUND);
        return coupons.stream()
                .map(couponMapper::toCouponResponse)
                .toList();
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public CouponUpdatedResponse updateCoupon(Long id, CouponUpdatedRequest request) {
        var coupon = couponRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new AppException(ErrorCode.COUPON_NOT_FOUND));
        checkDateCoupon(request.getStartDate(), request.getEndDate());
        couponMapper.updateCouponFromRequest(request,coupon);
        return couponMapper.toCouponUpdatedResponse(couponRepository.save(coupon));
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteCouponById(Long id) {
        var coupon = couponRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new AppException(ErrorCode.COUPON_NOT_FOUND));
        coupon.setDeletedAt(LocalDateTime.now());
        couponRepository.save(coupon);
    }

    private void checkDateCoupon(Date startDate, Date endDate) {
        if (startDate == null || endDate == null) {
            throw new AppException(ErrorCode.COUPON_DATE_INVALID);
        }

        if (startDate.after(endDate)) {
            throw new AppException(ErrorCode.COUPON_DATE_INVALID);
        }
    }
}
