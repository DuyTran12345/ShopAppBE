package com.duytranth28_38.ShopApp.utils.email;

import com.duytranth28_38.ShopApp.entity.UserEntity;

public class EmailForgotPasswordUtil {

    private static EmailForgotPasswordUtil uniqueInstance;

    private EmailForgotPasswordUtil(){}

    public static EmailForgotPasswordUtil getInstance() {
        if (uniqueInstance == null) {
            uniqueInstance = new EmailForgotPasswordUtil();
        }
        return uniqueInstance;
    }

    public final String SUBJECT = "Thư xác nhận thay đổi mật khẩu - ShopApp";
    private static final int LINK_EXPIRED_MINUTES = 10;

    public String body(String link, String password, UserEntity user) {
        StringBuilder body = new StringBuilder();

        // Header
        body.append("<!DOCTYPE html>")
                .append("<html>")
                .append("<head>")
                .append("<meta charset='UTF-8'>")
                .append("<meta name='viewport' content='width=device-width, initial-scale=1.0'>")
                .append("<style>")
                .append("* { margin: 0; padding: 0; box-sizing: border-box; }")
                .append("body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; line-height: 1.6; color: #333; background-color: #f5f5f5; }")
                .append(".container { max-width: 600px; margin: 0 auto; background-color: #ffffff; box-shadow: 0 0 20px rgba(0,0,0,0.1); }")
                .append(".header { background: linear-gradient(135deg, #ff6b6b 0%, #ee5a24 100%); color: white; padding: 40px 30px; text-align: center; }")
                .append(".header h1 { font-size: 28px; font-weight: 300; margin-bottom: 10px; }")
                .append(".header p { opacity: 0.9; font-size: 16px; }")
                .append(".content { padding: 40px 30px; }")
                .append(".greeting { text-align: center; margin-bottom: 30px; }")
                .append(".greeting h2 { color: #333; font-size: 24px; margin-bottom: 10px; }")
                .append(".greeting p { color: #666; font-size: 16px; }")
                .append(".account-info { background-color: #f8f9fa; border-radius: 12px; padding: 25px; margin: 30px 0; border-left: 5px solid #007bff; }")
                .append(".account-info h3 { color: #007bff; margin-bottom: 15px; font-size: 18px; }")
                .append(".info-row { display: flex; align-items: center; margin-bottom: 12px; }")
                .append(".info-label { font-weight: 600; color: #555; min-width: 120px; }")
                .append(".info-value { color: #333; background-color: #e9ecef; padding: 8px 12px; border-radius: 6px; font-family: 'Courier New', monospace; }")
                .append(".password-warning { background-color: #fff3cd; border: 1px solid #ffeaa7; border-radius: 8px; padding: 20px; margin: 25px 0; }")
                .append(".password-warning h4 { color: #856404; margin-bottom: 10px; }")
                .append(".password-warning p { color: #856404; font-size: 14px; }")
                .append(".action-section { text-align: center; margin: 40px 0; }")
                .append(".action-section h3 { color: #333; margin-bottom: 20px; }")
                .append(".reset-button { display: inline-block; background: linear-gradient(135deg, #4CAF50 0%, #45a049 100%); color: white !important; padding: 15px 35px; text-decoration: none; border-radius: 50px; font-size: 18px; font-weight: 600; box-shadow: 0 8px 25px rgba(76, 175, 80, 0.3); transition: all 0.3s ease; }")
                .append(".reset-button:hover { transform: translateY(-2px); box-shadow: 0 12px 35px rgba(76, 175, 80, 0.4); }")
                .append(".link-container { background-color: #f8f9fa; border-radius: 8px; padding: 15px; margin: 20px 0; text-align: center; }")
                .append(".link-text { color: #666; font-size: 12px; word-break: break-all; }")
                .append(".timer-info { background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%); border-radius: 12px; padding: 20px; text-align: center; margin: 30px 0; }")
                .append(".timer-info .clock-icon { font-size: 24px; margin-bottom: 10px; }")
                .append(".timer-info h4 { color: #721c24; margin-bottom: 8px; }")
                .append(".timer-info p { color: #721c24; }")
                .append(".security-warning { background-color: #f8d7da; border: 1px solid #f5c6cb; border-radius: 8px; padding: 20px; margin: 30px 0; }")
                .append(".security-warning h4 { color: #721c24; margin-bottom: 10px; }")
                .append(".security-warning ul { color: #721c24; padding-left: 20px; }")
                .append(".security-warning li { margin-bottom: 5px; }")
                .append(".footer { background-color: #343a40; color: #ffffff; padding: 30px 20px; text-align: center; }")
                .append(".footer h4 { margin-bottom: 15px; }")
                .append(".footer p { opacity: 0.8; margin-bottom: 5px; }")
                .append(".footer .contact-info { margin: 15px 0; }")
                .append(".footer .contact-info a { color: #ffc107; text-decoration: none; }")
                .append("</style>")
                .append("</head>")
                .append("<body>");

        // Container
        body.append("<div class='container'>");

        // Header
        body.append("<div class='header'>")
                .append("<h1>🔐 Đặt Lại Mật Khẩu</h1>")
                .append("<p>Chúng tôi đã nhận được yêu cầu đặt lại mật khẩu của bạn</p>")
                .append("</div>");

        // Content
        body.append("<div class='content'>");

        // Greeting
        String fullName = "";
        if (user.getFirstName() != null || user.getLastName() != null) {
            fullName = (user.getFirstName() != null ? user.getFirstName() : "") + " " +
                    (user.getLastName() != null ? user.getLastName() : "");
            fullName = fullName.trim();
        }

        body.append("<div class='greeting'>")
                .append("<h2>Xin chào");
        if (!fullName.isEmpty()) {
            body.append(" ").append(fullName);
        }
        body.append("!</h2>")
                .append("<p>Chúng tôi đã tạo mật khẩu mới cho tài khoản của bạn</p>")
                .append("</div>");

        // Account info
        body.append("<div class='account-info'>")
                .append("<h3>📋 Thông tin tài khoản:</h3>")
                .append("<div class='info-row'>")
                .append("<span class='info-label'>📧 Email:</span>")
                .append("<span class='info-value'>").append(user.getEmail()).append("</span>")
                .append("</div>")
                .append("<div class='info-row'>")
                .append("<span class='info-label'>👤 Tài khoản:</span>")
                .append("<span class='info-value'>").append(user.getUsername()).append("</span>")
                .append("</div>")
                .append("<div class='info-row'>")
                .append("<span class='info-label'>🔑 Mật khẩu mới:</span>")
                .append("<span class='info-value'>").append(password).append("</span>")
                .append("</div>")
                .append("</div>");

        // Password warning
        body.append("<div class='password-warning'>")
                .append("<h4>⚠️ Lưu ý về mật khẩu mới:</h4>")
                .append("<p>• Đây là mật khẩu tạm thời, bạn nên đổi mật khẩu mới sau khi đăng nhập</p>")
                .append("<p>• Không chia sẻ mật khẩu này với bất kỳ ai</p>")
                .append("<p>• Lưu trữ mật khẩu ở nơi an toàn</p>")
                .append("</div>");

        // Action section
        body.append("<div class='action-section'>")
                .append("<h3>Để kích hoạt mật khẩu mới, vui lòng nhấn nút bên dưới:</h3>")
                .append("<a href='").append(link).append("' class='reset-button' target='_blank'>")
                .append("🚀 KÍCH HOẠT MẬT KHẨU MỚI")
                .append("</a>")
                .append("</div>");

        // Link container
        body.append("<div class='link-container'>")
                .append("<p style='color: #666; margin-bottom: 8px;'>Hoặc copy đường link sau vào trình duyệt:</p>")
                .append("<div class='link-text'>").append(link).append("</div>")
                .append("</div>");

        // Timer info
        body.append("<div class='timer-info'>")
                .append("<div class='clock-icon'>⏰</div>")
                .append("<h4>Thời hạn kích hoạt</h4>")
                .append("<p>Liên kết này có hiệu lực trong <strong>").append(LINK_EXPIRED_MINUTES).append(" phút</strong></p>")
                .append("<p>Sau thời gian này, bạn cần yêu cầu đặt lại mật khẩu mới</p>")
                .append("</div>");

        // Security warning
        body.append("<div class='security-warning'>")
                .append("<h4>🛡️ Bảo mật tài khoản:</h4>")
                .append("<ul>")
                .append("<li>Nếu bạn <strong>không yêu cầu</strong> đặt lại mật khẩu, vui lòng bỏ qua email này</li>")
                .append("<li>Kiểm tra và bảo mật thông tin tài khoản của bạn</li>")
                .append("<li>Đổi mật khẩu ngay sau khi đăng nhập thành công</li>")
                .append("<li>Sử dụng mật khẩu mạnh có ít nhất 8 ký tự</li>")
                .append("<li>Không sử dụng mật khẩu này cho các tài khoản khác</li>")
                .append("</ul>")
                .append("</div>");

        // Additional info
        body.append("<div style='background-color: #e3f2fd; border-radius: 8px; padding: 20px; text-align: center; margin: 30px 0;'>")
                .append("<p style='color: #1565c0; margin-bottom: 10px;'><strong>💡 Cần hỗ trợ?</strong></p>")
                .append("<p style='color: #1565c0;'>Nếu bạn gặp khó khăn trong quá trình đặt lại mật khẩu,<br/>")
                .append("vui lòng liên hệ với chúng tôi qua email hoặc hotline bên dưới</p>")
                .append("</div>");

        body.append("</div>");

        // Footer
        body.append("<div class='footer'>")
                .append("<h4>ShopApp - Hệ thống mua sắm trực tuyến</h4>")
                .append("<p>Trần Văn Duy TH28.38 - 2823156498</p>")
                .append("<div class='contact-info'>")
                .append("<p>📧 Email hỗ trợ: <a href='mailto:support@shopapp.com'>support@shopapp.com</a></p>")
                .append("<p>📞 Hotline: <strong>1900-xxxx</strong></p>")
                .append("<p>🕐 Thời gian hỗ trợ: 8:00 - 22:00 (Thứ 2 - Chủ nhật)</p>")
                .append("</div>")
                .append("<p style='font-size: 12px; margin-top: 20px; opacity: 0.7;'>")
                .append("Đây là email tự động từ hệ thống. Vui lòng không trả lời email này.<br/>")
                .append("© 2025 ShopApp. Tất cả quyền được bảo lưu.")
                .append("</p>")
                .append("</div>");

        body.append("</div>");
        body.append("</body></html>");

        return body.toString();
    }

