package com.duytranth28_38.ShopApp.controller.common;

import com.duytranth28_38.ShopApp.dto.request.cart.CartApplyCouponRequest;
import com.duytranth28_38.ShopApp.dto.request.cart.CartCreationRequest;
import com.duytranth28_38.ShopApp.dto.request.cart.CartUpdatedRequest;
import com.duytranth28_38.ShopApp.dto.response.ApiResponse;
import com.duytranth28_38.ShopApp.dto.response.PageResponse;
import com.duytranth28_38.ShopApp.dto.response.cart.*;
import com.duytranth28_38.ShopApp.dto.response.common.CountResponse;
import com.duytranth28_38.ShopApp.service.interfaces.ICartService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CartController {

    ICartService cartService;

    @PostMapping
    ApiResponse<CartCreationResponse> creatCart(@RequestBody @Valid CartCreationRequest request) {
        return ApiResponse.<CartCreationResponse>builder()
                .data(cartService.createCart(request))
                .build();
    }

    @GetMapping("/{id}")
    ApiResponse<CartResponse> getCartById(@PathVariable("id") Long id) {
        return ApiResponse.<CartResponse>builder()
                .data(cartService.getCartById(id))
                .build();
    }

    @GetMapping
    ApiResponse<List<CartResponse>> getAllCarts() {
        return ApiResponse.<List<CartResponse>>builder()
                .data(cartService.getAllCarts())
                .build();
    }

    @PutMapping("/{id}")
    ApiResponse<CartUpdatedResponse> updateCart(@PathVariable("id") Long id,
                                                @RequestBody @Valid CartUpdatedRequest request) {
        return ApiResponse.<CartUpdatedResponse>builder()
                .data(cartService.updateCart(id,request))
                .build();
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteCartById(@PathVariable("id") Long id) {
        cartService.deleteCartById(id);
        return ResponseEntity.noContent().build();
    }
    @DeleteMapping("/user/{id}")
    ResponseEntity<Void> deleteCartIdByUser(@PathVariable("id") Long id) {
        cartService.deleteCartIdByUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user")
    ApiResponse<PageResponse<CartResponse>> getCartsByUser(
            @RequestParam(value = "page",required = false, defaultValue = "1") int page,
            @RequestParam(value = "size", required = false, defaultValue = "3") int size) {
        return ApiResponse.<PageResponse<CartResponse>>builder()
                .data(cartService.getCartsByUser(page,size))
                .build();
    }

    @DeleteMapping("/user")
    ResponseEntity<Void> deleteAllCartByUser() {
        cartService.deleteAllCartByUser();
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    ApiResponse<CountResponse> countCart() {
        return ApiResponse.<CountResponse>builder()
                .data(cartService.countCart())
                .build();
    }

    @DeleteMapping("/user/multiple")
    ResponseEntity<Void> deleteProductsInCart(@RequestBody Long []ids)  {
        cartService.deleteProductsInCart(ids);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user/calculation/{ids}")
    ApiResponse<CartCalculationResponse> cartCalculation(@PathVariable("ids") Long []ids) {

        return ApiResponse.<CartCalculationResponse>builder()
                .data(cartService.cartCalculation(ids))
                .build();
    }

    @PostMapping("/user/apply-coupon")
    ApiResponse<CartApplyCouponResponse> cartApplyCouponResponse(@RequestBody CartApplyCouponRequest request) {
        return ApiResponse.<CartApplyCouponResponse>builder()
                .data(cartService.cartApplyCouponResponse(request))
                .build();
    }
}
