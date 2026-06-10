package com.duytranth28_38.ShopApp.exception;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public enum ErrorCode {

    UNCATEGORIZED_EXCEPTION(9999,"Uncategorized error", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_KEY(1001,"Invalid message key",HttpStatus.BAD_REQUEST),

    //authentication
    USER_EXISTED(1002,"User existed",HttpStatus.BAD_REQUEST),
    EMAIL_OR_PHONE_EXISTED(1003,"Email or phone existed",HttpStatus.BAD_REQUEST),
    USER_NOT_FOUND(1004,"User not found",HttpStatus.NOT_FOUND),
    CANNOT_SEND_EMAIL(1005,"Cannot send email",HttpStatus.BAD_REQUEST),
    UNAUTHORIZED(1006,"Bạn không có quyền truy cập", HttpStatus.UNAUTHORIZED),
    USER_NOT_EXISTED(1007,"Chưa có người dùng này, hãy đăng ký",HttpStatus.NOT_FOUND),
    WRONG_PASSWORD(1008,"Thông tin tài khoản hoặc mật khẩu không chính xác",HttpStatus.BAD_REQUEST),
    REPASS_NOT_MATCHES_PASSWORD(1009,"Mật khẩu nhập lại không khớp",HttpStatus.BAD_REQUEST),
    USER_NOT_ACTIVE(1010,"Tài khoản chưa xác thực",HttpStatus.BAD_REQUEST),
    USER_IS_BAN(1010,"Tài khoản đã bị khóa",HttpStatus.BAD_REQUEST),
    EMAIL_EXISTED(1011,"Email đã tồn tại trong hệ thống",HttpStatus.BAD_REQUEST),
    WRONG_PASSWORD_OLD(1012,"Mật khẩu cũ nhập lại không đúng",HttpStatus.BAD_REQUEST),
    REPASS_MATCHES_PASSWORD_OLD(1013,"Mật khẩu mới phải khác mật khẩu cũ",HttpStatus.BAD_REQUEST),
    LINK_HAS_EXPIRED(1014,"Liên kết đã hết hiệu lực",HttpStatus.GONE),
    IS_RESET_PASSWORD(1015,"Bạn đã đặt lại mật khẩu rồi",HttpStatus.CONFLICT),
    USER_ACTIVE(1016,"Tài khoản đã xác thực",HttpStatus.BAD_REQUEST),
    OTP_NOT_FOUND(1017, "Không tìm thấy mã xác thực", HttpStatus.NOT_FOUND),
    OTP_EXPIRED(1018, "Mã OTP đã hết hạn", HttpStatus.BAD_REQUEST),
    OTP_INVALID(1019, "Mã OTP không chính xác", HttpStatus.BAD_REQUEST),
    LINK_RESET_PASSWORD_INVALID(1020, "Liên kết không hợp lệ, vui lòng thao tác lại chức năng quên mật khẩu"
            , HttpStatus.BAD_REQUEST),

    //permission, role
    PERMISSION_EXISTED(2001,"Permission đã tồn tại", HttpStatus.BAD_REQUEST),
    PERMISSION_NOT_FOUND(2002,"Permission không tồn tại",HttpStatus.NOT_FOUND),
    ROLE_EXISTED(2003,"Role đã tồn tại", HttpStatus.BAD_REQUEST),
    ROLE_NOT_FOUND(2004,"Role không tồn tại",HttpStatus.NOT_FOUND),

    //File
    FILE_NOT_EMPTY(3001,"File không được để trống", HttpStatus.BAD_REQUEST),
    FILE_EXTENSION_IS_NULL(3002,"File phải có đuôi mở rộng", HttpStatus.BAD_REQUEST),
    FILE_EXTENSION_NOT_ALLOWED(3003,"Chỉ cho phép upload file có đuôi: %s", HttpStatus.BAD_REQUEST),
    FILE_NOT_MIME_TYPE_IMG(3004,"File phải là định dạng ảnh", HttpStatus.BAD_REQUEST),
    FILE_MIME_TYPE_IMG_NOT_ALLOWED(3005,"Định dạng ảnh không được hỗ trợ: %s", HttpStatus.BAD_REQUEST),
    FILE_NOT_FOUND(3006,"Không tìm thấy file", HttpStatus.NOT_FOUND),
    FILE_NOT_DELETE(3007,"Không thể xóa file", HttpStatus.BAD_REQUEST),
    DIRECTORY_NOT_EXISTED(3008,"Thư mục không tồn tại", HttpStatus.BAD_REQUEST),


    //category
    CATEGORY_NOT_FOUND(4001,"Không tìm thấy danh mục", HttpStatus.NOT_FOUND),

    //brand
    BRAND_NOT_FOUND(5001,"Không tìm thấy hãng sản xuất", HttpStatus.NOT_FOUND),

    //product
    PRODUCT_NOT_FOUND(6001,"Không tìm thấy sản phẩm", HttpStatus.NOT_FOUND),
    PRODUCT_HAS_NO_REVIEW(6002,"Sản phẩm chưa có đánh giá nào", HttpStatus.NOT_FOUND),
    PRODUCT_OUT_OF_STOCK(6002,"Đã hết sản phẩm", HttpStatus.NOT_FOUND),

    //cart
    CART_NOT_FOUND(7001,"Không tìm thấy giỏ hàng này", HttpStatus.NOT_FOUND),
    CART_INVALID_QUANTITY(7002,"Số lượng không hợp lệ", HttpStatus.BAD_REQUEST),
    CART_EMPTY(7003,"Giỏ hàng trống", HttpStatus.NOT_FOUND),
    CART_SUBTOTAL_IS_NULL(7004,"Bạn chưa chọn sản phẩm nào", HttpStatus.NOT_FOUND),


    //coupon
    COUPON_NOT_FOUND(8001,"Không tìm thấy mã giảm giá", HttpStatus.NOT_FOUND),
    COUPON_DATE_INVALID(8002,"Ngày kết thúc phải lớn hơn ngày bắt đầu", HttpStatus.BAD_REQUEST),
    COUPON_END_DATE_INVALID(8002,"Phải có ngày kết thúc", HttpStatus.BAD_REQUEST),
    COUPON_EXISTED(8003,"Mã giảm giá đã tồn tại",HttpStatus.BAD_REQUEST),
    COUPON_EXPIRED(8004,"Đã hết hạn sử dụng mã giảm giá này",HttpStatus.BAD_REQUEST),
    COUPON_INVALID(8005,"Mã giảm giá không hợp lệ", HttpStatus.BAD_REQUEST),
    COUPON_LIMIT_REACHED(8006,"Mã giảm giá đã hết lượt sử dụng, vui lòng chọn mã giảm giá khác"
            ,HttpStatus.BAD_REQUEST),
    COUPON_MIN_ORDER_NOT_REACHED(8007,"Giá trị đơn hàng không đủ điều kiện để sử dụng mã giảm giá này"
            ,HttpStatus.BAD_REQUEST),
    COUPON_USED(8008,"Bạn đã sử dụng mã giảm giá này rồi!",HttpStatus.BAD_REQUEST),

    //payment
    PAYMENT_METHOD_ALREADY_EXISTS(9001,"Phương thức thanh toán đã tồn tại", HttpStatus.CONFLICT),
    PAYMENT_METHOD_NOT_FOUND(9002,"Phương thức thanh toán không tồn tại", HttpStatus.NOT_FOUND),

    ORDER_NOT_FOUND(10001,"Đơn hàng không tồn tại", HttpStatus.NOT_FOUND),
    ORDER_PAID(10002,"Đơn hàng đã thanh toán", HttpStatus.BAD_REQUEST),
    ORDER_INVALID(10003,"Đơn hàng không hợp lệ", HttpStatus.BAD_REQUEST),

    //review
    REVIEW_NOT_FOUND(11001,"Đánh giá không tồn tại", HttpStatus.NOT_FOUND),
    REVIEW_RATING_TOO_HIGH(11002, "Tối đa 5 sao!", HttpStatus.BAD_REQUEST),
    REVIEW_RATING_TOO_LOW(11003, "Tối thiểu 1 sao!", HttpStatus.BAD_REQUEST),

    //banner
    BANNER_NOT_FOUND(12001,"Quảng cáo không tồn tại không tồn tại", HttpStatus.NOT_FOUND),

    //payment
    QR_NOT_FOUND(13001,"Mã QR không tồn tại", HttpStatus.NOT_FOUND),
    QR_CANCEL(13002,"Mã QR đã hủy thanh toán", HttpStatus.BAD_REQUEST),
    QR_PAIR(13003,"Mã QR đã được thanh toán", HttpStatus.BAD_REQUEST);

    ;


    int code;
    String message;
    HttpStatusCode httpStatusCode;
}
