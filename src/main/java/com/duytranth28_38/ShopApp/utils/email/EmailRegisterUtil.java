package com.duytranth28_38.ShopApp.utils.email;

public class EmailRegisterUtil {

    private static EmailRegisterUtil uniqueInstance;

    private EmailRegisterUtil(){}

    public static EmailRegisterUtil getInstance() {
        if (uniqueInstance == null) {
            uniqueInstance = new EmailRegisterUtil();
        }
        return uniqueInstance;
    }

    public final String SUBJECT = "Welcome to Shop - Trần Văn Duy TH28.38 - 2823156498";
    private static final int OTP_EXPIRED_MINUTES = 10;

    public String body(String username, int otp) {
        StringBuilder body = new StringBuilder();

        // Header
        body.append("<!DOCTYPE html>")
                .append("<html>")
                .append("<head>")
                .append("<meta charset='UTF-8'>")
                .append("<style>")
                .append("body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; line-height: 1.6; color: #333; background-color: #f4f4f4; margin: 0; padding: 0; }")
                .append(".container { max-width: 600px; margin: 0 auto; background-color: #ffffff; }")
                .append(".header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 30px 20px; text-align: center; }")
                .append(".header h1 { margin: 0; font-size: 28px; font-weight: 300; }")
                .append(".header p { margin: 10px 0 0 0; opacity: 0.9; font-size: 16px; }")
                .append(".content { padding: 40px 30px; }")
                .append(".welcome-message { text-align: center; margin-bottom: 30px; }")
                .append(".welcome-message h2 { color: #333; font-size: 24px; margin-bottom: 10px; }")
                .append(".welcome-message p { color: #666; font-size: 16px; }")
                .append(".otp-container { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); border-radius: 15px; padding: 30px; text-align: center; margin: 30px 0; box-shadow: 0 10px 30px rgba(0,0,0,0.1); }")
                .append(".otp-label { color: white; font-size: 16px; margin-bottom: 15px; font-weight: 500; }")
                .append(".otp-code { background-color: white; color: #333; font-size: 36px; font-weight: bold; padding: 20px 30px; border-radius: 10px; letter-spacing: 8px; display: inline-block; box-shadow: 0 5px 15px rgba(0,0,0,0.1); }")
                .append(".otp-expiry { color: white; font-size: 14px; margin-top: 15px; opacity: 0.9; }")
                .append(".info-box { background-color: #e8f4fd; border-left: 4px solid #2196F3; padding: 20px; margin: 30px 0; border-radius: 5px; }")
                .append(".info-box h3 { margin: 0 0 10px 0; color: #1976D2; font-size: 18px; }")
                .append(".info-box p { margin: 5px 0; color: #555; }")
                .append(".warning-box { background-color: #fff3cd; border-left: 4px solid #ffc107; padding: 20px; margin: 30px 0; border-radius: 5px; }")
                .append(".warning-box p { margin: 5px 0; color: #856404; }")
                .append(".steps { margin: 30px 0; }")
                .append(".step { display: flex; align-items: center; margin-bottom: 15px; padding: 15px; background-color: #f8f9fa; border-radius: 8px; }")
                .append(".step-number { background-color: #007bff; color: white; border-radius: 50%; width: 30px; height: 30px; display: flex; align-items: center; justify-content: center; margin-right: 15px; font-weight: bold; }")
                .append(".step-content { flex: 1; }")
                .append(".footer { background-color: #f8f9fa; padding: 30px 20px; text-align: center; border-top: 1px solid #dee2e6; }")
                .append(".footer p { margin: 5px 0; color: #6c757d; }")
                .append(".social-links { margin: 20px 0; }")
                .append(".social-links a { display: inline-block; margin: 0 10px; color: #007bff; text-decoration: none; }")
                .append("</style>")
                .append("</head>")
                .append("<body>");

        // Container
        body.append("<div class='container'>");

        // Header
        body.append("<div class='header'>")
                .append("<h1>🎉 Chào mừng đến với ShopApp!</h1>")
                .append("<p>Cảm ơn bạn đã đăng ký tài khoản</p>")
                .append("</div>");

        // Content
        body.append("<div class='content'>");

        // Welcome message
        body.append("<div class='welcome-message'>")
                .append("<h2>Xin chào ").append(username).append("!</h2>")
                .append("<p>Chúng tôi rất vui mừng chào đón bạn gia nhập cộng đồng ShopApp.<br/>")
                .append("Để hoàn tất quá trình đăng ký, vui lòng xác thực tài khoản của bạn.</p>")
                .append("</div>");

        // OTP Container
        body.append("<div class='otp-container'>")
                .append("<div class='otp-label'>🔐 MÃ XÁC THỰC CỦA BẠN</div>")
                .append("<div class='otp-code'>").append(String.format("%06d", otp)).append("</div>")
                .append("<div class='otp-expiry'>⏰ Mã có hiệu lực trong ").append(OTP_EXPIRED_MINUTES).append(" phút</div>")
                .append("</div>");

        // Steps to verify
        body.append("<div class='info-box'>")
                .append("<h3>📝 Các bước xác thực tài khoản:</h3>")
                .append("<div class='steps'>")
                .append("<div class='step'>")
                .append("<div class='step-number'>1</div>")
                .append("<div class='step-content'>Truy cập vào trang xác thực trên ứng dụng ShopApp</div>")
                .append("</div>")
                .append("<div class='step'>")
                .append("<div class='step-number'>2</div>")
                .append("<div class='step-content'>Nhập mã OTP <strong>").append(String.format("%06d", otp)).append("</strong> vào ô xác thực</div>")
                .append("</div>")
                .append("<div class='step'>")
                .append("<div class='step-number'>3</div>")
                .append("<div class='step-content'>Nhấn \"Xác thực\" để hoàn tất quá trình đăng ký</div>")
                .append("</div>")
                .append("</div>")
                .append("</div>");

        // Warning box
        body.append("<div class='warning-box'>")
                .append("<p><strong>⚠️ Lưu ý quan trọng:</strong></p>")
                .append("<p>• Mã OTP chỉ có hiệu lực trong <strong>").append(OTP_EXPIRED_MINUTES).append(" phút</strong> kể từ khi nhận email này</p>")
                .append("<p>• Không chia sẻ mã này với bất kỳ ai để đảm bảo bảo mật tài khoản</p>")
                .append("<p>• Nếu bạn không thực hiện đăng ký này, vui lòng bỏ qua email hoặc liên hệ với chúng tôi</p>")
                .append("</div>");

        // Benefits section
        body.append("<div class='info-box'>")
                .append("<h3>🌟 Những lợi ích khi là thành viên ShopApp:</h3>")
                .append("<p>✅ Mua sắm với hàng nghìn sản phẩm chất lượng</p>")
                .append("<p>✅ Nhận thông báo về các chương trình khuyến mãi đặc biệt</p>")
                .append("<p>✅ Tích điểm và đổi quà hấp dẫn</p>")
                .append("<p>✅ Hỗ trợ khách hàng 24/7</p>")
                .append("<p>✅ Giao hàng nhanh chóng và đảm bảo</p>")
                .append("</div>");

        // Contact info
        body.append("<p style='text-align: center; margin-top: 30px;'>")
                .append("Nếu bạn gặp khó khăn trong quá trình xác thực, vui lòng liên hệ:<br/>")
                .append("📧 Email: <a href='mailto:support@shopapp.com'>support@shopapp.com</a><br/>")
                .append("📞 Hotline: <strong>1900-xxxx</strong><br/>")
                .append("🕐 Thời gian hỗ trợ: 8:00 - 22:00 (Thứ 2 - Chủ nhật)")
                .append("</p>");

        body.append("</div>");

        // Footer
        body.append("<div class='footer'>")
                .append("<p><strong>ShopApp - Trần Văn Duy TH28.38</strong></p>")
                .append("<p>Mã sinh viên: 2823156498</p>")
                .append("<div class='social-links'>")
                .append("<a href='#'>Facebook</a> | ")
                .append("<a href='#'>Instagram</a> | ")
                .append("<a href='#'>Website</a>")
                .append("</div>")
                .append("<p style='font-size: 12px; color: #999; margin-top: 20px;'>")
                .append("Đây là email tự động từ hệ thống. Vui lòng không trả lời email này.<br/>")
                .append("© 2025 ShopApp. Tất cả quyền được bảo lưu.")
                .append("</p>")
                .append("</div>");

        body.append("</div>");
        body.append("</body></html>");

        return body.toString();
    }

