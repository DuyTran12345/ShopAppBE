package com.duytranth28_38.ShopApp.service.interfaces;

import com.duytranth28_38.ShopApp.dto.request.cart.CartCreationOrderRequest;
import com.duytranth28_38.ShopApp.dto.request.order.*;
import com.duytranth28_38.ShopApp.dto.response.PageResponse;
import com.duytranth28_38.ShopApp.dto.response.common.CountResponse;
import com.duytranth28_38.ShopApp.dto.response.order.*;

import java.util.List;

public interface IOrderService {
    OrderCreationResponse createOrder(OrderCreationRequest request);

    OrderResponse getOrderById(Long id);

    List<OrderResponse> getAllOrders();

    List<OrderResponse> getOrdersByUser();

    OrderUpdatedResponse updateOrder(Long id, OrderUpdatedRequest request);

    void deleteById(Long id);

    OrderCreationBaseResponse creatOrderBase(OrderCreationBaseRequest request);

    void cancelOrder(Long id);

    OrderApplyCouponResponse applyCouponToOrder(Long id, OrderApplyCouponRequest request);

    OrderCancelApplyCouponResponse cancelApplyCouponOrder(Long id, OrderApplyCouponRequest request);

    OrderCreationBaseResponse createOrderBaseFromCarts(CartCreationOrderRequest request);

    OrderConfirmResponse confirmOrder(Long id, OrderConfirmRequest request);

    OrderCreationPaymentResponse orderCreationPayment(Long id);

    PageResponse<OrderUserResponse> getOrderUser(int page, int size, String type);

    CountResponse countOrdersUser(String type);
}
