package com.duytranth28_38.ShopApp.mapper;

import com.duytranth28_38.ShopApp.dto.request.order.OrderCreationRequest;
import com.duytranth28_38.ShopApp.dto.request.order.OrderUpdatedRequest;
import com.duytranth28_38.ShopApp.dto.response.order.*;
import com.duytranth28_38.ShopApp.entity.OrderDetailsEntity;
import com.duytranth28_38.ShopApp.entity.OrderEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    OrderEntity toOrderEntityCreation(OrderCreationRequest request);

    @Mapping(source = "user.username", target = "username")
    @Mapping(source = "coupon.code", target = "couponCode")
    @Mapping(source = "paymentMethod.code", target = "paymentMethodCode")
    @Mapping(source = "orderDetails", target = "orderDetails")
    OrderCreationResponse toOrderCreationResponse(OrderEntity order);

    @Mapping(source = "product.id", target = "productId")
    @Mapping(source = "product.name", target = "productName")
    @Mapping(source = "product.images", target = "productImages", qualifiedByName = "firstImage")
    OrderDetailResponse toOrderDetailResponse(OrderDetailsEntity orderDetails);

    @Named("firstImage")
    default String mapFirstImage(String images) {
        if (images == null || images.isEmpty()) return null;
        return images.split("_")[0];
    }


    @Mapping(source = "user.username", target = "username")
    @Mapping(source = "coupon.code", target = "couponCode")
    @Mapping(source = "paymentMethod.code", target = "paymentMethodCode")
    @Mapping(source = "orderDetails", target = "orderDetails")
    OrderResponse toOrderResponse(OrderEntity order);

    OrderEntity toOrderEntityUpdated(OrderUpdatedRequest request);

    @Mapping(source = "user.username", target = "username")
    @Mapping(source = "coupon.code", target = "couponCode")
    @Mapping(source = "paymentMethod.code", target = "paymentMethodCode")
    @Mapping(source = "orderDetails", target = "orderDetails")
    OrderUpdatedResponse toOrderUpdatedResponse(OrderEntity order);

    @Mapping(source = "coupon.code", target = "code")
    OrderCreationBaseResponse toOrderCreationBaseResponse(OrderEntity order);

    OrderCancelApplyCouponResponse toOrderCancelApplyCouponResponse(OrderEntity order);

    @Mapping(source = "paymentMethod.name", target = "paymentMethodName")
    OrderConfirmResponse toOrderConfirmResponse(OrderEntity order);

    OrderUserResponse toOrderUserResponse(OrderEntity order);

    OrderCreationPaymentResponse toOrderCreationPaymentResponse(OrderEntity order);
}
