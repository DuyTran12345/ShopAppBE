package com.duytranth28_38.ShopApp.utils;

import com.duytranth28_38.ShopApp.entity.CouponEntity;
import com.duytranth28_38.ShopApp.entity.UserEntity;
import com.duytranth28_38.ShopApp.enums.DiscountType;
import com.duytranth28_38.ShopApp.exception.AppException;
import com.duytranth28_38.ShopApp.exception.ErrorCode;
import com.duytranth28_38.ShopApp.repository.OrderRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CouponUtil {

    OrderRepository orderRepository;

    //    public void validateCoupon(CouponEntity coupon, Double subtotal, UserEntity user) {
//        assertThat(!coupon.getEndDate().before(new Date()),ErrorCode.COUPON_EXPIRED);
//        assertThat(!coupon.getStartDate().after(new Date()),ErrorCode.COUPON_INVALID);
//        assertThat(!(coupon.getRemainingCount() < 0 && coupon.getUsedCount() > coupon.getTotalUsageLimit())
//                ,ErrorCode.COUPON_LIMIT_REACHED);
//        assertThat(!(subtotal < coupon.getMinOrderAmount()),ErrorCode.COUPON_MIN_ORDER_NOT_REACHED);
//        //check user đã dùng mã này chưa ??
//        assertThat(!(checkUseCoupon(coupon,user)),ErrorCode.COUPON_USED);
//    }
    public void validateCoupon(CouponEntity coupon, Double subtotal, UserEntity user) {

        Date now = new Date();
        assertThat(!coupon.getEndDate().before(now), ErrorCode.COUPON_EXPIRED);
        assertThat(!(coupon.getRemainingCount() <= 0
                        || coupon.getUsedCount() >= coupon.getTotalUsageLimit()),
                ErrorCode.COUPON_LIMIT_REACHED);
        assertThat(!(subtotal < coupon.getMinOrderAmount()),
                ErrorCode.COUPON_MIN_ORDER_NOT_REACHED);
        assertThat(!(checkUseCoupon(coupon, user)),
                ErrorCode.COUPON_USED);
    }


    public double calculateDiscount(CouponEntity coupon, Double subtotal) {
        double discount = 0;
        if (coupon.getDiscountType().equals(DiscountType.PERCENTAGE.name())) {
            discount = subtotal * coupon.getDiscountValue() / 100;
            if (coupon.getMaxDiscountAmount() != null && discount > coupon.getMaxDiscountAmount()) {
                discount = coupon.getMaxDiscountAmount();
            }
        } else if (coupon.getDiscountType().equals(DiscountType.FIXED.name())) {
            discount = coupon.getDiscountValue();
        }
        return discount;
    }

    private boolean checkUseCoupon(CouponEntity coupon, UserEntity user) {
        var order = orderRepository.findByCouponAndUserAndDeletedAtIsNull(coupon, user);
        return order != null;
    }

    private void assertThat(boolean condition, ErrorCode errorCode) {
        if (!condition) {
            throw new AppException(errorCode);
        }
    }
}
