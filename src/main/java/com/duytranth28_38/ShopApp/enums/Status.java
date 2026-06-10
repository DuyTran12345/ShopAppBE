package com.duytranth28_38.ShopApp.enums;

public enum Status {
    ACTIVE, //hoạt động
    PENDING, // chờ xác nhận
    CONFIRMED, //đã xác nhận
    PROCESSING, // đang xử lý
    SHIPPING, // đang giao
    DELIVERED, // đã giao
    CANCELLED, // đã hủy
    REFUNDED, //hoàn tiền
    AWAITING_PAYMENT, // Chờ thanh toán
    COMPLETED,         // Hoàn thành
}
