package com.duytranth28_38.ShopApp.service.impl;

import com.duytranth28_38.ShopApp.dto.request.cart.CartCreationOrderRequest;
import com.duytranth28_38.ShopApp.dto.request.order.*;
import com.duytranth28_38.ShopApp.dto.response.PageResponse;
import com.duytranth28_38.ShopApp.dto.response.common.CountResponse;
import com.duytranth28_38.ShopApp.dto.response.order.*;
import com.duytranth28_38.ShopApp.entity.*;
import com.duytranth28_38.ShopApp.enums.Status;
import com.duytranth28_38.ShopApp.exception.AppException;
import com.duytranth28_38.ShopApp.exception.ErrorCode;
import com.duytranth28_38.ShopApp.mapper.OrderMapper;
import com.duytranth28_38.ShopApp.repository.*;
import com.duytranth28_38.ShopApp.service.interfaces.IOrderService;
import com.duytranth28_38.ShopApp.utils.CouponUtil;
import com.duytranth28_38.ShopApp.utils.SecurityUtils;
import com.duytranth28_38.ShopApp.utils.email.order.EmailOrderConfirmationUtil;
import com.duytranth28_38.ShopApp.utils.email.order.EmailOrderCreationBase;
import com.duytranth28_38.ShopApp.utils.email.order.EmailOrderUtil;
import com.duytranth28_38.ShopApp.utils.email.SendEmailUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OrderServiceImpl implements IOrderService {

    OrderRepository orderRepository;
    SecurityUtils securityUtils;
    OrderMapper orderMapper;

    UserRepository userRepository;
    PaymentMethodRepository paymentMethodRepository;
    ProductRepository productRepository;
    SendEmailUtil sendEmailUtil;
    CouponRepository couponRepository;

    OrderDetailsRepository orderDetailsRepository;

    CouponUtil couponUtil;

    CartRepository cartRepository;

    @Override
    @Transactional
    public OrderCreationResponse createOrder(OrderCreationRequest request) {

        UserEntity user = getUser(securityUtils.getCurrentUserId());
        //order base
        OrderEntity order = orderRepository.save(createOrderBase(request,user));
        double subtotal = 0.0;

        //creation order detail
        List<OrderDetailsEntity> details = new ArrayList<>();
        for (OrderItemRequest item : request.getItem()) {
            ProductEntity product = getProduct(item.getId());
            double lineTotal = product.getPrice() * item.getQuantity();

            OrderDetailsEntity orderDetails = OrderDetailsEntity.builder()
                    .order(order)
                    .product(product)
                    .quantity(item.getQuantity())
                    .subtotal(lineTotal)
                    .build();
            details.add(orderDetails);
            subtotal += lineTotal;
        }
        order.setOrderDetails(details);
        order.setSubtotal(subtotal);

        //coupon
        if (request.getCouponCode() != null && !request.getCouponCode().isEmpty()) {
            CouponEntity coupon = couponRepository.findByCodeAndDeletedAtIsNull(request.getCouponCode())
                    .orElseThrow(() -> new AppException(ErrorCode.COUPON_NOT_FOUND));

            couponUtil.validateCoupon(coupon,subtotal,user);
            double discount = couponUtil.calculateDiscount(coupon, subtotal);
            order.setDiscountAmount(order.getDiscountAmount() + discount);
            order.setTotalAmount(subtotal - order.getDiscountAmount() + order.getShippingFee());
            order.setCoupon(coupon);

            //update use coupon
            coupon.setUsedCount(coupon.getUsedCount() + 1);
            coupon.setRemainingCount(coupon.getRemainingCount() - 1);
            couponRepository.save(coupon);
        } else  {
//            order.setDiscountAmount(0.0);
            order.setTotalAmount(subtotal + order.getShippingFee());
        }
        //gửi mail cho user
        sendEmailUtil.send(user.getEmail(), EmailOrderUtil.getInstance().SUBJECT
                ,EmailOrderUtil.getInstance().body(user,order));

        return orderMapper.toOrderCreationResponse(orderRepository.save(order));
    }

    @Override
    public OrderResponse getOrderById(Long id) {
        OrderEntity order = new OrderEntity();
        if (securityUtils.hasRole("ADMIN")) {
            order = orderRepository.findById(id)
                    .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));
        } else {
            UserEntity user = getUser(securityUtils.getCurrentUserId());
            order = orderRepository.findByIdAndUserAndDeletedAtIsNull(id,user)
                    .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));
        }
        return orderMapper.toOrderResponse(order);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public List<OrderResponse> getAllOrders() {
        List<OrderEntity> orders = orderRepository.findAll();
        if (orders.isEmpty()) throw new AppException(ErrorCode.ORDER_NOT_FOUND);
        return orders.stream()
                .map(orderMapper::toOrderResponse)
                .toList();
    }

    @Override
    public List<OrderResponse> getOrdersByUser() {
        UserEntity user = getUser(securityUtils.getCurrentUserId());
        boolean isAdmin = user.getRoles()
                .stream()
                .anyMatch(role -> role.getName().equals("ADMIN"));
        List<OrderEntity> orders = isAdmin
                ? orderRepository.findAll()
                : orderRepository.findAllByUserAndDeletedAtIsNull(user);
        if (orders.isEmpty()) {
            throw new AppException(ErrorCode.ORDER_NOT_FOUND);
        }
        return orders.stream()
                .map(orderMapper::toOrderResponse)
                .toList();
    }

    @Override
    @Transactional
    public OrderUpdatedResponse updateOrder(Long id, OrderUpdatedRequest request) {
        UserEntity user = getUser(securityUtils.getCurrentUserId());
        boolean isAdmin = user.getRoles().stream().anyMatch(role -> role.getName().equals("ADMIN"));

        OrderEntity order = isAdmin
                ? orderRepository.findByIdAndDeletedAtIsNull(id)
                    .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND))
                : orderRepository.findByIdAndUserAndDeletedAtIsNull(id,user)
                    .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        if (order.isPaymentStatus() && !order.getStatus().equals(Status.PENDING.name())) { // chưa thanh toán
            throw new AppException(ErrorCode.ORDER_PAID);
        }
        // coupon cũ
        CouponEntity oldCoupon = order.getCoupon();
        double oldDiscountAmount = order.getDiscountAmount();

        //xoa orderdetails cu
        if (order.getOrderDetails() != null && !order.getOrderDetails().isEmpty()) {
            LocalDateTime now = LocalDateTime.now();
            for (OrderDetailsEntity detail : order.getOrderDetails()) {
                if (detail.getDeletedAt() == null) {
                    detail.setDeletedAt(now);
                    detail.setDeleteReason("UPDATE_ORDER");
                    orderDetailsRepository.save(detail);
                }
            }
            order.getOrderDetails().clear();
        }
        //rollback coupon
        if (oldCoupon != null) {
            oldCoupon.setUsedCount(oldCoupon.getUsedCount() - 1);
            oldCoupon.setRemainingCount(oldCoupon.getRemainingCount() + 1);
            couponRepository.save(oldCoupon);
            order.setCoupon(null);
            order.setDiscountAmount(0.0);
        }
        updateOrderBase(order,request);
        double subtotal = 0.0;
        List<OrderDetailsEntity> newDetails = new ArrayList<>();

        for (OrderItemRequest item : request.getItem()) {
            ProductEntity product = getProduct(item.getId());
            double lineTotal = product.getPrice() * item.getQuantity();

            OrderDetailsEntity orderDetails = OrderDetailsEntity.builder()
                    .order(order)
                    .product(product)
                    .quantity(item.getQuantity())
                    .subtotal(lineTotal)
                    .build();
            orderDetails = orderDetailsRepository.save(orderDetails);
            newDetails.add(orderDetails);
            subtotal += lineTotal;
        }
        order.setOrderDetails(newDetails);
        order.setSubtotal(subtotal);

        // 5. XỬ LÝ COUPON MỚI
        if (request.getCouponCode() != null && !request.getCouponCode().isEmpty()) {
            CouponEntity newCoupon = couponRepository.findByCodeAndDeletedAtIsNull(request.getCouponCode())
                    .orElseThrow(() -> new AppException(ErrorCode.COUPON_NOT_FOUND));

            couponUtil.validateCoupon(newCoupon, subtotal, user);
            double discount = couponUtil.calculateDiscount(newCoupon, subtotal);

            order.setDiscountAmount(order.getDiscountAmount() + discount);
            order.setTotalAmount(subtotal - order.getDiscountAmount() + order.getShippingFee());
            order.setCoupon(newCoupon);

            // Cập nhật số lượt sử dụng coupon mới
            newCoupon.setUsedCount(newCoupon.getUsedCount() + 1);
            newCoupon.setRemainingCount(newCoupon.getRemainingCount() - 1);
            couponRepository.save(newCoupon);
        } else {
//            order.setDiscountAmount(0.0);
            order.setTotalAmount(subtotal + order.getShippingFee());
        }
        OrderEntity savedOrder = orderRepository.save(order);
        try {
            sendEmailUtil.send(user.getEmail(),
                    "Thông báo cập nhật đơn hàng #" + savedOrder.getId(),
                    EmailOrderUtil.getInstance().body(user, savedOrder));
        } catch (Exception e) {
            // Log error nhưng không throw exception
            log.error("Failed to send order update email", e);
        }

        return orderMapper.toOrderUpdatedResponse(savedOrder);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteById(Long id) {
        OrderEntity order = orderRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));
        LocalDateTime now = LocalDateTime.now();
        if (order.getOrderDetails() != null && !order.getOrderDetails().isEmpty()) {
            for (OrderDetailsEntity detail : order.getOrderDetails()) {
                if (detail.getDeletedAt() == null) {
                    detail.setDeletedAt(now);
                    detail.setDeleteReason("DELETE_ORDER");
                    orderDetailsRepository.save(detail);
                }
            }
            order.getOrderDetails().clear();
        }
        order.setDeletedAt(now);
        orderRepository.save(order);
    }

    @Override
    @Transactional
    public OrderCreationBaseResponse creatOrderBase(OrderCreationBaseRequest request) {
        UserEntity user = getUser(securityUtils.getCurrentUserId());
        var order = orderRepository.save(OrderEntity.builder()
                .user(user)
                .build());

        double subtotal = 0.0;
        double discountAmount = 0.0;

        List<OrderDetailsEntity> details = new ArrayList<>();

        for (OrderItemRequest item : request.getItem()) {
            ProductEntity product = getProduct(item.getId());

            int quantity = item.getQuantity();
            double price = product.getPrice();
            Double salePrice = product.getSalePrice();

            // Giá thực tế
//            double finalPrice = (salePrice != null) ? salePrice : price;

            // Thành tiền
            double lineTotal = price * quantity;

            // Tiền giảm
            double discount = (salePrice != null)
                    ? (price - salePrice) * quantity
                    : 0.0;

            OrderDetailsEntity orderDetails = OrderDetailsEntity.builder()
                    .order(order)
                    .product(product)
                    .quantity(quantity)
                    .subtotal(lineTotal)
                    .build();

            details.add(orderDetails);

            subtotal += lineTotal;
            discountAmount += discount;
        }
        order.setStatus(Status.AWAITING_PAYMENT.name());
        order.setOrderDetails(details);
        order.setSubtotal(subtotal);
        order.setShippingFee(order.getSubtotal() >= 500000 ? 0
                : 20000.0);
        order.setDiscountAmount(discountAmount);
        order.setTotalAmount(subtotal - discountAmount + order.getShippingFee());
        order.setPaymentDeadline(LocalDateTime.now().plusDays(1));


        sendEmailUtil.send(user.getEmail(), EmailOrderCreationBase.getInstance().SUBJECT,
                EmailOrderCreationBase.getInstance().body(user,order));

        return orderMapper.toOrderCreationBaseResponse(orderRepository.save(order));
    }

    @Override
    public void cancelOrder(Long id) {
        var user = userRepository.findByIdAndDeletedAtIsNull(
                Long.valueOf(securityUtils.getCurrentUserId())
        ).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        var order = orderRepository.findByIdAndUserAndDeletedAtIsNull(id, user)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));
        LocalDateTime now = LocalDateTime.now();
        if (order.getOrderDetails() != null && !order.getOrderDetails().isEmpty()) {
            for (OrderDetailsEntity detail : order.getOrderDetails()) {
                if (detail.getDeletedAt() == null) {
                    detail.setDeletedAt(now);
                    detail.setDeleteReason("CANCEL_ORDER");
                    orderDetailsRepository.save(detail);
                }
            }
            order.getOrderDetails().clear();
        }
        order.setStatus(Status.CANCELLED.name());
        orderRepository.save(order);
    }



    @Override
    public OrderApplyCouponResponse applyCouponToOrder(Long id, OrderApplyCouponRequest request) {

        var coupon = couponRepository.findByCodeAndDeletedAtIsNull(request.getCode())
                .orElseThrow(() -> new AppException(ErrorCode.COUPON_NOT_FOUND));

        var user = getUser(securityUtils.getCurrentUserId());

        var order = orderRepository.findByIdAndUserAndDeletedAtIsNull(id,user)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        if (order.isPaymentStatus() || !order.getStatus().equals(Status.PENDING.name())) {
            throw new AppException(ErrorCode.ORDER_INVALID);
        }
        couponUtil.validateCoupon(coupon,order.getSubtotal(),user);
        Double discount = couponUtil.calculateDiscount(coupon,order.getSubtotal());

        return OrderApplyCouponResponse.builder()
                .code(request.getCode())
                .discountAmount(discount)
                .totalAmount(order.getTotalAmount() - discount)
                .build();
    }

    @Override
    public OrderCancelApplyCouponResponse cancelApplyCouponOrder(Long id, OrderApplyCouponRequest request) {

        var coupon = couponRepository.findByCodeAndDeletedAtIsNull(request.getCode())
                .orElseThrow(() -> new AppException(ErrorCode.COUPON_NOT_FOUND));

        var user = getUser(securityUtils.getCurrentUserId());

        var order = orderRepository.findByIdAndUserAndDeletedAtIsNull(id,user)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        if (order.isPaymentStatus() || !order.getStatus().equals(Status.PENDING.name())) {
            throw new AppException(ErrorCode.ORDER_INVALID);
        }

        return OrderCancelApplyCouponResponse.builder()
                .discountAmount(order.getDiscountAmount())
                .totalAmount(order.getTotalAmount())
                .build();
    }

    @Override
    @Transactional
    public OrderCreationBaseResponse createOrderBaseFromCarts(CartCreationOrderRequest request) {

        var user = getUser(securityUtils.getCurrentUserId());
        CouponEntity coupon = null;

        //check cart
        List<CartEntity> carts = cartRepository.findAllByIdInAndUserAndDeletedAtIsNull(request.getCartId(),user);
        carts.stream()
                .findAny()
                .orElseThrow(() -> new AppException(ErrorCode.CART_NOT_FOUND));
        if (StringUtils.hasText(request.getCode())) { //nếu có mã
            coupon = couponRepository.findByCodeAndDeletedAtIsNull(request.getCode())
                    .orElseThrow(() -> new AppException(ErrorCode.COUPON_NOT_FOUND));
        }

        //create order base
        var order = orderRepository.save(
                OrderEntity.builder()
                        .user(user)
                        .status(Status.AWAITING_PAYMENT.name())
                        .build()
        );
        double subtotal = 0.0;
        double discountAmount = 0.0;

        List<OrderDetailsEntity> details = new ArrayList<>();
        for (CartEntity cart : carts) {
            ProductEntity product = getProduct(cart.getProduct().getId());
            int quantity = cart.getQuantity();
            Double price = product.getPrice();
            Double salePrice = product.getSalePrice();

            double lineTotal = price * quantity;

            // Tiền giảm
            double discount = (salePrice != null)
                    ? (price - salePrice) * quantity
                    : 0.0;
            //chi tiet hoa don
            OrderDetailsEntity orderDetails = OrderDetailsEntity.builder()
                    .product(product)
                    .quantity(quantity)
                    .subtotal(lineTotal)
                    .order(order)
                    .build();

            details.add(orderDetails);

            subtotal += lineTotal;
            discountAmount += discount;
            // soft delete cart
            cart.setDeletedAt(LocalDateTime.now());
            cart.setDeleteReason("CREAT_ORDER");
            cartRepository.save(cart);
        }

        order.setCartId(String.valueOf(request.getCartId()));
        order.setOrderDetails(details);
        order.setSubtotal(subtotal);
        order.setShippingFee(order.getSubtotal() >= 500000 ? 0
                : 20000.0);
        order.setDiscountAmount(discountAmount);
        order.setTotalAmount(subtotal - discountAmount + order.getShippingFee());
        order.setPaymentDeadline(LocalDateTime.now().plusDays(1));


        sendEmailUtil.send(user.getEmail(), EmailOrderCreationBase.getInstance().SUBJECT,
                EmailOrderCreationBase.getInstance().body(user,order));

        orderRepository.save(order);
        OrderCreationBaseResponse ocbr = orderMapper.toOrderCreationBaseResponse(order);
        ocbr.setCode(coupon != null ? coupon.getCode() : "");

        return ocbr;
    }

    @Override
    @Transactional
    public OrderConfirmResponse confirmOrder(Long id, OrderConfirmRequest request) {

        var user = getUser(securityUtils.getCurrentUserId());
        var order = orderRepository.findByIdAndUserAndStatusAndDeletedAtIsNull(id, user, Status.AWAITING_PAYMENT.name())
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));
        var payment = getPaymentMethod(request.getPaymentMethodCode());

        //coupon
        if (request.getCouponCode() != null && !request.getCouponCode().isEmpty()) {
            CouponEntity coupon = couponRepository.findByCodeAndDeletedAtIsNull(request.getCouponCode())
                    .orElseThrow(() -> new AppException(ErrorCode.COUPON_NOT_FOUND));

            couponUtil.validateCoupon(coupon,order.getSubtotal(),user);
            double discount = couponUtil.calculateDiscount(coupon, order.getSubtotal());
            order.setDiscountAmount(order.getDiscountAmount() + discount);
            order.setTotalAmount(order.getSubtotal() - order.getDiscountAmount() + order.getShippingFee());
            order.setCoupon(coupon);

            //update use coupon
            coupon.setUsedCount(coupon.getUsedCount() + 1);
            coupon.setRemainingCount(coupon.getRemainingCount() - 1);
            couponRepository.save(coupon);
        } else  {
//            order.setDiscountAmount(0.0);
            order.setTotalAmount(order.getSubtotal() + order.getShippingFee());
        }
        order.setFullName(request.getFullName());
        order.setPhone(request.getPhone());
        order.setEmail(request.getEmail());
        order.setNote(request.getNote());
        order.setShippingAddress(request.getShippingAddress());
        order.setPaymentMethod(payment);
        order.setStatus(payment.getCode().equals("COD") ? Status.PENDING.name() : Status.AWAITING_PAYMENT.name());

        var odcf = orderMapper.toOrderConfirmResponse(order);

        //send email
        sendEmailUtil.send(order.getEmail(), EmailOrderConfirmationUtil.getInstance().SUBJECT,
                EmailOrderConfirmationUtil.getInstance().body(user,odcf));

        return odcf;
    }

    @Override
    @Transactional
    public OrderCreationPaymentResponse orderCreationPayment(Long id) {
        var user = getUser(securityUtils.getCurrentUserId());
        var paymentMethod = getPaymentMethod("QR_SCAN");

        var order = orderRepository.findByIdAndUserAndPaymentMethod(id,user,paymentMethod)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));
        return orderMapper.toOrderCreationPaymentResponse(order);
    }

    @Override
    public PageResponse<OrderUserResponse> getOrderUser(int page, int size, String type) {
        var user = getUser(securityUtils.getCurrentUserId());

        Sort sort = Sort.by("createdTime").descending();
        Pageable pageable = PageRequest.of(page - 1, size, sort);
        Page<OrderEntity> pageData = type.isEmpty()
                ? orderRepository.findByUserAndDeletedAtIsNull(user, pageable)
                : orderRepository.findByUserAndStatusAndDeletedAtIsNull(user, type, pageable);


        return PageResponse.<OrderUserResponse>builder()
                .currentPage(page)
                .pageSize(pageData.getSize())
                .totalPage(pageData.getTotalPages())
                .totalElement(pageData.getTotalElements())
                .data(pageData.getContent().stream()
                        .map(orderMapper::toOrderUserResponse)
                        .toList())
                .build();
    }

    @Override
    public CountResponse countOrdersUser(String type) {
        var user = getUser(securityUtils.getCurrentUserId());
        int quantity = type.isEmpty()
                ? orderRepository.countByUserAndDeletedAtIsNull(user)
                : orderRepository.countByUserAndStatusAndDeletedAtIsNull(user, type);

        return CountResponse.builder()
                .quantity(quantity)
                .build();
    }

    private OrderEntity createOrderBase(OrderCreationRequest request, UserEntity user) {
        OrderEntity order = OrderEntity.builder()
                .user(user)
                .paymentMethod(getPaymentMethod(request.getPaymentMethodCode()))
                .paymentStatus(false)
                .paymentDeadline(LocalDateTime.now().plusDays(1))
                .shippingMethod(request.getShippingMethod())
                .shippingAddress(request.getShippingAddress())
                .shippingFee(request.getShippingFee())
                .status(request.getStatus())
                .note(request.getNote())
                .subtotal(0.0)
                .totalAmount(0.0)
                .build();
        return order;
    }

    private void updateOrderBase(OrderEntity existingOrder, OrderUpdatedRequest request) {
        // Cập nhật TẤT CẢ các field từ request (không null check để cho phép clear data)
        existingOrder.setShippingAddress(request.getShippingAddress());
        existingOrder.setShippingMethod(request.getShippingMethod());
        existingOrder.setShippingFee(request.getShippingFee() != null ? request.getShippingFee() : 0.0);
        existingOrder.setStatus(request.getStatus() != null ? request.getStatus() : Status.PENDING.name());
        existingOrder.setNote(request.getNote()); // Cho phép null để xóa note

        // Cập nhật payment method - KHÔNG null check để force update
        existingOrder.setPaymentMethod(getPaymentMethod(request.getPaymentMethodCode()));

        // Reset payment info vì order đã thay đổi
        existingOrder.setPaymentStatus(false);
        existingOrder.setPaymentDeadline(LocalDateTime.now().plusDays(1));

        // Reset financial info (sẽ được tính lại sau)
        existingOrder.setSubtotal(0.0);
        existingOrder.setTotalAmount(0.0);
        existingOrder.setDiscountAmount(0.0); // Reset discount cũ

        // Cập nhật timestamp
        existingOrder.setUpdatedTime(LocalDateTime.now());
    }

