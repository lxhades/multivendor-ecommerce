package com.auth_service.application.port.out;

public interface NotificationSender {

    void send(
            String destination,
            String message
    );

    void sendEmailVerificationCode(
            String destination,
            String code
    );

    void sendMonthlySettlementPaid(
            String destination,
            SettlementPaidNotice notice
    );

    /** Nội dung email báo đã chi trả doanh thu tháng; số tiền tính bằng VND. */
    record SettlementPaidNotice(
            String shopName,
            String period,
            int orderCount,
            long grossAmount,
            long commissionAmount,
            long netAmount,
            String transferReference,
            java.time.Instant paidAt
    ) {
    }
}
