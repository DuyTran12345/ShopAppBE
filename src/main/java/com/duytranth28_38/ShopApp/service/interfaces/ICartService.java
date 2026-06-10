package com.duytranth28_38.ShopApp.service.interfaces;

import com.duytranth28_38.ShopApp.dto.request.cart.CartApplyCouponRequest;
import com.duytranth28_38.ShopApp.dto.request.cart.CartCreationRequest;
import com.duytranth28_38.ShopApp.dto.request.cart.CartUpdatedRequest;
import com.duytranth28_38.ShopApp.dto.response.PageResponse;
import com.duytranth28_38.ShopApp.dto.response.cart.*;
import com.duytranth28_38.ShopApp.dto.response.common.CountResponse;

import java.util.List;

public interface ICartService {
    CartCreationResponse createCart(CartCreationRequest request);

    CartResponse getCartById(Long id);

    List<CartResponse> getAllCarts();

    CartUpdatedResponse updateCart(Long id, CartUpdatedRequest request);

    void deleteCartById(Long id);

    

    void deleteCartIdByUser(Long id);

    void deleteAllCartByUser();

    CountResponse countCart();

    PageResponse<CartResponse> getCartsByUser(int page, int size);

    void deleteProductsInCart(Long[] ids);

    CartCalculationResponse cartCalculation(Long[] ids);

    CartApplyCouponResponse cartApplyCouponResponse(CartApplyCouponRequest request);
}
