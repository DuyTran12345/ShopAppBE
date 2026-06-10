package com.duytranth28_38.ShopApp.mapper;

import com.duytranth28_38.ShopApp.dto.request.coupon.CouponCreationRequest;
import com.duytranth28_38.ShopApp.dto.request.coupon.CouponUpdatedRequest;
import com.duytranth28_38.ShopApp.dto.response.coupon.CouponCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.coupon.CouponResponse;
import com.duytranth28_38.ShopApp.dto.response.coupon.CouponUpdatedResponse;
import com.duytranth28_38.ShopApp.entity.CouponEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CouponMapper {

    CouponEntity toCouponCreation(CouponCreationRequest request);

    CouponCreationResponse toCouponCreationResponse(CouponEntity coupon);

    CouponResponse toCouponResponse(CouponEntity coupon);

    CouponEntity toCouponUpdated(CouponUpdatedRequest request);

    CouponUpdatedResponse toCouponUpdatedResponse(CouponEntity coupon);

    void updateCouponFromRequest(CouponUpdatedRequest request, @MappingTarget CouponEntity coupon);
}
