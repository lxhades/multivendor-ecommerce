package com.auth_service.infrastructure.notification;

import com.auth_service.application.port.out.NotificationSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class EmailNotificationSender implements NotificationSender {

    private final JavaMailSender mailSender;

    public EmailNotificationSender(
            JavaMailSender mailSender
    ) {
        this.mailSender = mailSender;
    }

    @Override
    public void send(
            String destination,
            String message
    ) {
        SimpleMailMessage mail = new SimpleMailMessage();

        mail.setTo(destination);
        mail.setSubject("Your new password");
        mail.setText(
                "Your new password is: " + message
        );

        mailSender.send(mail);
    }

    @Override
    public void sendEmailVerificationCode(
            String destination,
            String code
    ) {
        SimpleMailMessage mail = new SimpleMailMessage();

        mail.setTo(destination);
        mail.setSubject("Mã xác thực email");
        mail.setText(
                "Mã xác thực email của bạn là: " + code
                        + "\nMã có hiệu lực trong vài phút, vui lòng không chia sẻ cho người khác."
        );

        mailSender.send(mail);
    }

    @Override
    public void sendMonthlySettlementPaid(String destination, SettlementPaidNotice n) {
        SimpleMailMessage mail = new SimpleMailMessage();

        mail.setTo(destination);
        mail.setSubject("Đã chi trả doanh thu tháng " + n.period() + " - " + n.shopName());
        mail.setText(
                "Xin chào,\n\nNền tảng đã chuyển khoản doanh thu tháng " + n.period()
                        + " của cửa hàng " + n.shopName() + ".\n\n"
                        + "- Số đơn hoàn tất: " + n.orderCount() + "\n"
                        + "- Doanh thu: " + vnd(n.grossAmount()) + "\n"
                        + "- Hoa hồng nền tảng: " + vnd(n.commissionAmount()) + "\n"
                        + "- Thực nhận: " + vnd(n.netAmount()) + "\n"
                        + "- Mã giao dịch: " + n.transferReference() + "\n\n"
                        + "Bạn có thể xem chi tiết trong mục lịch sử thanh toán của cửa hàng."
        );

        mailSender.send(mail);
    }

    private static String vnd(long amount) {
        return java.text.NumberFormat.getIntegerInstance(java.util.Locale.GERMANY).format(amount) + " đ";
    }
}
