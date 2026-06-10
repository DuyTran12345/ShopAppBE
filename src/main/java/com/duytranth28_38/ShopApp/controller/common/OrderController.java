package com.duytranth28_38.ShopApp.controller.common;

import com.duytranth28_38.ShopApp.dto.request.cart.CartCreationOrderRequest;
import com.duytranth28_38.ShopApp.dto.request.order.*;
import com.duytranth28_38.ShopApp.dto.response.ApiResponse;
import com.duytranth28_38.ShopApp.dto.response.PageResponse;
import com.duytranth28_38.ShopApp.dto.response.common.CountResponse;
import com.duytranth28_38.ShopApp.dto.response.order.*;
import com.duytranth28_38.ShopApp.service.interfaces.IOrderService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OrderController {

    IOrderService orderService;

    @PostMapping
    ApiResponse<OrderCreationResponse> createOrder(@RequestBody OrderCreationRequest request) {
        return ApiResponse.<OrderCreationResponse>builder()
                .data(orderService.createOrder(request))
                .build();
    }

    @GetMapping("/{id}")
    ApiResponse<OrderResponse> getOrderById(@PathVariable("id") Long id) {
        return ApiResponse.<OrderResponse>builder()
                .data(orderService.getOrderById(id))
                .build();
    }

    @GetMapping
    ApiResponse<List<OrderResponse>> getAllOrders() {
        return ApiResponse.<List<OrderResponse>>builder()
                .data(orderService.getAllOrders())
                .build();
    }

    @GetMapping("/all")
    ApiResponse<List<OrderResponse>> getOrdersByUser() {
        return ApiResponse.<List<OrderResponse>>builder()
                .data(orderService.getOrdersByUser())
                .build();
    }

    @GetMapping("/user/all")
    ApiResponse<PageResponse<OrderUserResponse>> getOrderUser(
            @RequestParam(value = "page", required = false, defaultValue = "1") int page,
            @RequestParam(value = "size", required = false, defaultValue = "5") int size,
            @RequestParam(value = "type", required = false, defaultValue = "") String type) {
        return ApiResponse.<PageResponse<OrderUserResponse>>builder()
                .data(orderService.getOrderUser(page, size, type))
                .build();
    }

    @PutMapping("/{id}")
    ApiResponse<OrderUpdatedResponse> updateOrder(@PathVariable("id") Long id,
                                                  @RequestBody OrderUpdatedRequest request) {
        return ApiResponse.<OrderUpdatedResponse>builder()
                .data(orderService.updateOrder(id,request))
                .build();
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteById(@PathVariable("id") Long id) {
        orderService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/base")
    ApiResponse<OrderCreationBaseResponse> creatOrderBase(@RequestBody OrderCreationBaseRequest request) {
        return ApiResponse.<OrderCreationBaseResponse>builder()
                .data(orderService.creatOrderBase(request))
                .build();
    }

    @PutMapping("/cancel/{id}")
    ResponseEntity<Void> cancelOrder(@PathVariable("id") Long id) {
        orderService.cancelOrder(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/apply-coupon/{id}")
    ApiResponse<OrderApplyCouponResponse> applyCouponToOrder(@PathVariable("id") Long id,
                                                             @RequestBody OrderApplyCouponRequest request) {
        return ApiResponse.<OrderApplyCouponResponse>builder()
                .data(orderService.applyCouponToOrder(id,request))
                .build();
    }

    @PostMapping("/cancel-apply-coupon/{id}")
    ApiResponse<OrderCancelApplyCouponResponse> cancelApplyCouponOrder(@PathVariable("id") Long id,
                                                                       @RequestBody OrderApplyCouponRequest request) {
        return ApiResponse.<OrderCancelApplyCouponResponse>builder()
                .data(orderService.cancelApplyCouponOrder(id, request))
                .build();
    }

    @PostMapping("/carts")
    ApiResponse<OrderCreationBaseResponse> createOrderBaseFromCarts(@RequestBody CartCreationOrderRequest request) {

        return ApiResponse.<OrderCreationBaseResponse>builder()
                .data(orderService.createOrderBaseFromCarts(request))
                .build();
    }

    @PutMapping("/confirm/{id}")
    ApiResponse<OrderConfirmResponse> confirmOrder(@PathVariable("id") Long id,
                                                   @RequestBody OrderConfirmRequest request) {

        return ApiResponse.<OrderConfirmResponse>builder()
                .data(orderService.confirmOrder(id,request))
                .build();
    }

    @PostMapping("/payment/{id}")
    ApiResponse<OrderCreationPaymentResponse> orderCreationPayment(@PathVariable("id") Long id) {

        return ApiResponse.<OrderCreationPaymentResponse>builder()
                .data(orderService.orderCreationPayment(id))
                .build();
    }

    @GetMapping("/user/all/count")
    ApiResponse<CountResponse> countOrdersUser(
            @RequestParam(value = "type", required = false, defaultValue = "") String type) {
        return ApiResponse.<CountResponse>builder()
                .data(orderService.countOrdersUser(type))
                .build();
    }
}