    // Method cho plain text version (backup)
    public String plainTextBody(String username, int otp) {
        return String.format(
                "🎉 CHÀO MỪNG ĐÁN VỚI SHOPAPP! 🎉\n\n" +
                        "Xin chào %s,\n\n" +
                        "Cảm ơn bạn đã đăng ký tài khoản tại ShopApp!\n\n" +
                        "🔐 MÃ OTP XÁC THỰC: %06d\n\n" +
                        "⏰ Mã xác thực có hiệu lực trong %d phút.\n\n" +
                        "HƯỚNG DẪN XÁC THỰC:\n" +
                        "1. Mở ứng dụng ShopApp\n" +
                        "2. Nhập mã OTP: %06d\n" +
                        "3. Nhấn \"Xác thực\" để hoàn tất\n\n" +
                        "⚠️ LƯU Ý QUAN TRỌNG:\n" +
                        "• Không chia sẻ mã này với bất kỳ ai\n" +
                        "• Nếu không phải bạn đăng ký, vui lòng bỏ qua email này\n" +
                        "• Liên hệ hỗ trợ: support@shopapp.com hoặc 1900-xxxx\n\n" +
                        "Trân trọng,\n" +
                        "Đội ngũ ShopApp\n" +
                        "Trần Văn Duy TH28.38 - 2823156498\n\n" +
                        "📧 Vui lòng không trả lời email này!",
                username, otp, OTP_EXPIRED_MINUTES, otp
        );
    }
}