    // Method cho plain text version
    public static String plainTextBody(String link, String password, UserEntity user) {
        return String.format(
                "🔐 ĐẶT LẠI MẬT KHẨU - SHOPAPP\n\n" +
                        "Xin chào %s,\n\n" +
                        "Chúng tôi đã nhận được yêu cầu đặt lại mật khẩu cho tài khoản của bạn.\n\n" +
                        "THÔNG TIN TÀI KHOẢN:\n" +
                        "📧 Email: %s\n" +
                        "👤 Tài khoản: %s\n" +
                        "🔑 Mật khẩu mới: %s\n\n" +
                        "KÍCH HOẠT MẬT KHẨU MỚI:\n" +
                        "Vui lòng truy cập đường link sau để kích hoạt:\n" +
                        "%s\n\n" +
                        "⏰ LƯU Ý:\n" +
                        "• Link có hiệu lực trong %d phút\n" +
                        "• Đổi mật khẩu ngay sau khi đăng nhập\n" +
                        "• Không chia sẻ thông tin này với ai\n\n" +
                        "🛡️ BẢO MẬT:\n" +
                        "Nếu bạn không yêu cầu đặt lại mật khẩu, vui lòng bỏ qua email này.\n\n" +
                        "Trân trọng,\n" +
                        "Đội ngũ ShopApp\n" +
                        "Hỗ trợ: support@shopapp.com | 1900-xxxx\n\n" +
                        "📧 Vui lòng không trả lời email này!",
                user.getUsername(), user.getEmail(), user.getUsername(), password, link, LINK_EXPIRED_MINUTES
        );
    }
}
