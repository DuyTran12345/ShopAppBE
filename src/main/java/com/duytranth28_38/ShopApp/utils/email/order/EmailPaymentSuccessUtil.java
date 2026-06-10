package com.duytranth28_38.ShopApp.utils.email.order;

import com.duytranth28_38.ShopApp.entity.OrderDetailsEntity;
import com.duytranth28_38.ShopApp.entity.OrderEntity;
import com.duytranth28_38.ShopApp.entity.UserEntity;

import java.time.LocalDateTime;

public class EmailPaymentSuccessUtil {
    private static EmailPaymentSuccessUtil uniqueInstance;

    private EmailPaymentSuccessUtil() {}

    public static EmailPaymentSuccessUtil getInstance() {
        if (uniqueInstance == null) {
            uniqueInstance = new EmailPaymentSuccessUtil();
        }
        return uniqueInstance;
    }

    public final String SUBJECT = "Thanh toán thành công - Đơn hàng đang được xử lý";

    public String body(OrderEntity order) {
        StringBuilder body = new StringBuilder();
        UserEntity user = order.getUser();

        // Header
        body.append("<!DOCTYPE html>")
                .append("<html>")
                .append("<head>")
                .append("<meta charset='UTF-8'>")
                .append("<style>")
                .append("body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }")
                .append(".container { max-width: 600px; margin: 0 auto; padding: 20px; }")
                .append(".header { background: linear-gradient(135deg, #28a745 0%, #20c997 100%); padding: 30px; text-align: center; }")
                .append(".header h2 { color: #ffffff; margin: 0; font-size: 24px; }")
                .append(".header p { color: #ffffff; margin: 10px 0 0 0; font-size: 14px; }")
                .append(".content { padding: 20px; }")
                .append(".order-info { background-color: #f9f9f9; padding: 15px; margin: 10px 0; border-left: 4px solid #007bff; }")
                .append(".order-details { margin: 20px 0; }")
                .append("table { width: 100%; border-collapse: collapse; margin: 10px 0; }")
                .append("th, td { padding: 10px; text-align: left; border-bottom: 1px solid #ddd; }")
                .append("th { background-color: #f2f2f2; }")
                .append(".total-row { font-weight: bold; background-color: #f0f8ff; }")
                .append(".success-notice { background-color: #d4edda; padding: 20px; margin: 15px 0; border-left: 4px solid #28a745; border-radius: 4px; text-align: center; }")
                .append(".payment-info { background-color: #d1ecf1; padding: 15px; margin: 15px 0; border-left: 4px solid #17a2b8; border-radius: 4px; }")
                .append(".next-steps { background-color: #e7f3ff; padding: 15px; margin: 15px 0; border-left: 4px solid #007bff; border-radius: 4px; }")
                .append(".footer { background-color: #f4f4f4; padding: 15px; text-align: center; margin-top: 20px; }")
                .append(".check-icon { font-size: 48px; color: #28a745; margin-bottom: 10px; }")
                .append("</style>")
                .append("</head>")
                .append("<body>");

        // Container
        body.append("<div class='container'>");

        // Header
        body.append("<div class='header'>")
                .append("<div style='font-size: 60px; margin-bottom: 10px;'>✓</div>")
                .append("<h2>THANH TOÁN THÀNH CÔNG</h2>")
                .append("<p>Đơn hàng của bạn đang được xử lý</p>")
                .append("</div>");

        // Content
        body.append("<div class='content'>");

        // Greeting
        String fullName = (user.getFirstName() != null ? user.getFirstName() : "") + " " +
                (user.getLastName() != null ? user.getLastName() : "");
        fullName = fullName.trim();
        if (fullName.isEmpty()) {
            fullName = user.getUsername();
        }

        body.append("<p><strong>Xin chào: ").append(user.getUsername())
                .append(" - ").append(fullName).append("</strong></p>");

        // Success notice
        body.append("<div class='success-notice'>")
                .append("<div class='check-icon'>✓</div>")
                .append("<h3 style='color: #155724; margin: 10px 0;'>Thanh toán thành công!</h3>")
                .append("<p style='margin: 5px 0; color: #155724;'>Đơn hàng <strong>#").append(order.getId())
                .append("</strong> đã được thanh toán</p>")
                .append("<p style='margin: 5px 0 0 0; color: #155724; font-size: 14px;'>Thời gian: <strong>")
                .append(formatDateTime(LocalDateTime.now())).append("</strong></p>")
                .append("</div>");

        // Payment confirmation
        body.append("<p>Cảm ơn bạn đã hoàn tất thanh toán! Chúng tôi đã nhận được khoản thanh toán của bạn và đơn hàng đang được xử lý.</p>");

        // Payment info
        body.append("<div class='payment-info'>")
                .append("<h3 style='color: #0c5460; margin-top: 0;'>Thông tin thanh toán:</h3>")
                .append("<p><strong>Số tiền đã thanh toán:</strong> <span style='color: #28a745; font-size: 20px; font-weight: bold;'>")
                .append(formatCurrency(order.getTotalAmount())).append("</span></p>")
                .append("<p><strong>Phương thức thanh toán:</strong> ").append(order.getPaymentMethod() != null ? order.getPaymentMethod().getName() : "Chưa có").append("</p>")
                .append("<p><strong>Thời gian thanh toán:</strong> ").append(formatDateTime(LocalDateTime.now())).append("</p>")
                .append("<p><strong>Trạng thái:</strong> <span style='color: #28a745; font-weight: bold;'>Đã thanh toán</span></p>")
                .append("</div>");

        // Order info box
        body.append("<div class='order-info'>")
                .append("<h3>Thông tin đơn hàng:</h3>")
                .append("<p><strong>Mã đơn hàng:</strong> #").append(order.getId()).append("</p>")
                .append("<p><strong>Ngày đặt hàng:</strong> ").append(formatDateTime(order.getCreatedTime())).append("</p>")
                .append("<p><strong>Trạng thái đơn hàng:</strong> ").append(getStatusText(order.getStatus())).append("</p>")
                .append("<p><strong>Địa chỉ giao hàng:</strong> ").append(order.getShippingAddress() != null ? order.getShippingAddress() : "Chưa có").append("</p>")
                .append("<p><strong>Phương thức vận chuyển:</strong> ").append(order.getShippingMethod() != null ? order.getShippingMethod() : "Chưa có").append("</p>");

        if (order.getNote() != null && !order.getNote().isEmpty()) {
            body.append("<p><strong>Ghi chú:</strong> ").append(order.getNote()).append("</p>");
        }

        body.append("</div>");

        // Order details table
        body.append("<div class='order-details'>")
                .append("<h3>Chi tiết đơn hàng:</h3>")
                .append("<table>")
                .append("<thead>")
                .append("<tr>")
                .append("<th>Sản phẩm</th>")
                .append("<th>Số lượng</th>")
                .append("<th>Đơn giá</th>")
                .append("<th>Thành tiền</th>")
                .append("</tr>")
                .append("</thead>")
                .append("<tbody>");

        // Order items
        if (order.getOrderDetails() != null && !order.getOrderDetails().isEmpty()) {
            for (OrderDetailsEntity detail : order.getOrderDetails()) {
                body.append("<tr>")
                        .append("<td>").append(detail.getProduct().getName() != null ? detail.getProduct().getName() : "Sản phẩm #" + detail.getProduct().getId()).append("</td>")
                        .append("<td>").append(detail.getQuantity()).append("</td>")
                        .append("<td>").append(formatCurrency(detail.getProduct().getPrice())).append("</td>")
                        .append("<td>").append(formatCurrency(detail.getSubtotal())).append("</td>")
                        .append("</tr>");
            }
        }

        // Summary rows
        body.append("<tr>")
                .append("<td colspan='3'><strong>Tạm tính:</strong></td>")
                .append("<td><strong>").append(formatCurrency(order.getSubtotal())).append("</strong></td>")
                .append("</tr>");

        if (order.getShippingFee() != null && order.getShippingFee() > 0) {
            body.append("<tr>")
                    .append("<td colspan='3'><strong>Phí vận chuyển:</strong></td>")
                    .append("<td><strong>").append(formatCurrency(order.getShippingFee())).append("</strong></td>")
                    .append("</tr>");
        }

        if (order.getDiscountAmount() != null && order.getDiscountAmount() > 0) {
            body.append("<tr>")
                    .append("<td colspan='3'><strong>Giảm giá");
            if (order.getCoupon() != null) {
                body.append(" (").append(order.getCoupon().getCode()).append(")");
            }
            body.append(":</strong></td>")
                    .append("<td><strong style='color: #dc3545;'>-").append(formatCurrency(order.getDiscountAmount())).append("</strong></td>")
                    .append("</tr>");
        }

        body.append("<tr class='total-row'>")
                .append("<td colspan='3'><strong>TỔNG CỘNG:</strong></td>")
                .append("<td><strong style='color: #28a745; font-size: 18px;'>").append(formatCurrency(order.getTotalAmount())).append("</strong></td>")
                .append("</tr>");

        body.append("</tbody>")
                .append("</table>")
                .append("</div>");

        // Next steps
        body.append("<div class='next-steps'>")
                .append("<h3 style='color: #004085; margin-top: 0;'>Các bước tiếp theo:</h3>")
                .append("<ul style='color: #004085; margin-bottom: 0;'>")
                .append("<li><strong>Đơn hàng đang được chuẩn bị:</strong> Chúng tôi sẽ bắt đầu đóng gói sản phẩm cho bạn</li>")
                .append("<li><strong>Thông báo vận chuyển:</strong> Bạn sẽ nhận được email khi đơn hàng được giao cho đơn vị vận chuyển</li>")
                .append("<li><strong>Theo dõi đơn hàng:</strong> Bạn có thể theo dõi tình trạng đơn hàng trong tài khoản của mình</li>")
                .append("<li><strong>Thời gian giao hàng dự kiến:</strong> 3-5 ngày làm việc</li>")
                .append("</ul>")
                .append("</div>");

        // Additional info
        body.append("<div style='background-color: #fff3cd; padding: 15px; margin: 15px 0; border-radius: 4px;'>")
                .append("<p style='color: #856404; margin: 0;'><strong>ℹ Lưu ý:</strong></p>")
                .append("<ul style='color: #856404; margin: 10px 0 0 0;'>")
                .append("<li>Vui lòng giữ mã đơn hàng <strong>#").append(order.getId()).append("</strong> để tra cứu và nhận hàng</li>")
                .append("<li>Kiểm tra kỹ sản phẩm khi nhận hàng</li>")
                .append("<li>Liên hệ với chúng tôi ngay nếu có bất kỳ vấn đề nào</li>")
                .append("</ul>")
                .append("</div>");

        // Thank you message
        body.append("<p><strong>Cảm ơn bạn đã tin tưởng và mua hàng tại ShopApp!</strong></p>")
                .append("<p>Chúng tôi sẽ cố gắng mang đến cho bạn trải nghiệm mua sắm tuyệt vời nhất. Nếu có bất kỳ thắc mắc nào, vui lòng liên hệ với chúng tôi qua email hoặc hotline.</p>");

        // Close content and container
        body.append("</div>");

        // Footer
        body.append("<div class='footer'>")
                .append("<p><strong>ShopApp</strong></p>")
                .append("<p>Email: support@shopapp.com | Hotline: 1900-xxxx</p>")
                .append("<p><em>Đây là email tự động, vui lòng không reply email này.</em></p>")
                .append("</div>");

        body.append("</div>");

        // Close HTML
        body.append("</body></html>");

        return body.toString();
    }

    private String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) return "Chưa có";
        return dateTime.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
    }

    private String formatCurrency(Double amount) {
        if (amount == null) return "0 ₫";
        return String.format("%,.0f ₫", amount);
    }

    private String getStatusText(String status) {
        if (status == null) return "Chưa xác định";
        switch (status.toUpperCase()) {
            case "PENDING": return "Chờ xử lý";
            case "CONFIRMED": return "Đã xác nhận";
            case "PROCESSING": return "Đang xử lý";
            case "SHIPPING": return "Đang giao hàng";
            case "DELIVERED": return "Đã giao hàng";
            case "CANCELLED": return "Đã hủy";
            case "REFUNDED": return "Đã hoàn tiền";
            default: return status;
        }
    }
}