//    private void validateCoupon(CouponEntity coupon, Double subtotal, UserEntity user) {
//        assertThat(!coupon.getEndDate().before(new Date()),ErrorCode.COUPON_EXPIRED);
//        assertThat(!coupon.getStartDate().after(new Date()),ErrorCode.COUPON_INVALID);
//        assertThat(!(coupon.getRemainingCount() < 0 && coupon.getUsedCount() > coupon.getTotalUsageLimit())
//                ,ErrorCode.COUPON_LIMIT_REACHED);
//        assertThat(!(subtotal < coupon.getMinOrderAmount()),ErrorCode.COUPON_MIN_ORDER_NOT_REACHED);
//        //check user đã dùng mã này chưa ??
//        assertThat(!(checkUseCoupon(coupon,user)),ErrorCode.COUPON_USED);
//    }
//
//    private double calculateDiscount(CouponEntity coupon, Double subtotal) {
//        double discount = 0;
//        if (coupon.getDiscountType().equals(DiscountType.PERCENTAGE.name())) {
//            discount = subtotal * coupon.getDiscountValue() / 100;
//            if (coupon.getMaxDiscountAmount() != null && discount > coupon.getMaxDiscountAmount()) {
//                discount = coupon.getMaxDiscountAmount();
//            }
//        } else if (coupon.getDiscountType().equals(DiscountType.FIXED.name())) {
//            discount = coupon.getDiscountValue();
//        }
//        return discount;
//    }

    private UserEntity getUser(String id) {
        return userRepository.findByIdAndDeletedAtIsNull(Long.valueOf(id))
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
    }

    private PaymentMethodEntity getPaymentMethod(String code) {
        return paymentMethodRepository.findByCodeAndDeletedAtIsNull(code)
                .orElseThrow(() -> new AppException(ErrorCode.PAYMENT_METHOD_NOT_FOUND));
    }

    private ProductEntity getProduct(Long id) {
        return productRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
    }

//    private boolean checkUseCoupon(CouponEntity coupon, UserEntity user) {
//        var order = orderRepository.findByCouponAndUserAndDeletedAtIsNull(coupon,user);
//        return  order != null;
//    }
//
//    private void assertThat(boolean condition, ErrorCode errorCode) {
//        if (!condition) {
//            throw new AppException(errorCode);
//        }
//    }
}
