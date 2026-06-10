package com.duytranth28_38.ShopApp.service.impl;

import com.duytranth28_38.ShopApp.dto.request.cart.CartApplyCouponRequest;
import com.duytranth28_38.ShopApp.dto.request.cart.CartCreationRequest;
import com.duytranth28_38.ShopApp.dto.request.cart.CartUpdatedRequest;
import com.duytranth28_38.ShopApp.dto.response.PageResponse;
import com.duytranth28_38.ShopApp.dto.response.cart.*;
import com.duytranth28_38.ShopApp.dto.response.common.CountResponse;
import com.duytranth28_38.ShopApp.entity.CartEntity;
import com.duytranth28_38.ShopApp.entity.ProductEntity;
import com.duytranth28_38.ShopApp.entity.UserEntity;
import com.duytranth28_38.ShopApp.exception.AppException;
import com.duytranth28_38.ShopApp.exception.ErrorCode;
import com.duytranth28_38.ShopApp.mapper.CartMapper;
import com.duytranth28_38.ShopApp.repository.CartRepository;
import com.duytranth28_38.ShopApp.repository.CouponRepository;
import com.duytranth28_38.ShopApp.repository.ProductRepository;
import com.duytranth28_38.ShopApp.repository.UserRepository;
import com.duytranth28_38.ShopApp.service.interfaces.ICartService;
import com.duytranth28_38.ShopApp.utils.CouponUtil;
import com.duytranth28_38.ShopApp.utils.SecurityUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CartServiceImpl implements ICartService {

    CartRepository cartRepository;
    CartMapper cartMapper;

    UserRepository userRepository;
    ProductRepository productRepository;

    SecurityUtils securityUtils;

    CouponRepository couponRepository;
    CouponUtil couponUtil;

    @Override
    @Transactional
    public CartCreationResponse createCart(CartCreationRequest request) {

        var product = productToCart(request.getProductId());
        var user = getUser();

        int quantity = request.getQuantity();
        if (quantity <= 0) {
            throw new AppException(ErrorCode.CART_INVALID_QUANTITY);
        }

        CartEntity cart = cartRepository.findByProductAndUserAndDeletedAtIsNull(product, user);

        // Lấy đơn giá (ưu tiên giá sale)
        double unitPrice = product.getSalePrice() != null
                ? product.getSalePrice()
                : product.getPrice();

        if (cart != null) {
            int newQuantity = cart.getQuantity() + quantity;
            cart.setQuantity(newQuantity);

            cart.setPrice(unitPrice * newQuantity);

        } else {
            cart = CartEntity.builder()
                    .user(user)
                    .product(product)
                    .quantity(quantity)
                    .price(unitPrice * quantity)
                    .build();
        }

        return cartMapper.toCartCreationResponse(cartRepository.save(cart));
    }


    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public CartResponse getCartById(Long id) {
        var cart = cartRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new AppException(ErrorCode.CART_NOT_FOUND));
        return cartMapper.toCartResponse(cart);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public List<CartResponse> getAllCarts() {
        List<CartEntity> carts = cartRepository.findAllByDeletedAtIsNull();
        if (carts.isEmpty()) throw new AppException(ErrorCode.CART_NOT_FOUND);
        return carts.stream()
                .map(cartMapper::toCartResponse)
                .toList();
    }

    @Override
    @Transactional
    public CartUpdatedResponse updateCart(Long id, CartUpdatedRequest request) {

        var cart = cartRepository.findByIdAndUserAndDeletedAtIsNull(id,getUser())
                .orElseThrow(() -> new AppException(ErrorCode.CART_NOT_FOUND));

        int quantity = request.getQuantity();

        if (quantity <= 0) {
            throw new AppException(ErrorCode.CART_INVALID_QUANTITY);
        }
        cart.setQuantity(quantity);
        var product = cart.getProduct();
        cart.setPrice(product.getSalePrice() != null
                ? product.getSalePrice() * quantity
                : product.getPrice() * quantity);
        return cartMapper.toCartUpdatedResponse(cartRepository.save(cart));
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteCartById(Long id) {
        var cart = cartRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new AppException(ErrorCode.CART_NOT_FOUND));
        cart.setDeletedAt(LocalDateTime.now());
        cartRepository.save(cart);
    }

    @Override
    public PageResponse<CartResponse> getCartsByUser(int page, int size) {
        Sort sort = Sort.by("createdTime").descending();
        Pageable pageable = PageRequest.of(page - 1, size, sort);

        var pageData = cartRepository.findAllByUserAndDeletedAtIsNull(getUser(), pageable);
        return PageResponse.<CartResponse>builder()
                .currentPage(page)
                .pageSize(pageData.getSize())
                .totalPage(pageData.getTotalPages())
                .totalElement(pageData.getTotalElements())
                .data(pageData.getContent()
                        .stream()
                        .map(cartMapper::toCartResponse)
                        .toList())
                .build();
    }

    @Override
    @Transactional
    public void deleteCartIdByUser(Long id) {
        var cart = cartRepository.findByIdAndUserAndDeletedAtIsNull(id,getUser())
                .orElseThrow(() -> new AppException(ErrorCode.CART_NOT_FOUND));
        cart.setDeletedAt(LocalDateTime.now());
        cartRepository.save(cart);
    }

    @Override
    @Transactional
    public void deleteAllCartByUser() {
        List<CartEntity> userCarts = cartRepository.findAllByUserAndDeletedAtIsNull(getUser());
        if (userCarts.isEmpty()) throw new AppException(ErrorCode.CART_EMPTY);

        var now = LocalDateTime.now();
        userCarts.forEach(cart -> cart.setDeletedAt(now));
        cartRepository.saveAll(userCarts);
    }

    @Override
    public CountResponse countCart() {
        int quantity = cartRepository.countByUserAndDeletedAtIsNull(getUser());

        return CountResponse.builder()
                .quantity(quantity)
                .build();
    }

    @Override
    @Transactional
    public void deleteProductsInCart(Long[] ids) {
        var user = getUser();
        var now = LocalDateTime.now();

        List<CartEntity> carts = cartRepository.findAllByIdInAndUserAndDeletedAtIsNull(Arrays.asList(ids), user);

        if (carts.isEmpty()) {
            throw new AppException(ErrorCode.CART_NOT_FOUND);
        }
        carts.forEach(cart -> cart.setDeletedAt(now));
        cartRepository.saveAll(carts);
    }

    @Override
    public CartCalculationResponse cartCalculation(Long[] ids) {
        var user = getUser();

        List<CartEntity> carts = cartRepository
                .findAllByIdInAndUserAndDeletedAtIsNull(Arrays.asList(ids), user);

        if (carts.isEmpty()) throw new AppException(ErrorCode.CART_NOT_FOUND);

        double subtotal = 0;
        double discount = 0;
        for (CartEntity cart : carts) {
            double price = cart.getProduct().getPrice();
            Double salePrice = cart.getProduct().getSalePrice();

            subtotal += price * cart.getQuantity();
            if (salePrice != null && salePrice < price) {
                discount += (price - salePrice) * cart.getQuantity();
            }
        }
        double total = subtotal - discount;
        return CartCalculationResponse.builder()
                .subtotal(subtotal)
                .discount(discount)
                .totalAmount(total)
                .build();
    }

    @Override
    @Transactional
    public CartApplyCouponResponse cartApplyCouponResponse(CartApplyCouponRequest request) {

        var user = getUser();

        List<CartEntity> carts = cartRepository.findAllByIdInAndUserAndDeletedAtIsNull(
                request.getCartIds(), user
        );

        if (carts.isEmpty()) {
            throw new AppException(ErrorCode.CART_NOT_FOUND);
        }

        Double subtotal = carts.stream()
                .mapToDouble(c -> {
                    double price = c.getProduct().getSalePrice() != null ?
                            c.getProduct().getSalePrice() :
                            c.getProduct().getPrice();
                    return price * c.getQuantity();
                })
                .sum();

        var coupon = couponRepository.findByCodeAndDeletedAtIsNull(request.getCode())
                .orElseThrow(() -> new AppException(ErrorCode.COUPON_NOT_FOUND));

        // validate đúng subtotal thực
        couponUtil.validateCoupon(coupon, subtotal, user);

        // tính giảm giá thực
        Double discount = couponUtil.calculateDiscount(coupon, subtotal);

        return CartApplyCouponResponse.builder()
                .code(coupon.getCode())
                .discount(discount)
                .totalAmount(subtotal - discount)
                .build();
    }

    private ProductEntity productToCart(Long id) {
        var product = productRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
        return product;
    }
    private UserEntity getUser() {
        String userId = securityUtils.getCurrentUserId();
        var user = userRepository.findByIdAndDeletedAtIsNull(Long.valueOf(userId))
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        return user;
    }
}
