package com.duytranth28_38.ShopApp.controller.admin;

import com.duytranth28_38.ShopApp.dto.request.coupon.CouponCreationRequest;
import com.duytranth28_38.ShopApp.dto.request.coupon.CouponUpdatedRequest;
import com.duytranth28_38.ShopApp.dto.response.ApiResponse;
import com.duytranth28_38.ShopApp.dto.response.coupon.CouponCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.coupon.CouponResponse;
import com.duytranth28_38.ShopApp.dto.response.coupon.CouponUpdatedResponse;
import com.duytranth28_38.ShopApp.service.interfaces.ICouponService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/coupon")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CouponController {

    ICouponService couponService;

    @PostMapping
    ApiResponse<CouponCreationResponse> createCoupon(@RequestBody @Valid CouponCreationRequest request) {
        return ApiResponse.<CouponCreationResponse>builder()
                .data(couponService.createCoupon(request))
                .build();
    }

    @GetMapping("/{id}")
    ApiResponse<CouponResponse> getCouponById(@PathVariable("id") Long id) {
        return ApiResponse.<CouponResponse>builder()
                .data(couponService.getCouponById(id))
                .build();
    }

    @GetMapping()
    ApiResponse<List<CouponResponse>> getAllCoupons() {
        return ApiResponse.<List<CouponResponse>>builder()
                .data(couponService.getAllCoupons())
                .build();
    }

    @PutMapping("/{id}")
    ApiResponse<CouponUpdatedResponse> updateCoupon(@PathVariable("id") Long id,
                                                    @RequestBody @Valid CouponUpdatedRequest request) {
        return ApiResponse.<CouponUpdatedResponse>builder()
                .data(couponService.updateCoupon(id,request))
                .build();
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteCouponById(@PathVariable("id") Long id) {
        couponService.deleteCouponById(id);
        return ResponseEntity.noContent().build();
    }
}
