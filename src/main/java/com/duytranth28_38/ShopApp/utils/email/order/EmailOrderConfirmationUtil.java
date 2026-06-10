package com.duytranth28_38.ShopApp.utils.email.order;

import com.duytranth28_38.ShopApp.dto.response.order.OrderConfirmResponse;
import com.duytranth28_38.ShopApp.entity.UserEntity;

import java.time.LocalDateTime;

public class EmailOrderConfirmationUtil {
    private static EmailOrderConfirmationUtil uniqueInstance;

    private EmailOrderConfirmationUtil() {}

    public static EmailOrderConfirmationUtil getInstance() {
        if (uniqueInstance == null) {
            uniqueInstance = new EmailOrderConfirmationUtil();
        }
        return uniqueInstance;
    }

    public final String SUBJECT = "Đặt hàng thành công - Vui lòng thanh toán";

    public String body(UserEntity user, OrderConfirmResponse order) {
        StringBuilder body = new StringBuilder();

        // Header
        body.append("<!DOCTYPE html>")
                .append("<html>")
                .append("<head>")
                .append("<meta charset='UTF-8'>")
                .append("<style>")
                .append("body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }")
                .append(".container { max-width: 600px; margin: 0 auto; padding: 20px; }")
                .append(".header { background-color: #28a745; padding: 20px; text-align: center; }")
                .append(".header h2 { color: #ffffff; margin: 0; }")
                .append(".content { padding: 20px; }")
                .append(".order-info { background-color: #f9f9f9; padding: 15px; margin: 10px 0; border-left: 4px solid #007bff; }")
                .append(".order-details { margin: 20px 0; }")
                .append("table { width: 100%; border-collapse: collapse; margin: 10px 0; }")
                .append("th, td { padding: 10px; text-align: left; border-bottom: 1px solid #ddd; }")
                .append("th { background-color: #f2f2f2; }")
                .append(".total-row { font-weight: bold; background-color: #f0f8ff; }")
                .append(".success-notice { background-color: #d4edda; padding: 15px; margin: 15px 0; border-left: 4px solid #28a745; border-radius: 4px; }")
                .append(".payment-warning { background-color: #fff3cd; padding: 15px; margin: 15px 0; border-left: 4px solid #ffc107; border-radius: 4px; }")
                .append(".payment-urgent { background-color: #f8d7da; padding: 15px; margin: 15px 0; border-left: 4px solid #dc3545; border-radius: 4px; }")
                .append(".footer { background-color: #f4f4f4; padding: 15px; text-align: center; margin-top: 20px; }")
                .append(".btn { display: inline-block; padding: 12px 30px; background-color: #007bff; color: #ffffff; text-decoration: none; border-radius: 5px; font-weight: bold; margin: 10px 5px; }")
                .append(".btn-primary { background-color: #007bff; }")
                .append(".btn-success { background-color: #28a745; }")
                .append("</style>")
                .append("</head>")
                .append("<body>");

        // Container
        body.append("<div class='container'>");

        // Header
        body.append("<div class='header'>")
                .append("<h2>✓ ĐẶT HÀNG THÀNH CÔNG</h2>")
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
                .append("<p style='margin: 0; color: #155724;'><strong>✓ Bạn đã đặt hàng thành công!</strong></p>")
                .append("<p style='margin: 5px 0 0 0; color: #155724;'>Mã đơn hàng: <strong>#").append(order.getId()).append("</strong></p>")
                .append("</div>");

        // Order confirmation
        body.append("<p>Cảm ơn bạn đã đặt hàng tại ShopApp. Đơn hàng của bạn đã được tiếp nhận vào lúc <strong>")
                .append(formatDateTime(order.getCreatedTime())).append("</strong></p>");

        // IMPORTANT: Payment requirement
        body.append("<div class='payment-urgent'>")
                .append("<h3 style='color: #721c24; margin-top: 0;'>⚠ QUAN TRỌNG: YÊU CẦU THANH TOÁN</h3>")
                .append("<p style='color: #721c24; margin: 0;'><strong>Đơn hàng của bạn chưa được thanh toán!</strong></p>")
                .append("<p style='color: #721c24; margin: 5px 0;'>Vui lòng thanh toán trước ngày: <strong style='font-size: 18px;'>")
                .append(formatDateTime(order.getPaymentDeadline())).append("</strong></p>")
                .append("<p style='color: #721c24; margin: 5px 0 0 0;'><em>Nếu không thanh toán đúng hạn, đơn hàng sẽ tự động bị hủy.</em></p>")
                .append("</div>");

        // Order info box
        body.append("<div class='order-info'>")
                .append("<h3>Thông tin đơn hàng:</h3>")
                .append("<p><strong>Mã đơn hàng:</strong> #").append(order.getId()).append("</p>")
                .append("<p><strong>Ngày đặt hàng:</strong> ").append(formatDateTime(order.getCreatedTime())).append("</p>")
                .append("<p><strong>Trạng thái:</strong> ").append(getStatusText(order.getStatus())).append("</p>")
                .append("<p><strong>Phương thức thanh toán:</strong> ").append(order.getPaymentMethodName() != null ? order.getPaymentMethodName() : "Chưa có").append("</p>")
                .append("<p><strong>Hạn thanh toán:</strong> <span style='color: #dc3545; font-weight: bold;'>")
                .append(formatDateTime(order.getPaymentDeadline())).append("</span></p>")
                .append("</div>");

        // Order summary
        body.append("<div class='order-details'>")
                .append("<h3>Tổng quan đơn hàng:</h3>")
                .append("<table>")
                .append("<tbody>");

        body.append("<tr>")
                .append("<td><strong>Tạm tính:</strong></td>")
                .append("<td style='text-align: right;'><strong>").append(formatCurrency(order.getSubtotal())).append("</strong></td>")
                .append("</tr>");

        if (order.getDiscountAmount() != null && order.getDiscountAmount() > 0) {
            body.append("<tr>")
                    .append("<td><strong>Giảm giá:</strong></td>")
                    .append("<td style='text-align: right;'><strong style='color: #dc3545;'>-").append(formatCurrency(order.getDiscountAmount())).append("</strong></td>")
                    .append("</tr>");
        }

        body.append("<tr class='total-row'>")
                .append("<td><strong>TỔNG CỘNG:</strong></td>")
                .append("<td style='text-align: right;'><strong style='color: #007bff; font-size: 18px;'>").append(formatCurrency(order.getTotalAmount())).append("</strong></td>")
                .append("</tr>");

        body.append("</tbody>")
                .append("</table>")
                .append("</div>");

        // Payment status and action
        body.append("<div class='payment-warning'>")
                .append("<h3 style='color: #856404; margin-top: 0;'>Trạng thái thanh toán:</h3>")
                .append("<p style='color: #856404;'><strong>⚠ Chưa thanh toán</strong></p>")
                .append("<p style='color: #856404;'>Số tiền cần thanh toán: <strong style='font-size: 20px;'>")
                .append(formatCurrency(order.getTotalAmount())).append("</strong></p>")
                .append("<p style='color: #856404; margin-bottom: 10px;'>Phương thức: <strong>").append(order.getPaymentMethodName()).append("</strong></p>")
                .append("<div style='text-align: center;'>")
                .append("<a href='#' class='btn btn-success'>THANH TOÁN NGAY</a>")
                .append("<a href='#' class='btn btn-primary'>XEM CHI TIẾT ĐƠN HÀNG</a>")
                .append("</div>")
                .append("</div>");

        // Payment instructions
        body.append("<div style='background-color: #e7f3ff; padding: 15px; margin: 15px 0; border-left: 4px solid #007bff; border-radius: 4px;'>")
                .append("<h3 style='color: #004085; margin-top: 0;'>Hướng dẫn thanh toán:</h3>")
                .append("<ol style='color: #004085; margin-bottom: 0;'>")
                .append("<li>Nhấn vào nút <strong>\"THANH TOÁN NGAY\"</strong> ở trên</li>")
                .append("<li>Chọn phương thức thanh toán phù hợp</li>")
                .append("<li>Hoàn tất giao dịch theo hướng dẫn</li>")
                .append("<li>Bạn sẽ nhận được email xác nhận sau khi thanh toán thành công</li>")
                .append("</ol>")
                .append("</div>");

        // Important notes
        body.append("<div style='background-color: #fff3cd; padding: 15px; margin: 15px 0; border-radius: 4px;'>")
                .append("<h3 style='color: #856404; margin-top: 0;'>Lưu ý quan trọng:</h3>")
                .append("<ul style='color: #856404; margin-bottom: 0;'>")
                .append("<li><strong>Đơn hàng chỉ được xử lý sau khi thanh toán thành công</strong></li>")
                .append("<li>Hạn thanh toán: <strong>").append(formatDateTime(order.getPaymentDeadline())).append("</strong></li>")
                .append("<li>Đơn hàng sẽ tự động hủy nếu không thanh toán đúng hạn</li>")
                .append("<li>Vui lòng kiểm tra kỹ thông tin đơn hàng trước khi thanh toán</li>")
                .append("</ul>")
                .append("</div>");

        // Thank you message
        body.append("<p>Cảm ơn bạn đã tin tưởng và mua hàng tại cửa hàng của chúng tôi!</p>")
                .append("<p>Nếu có bất kỳ thắc mắc nào về đơn hàng hoặc thanh toán, vui lòng liên hệ với chúng tôi qua email hoặc hotline.</p>");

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
