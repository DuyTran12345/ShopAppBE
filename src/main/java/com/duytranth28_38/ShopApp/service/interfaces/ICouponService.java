package com.duytranth28_38.ShopApp.service.interfaces;

import com.duytranth28_38.ShopApp.dto.request.coupon.CouponCreationRequest;
import com.duytranth28_38.ShopApp.dto.request.coupon.CouponUpdatedRequest;
import com.duytranth28_38.ShopApp.dto.response.coupon.CouponCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.coupon.CouponResponse;
import com.duytranth28_38.ShopApp.dto.response.coupon.CouponUpdatedResponse;

import java.util.List;

public interface ICouponService {
    CouponCreationResponse createCoupon(CouponCreationRequest request);

    CouponResponse getCouponById(Long id);

    List<CouponResponse> getAllCoupons();

    CouponUpdatedResponse updateCoupon(Long id, CouponUpdatedRequest request);

    void deleteCouponById(Long id);
}
