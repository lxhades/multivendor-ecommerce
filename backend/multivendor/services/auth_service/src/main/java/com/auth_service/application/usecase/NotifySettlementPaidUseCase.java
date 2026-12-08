package com.auth_service.application.usecase;

import com.auth_service.application.port.out.InboxPort;
import com.auth_service.application.port.out.NotificationSender;
import com.auth_service.application.port.out.NotificationSender.SettlementPaidNotice;
import com.auth_service.application.port.out.UserRepository;
import com.auth_service.domain.model.vo.UserId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Gửi email báo seller đã được chi trả doanh thu tháng.
 * Inbox và gửi mail cùng một transaction: gửi mail lỗi thì claim bị rollback và Kafka thử lại.
 */
@Service
public class NotifySettlementPaidUseCase {

    public static final String CONSUMER_NAME = "auth-settlement-paid-consumer";
    private static final Logger log = LoggerFactory.getLogger(NotifySettlementPaidUseCase.class);

    private final InboxPort inbox;
    private final UserRepository users;
    private final NotificationSender sender;

    public NotifySettlementPaidUseCase(InboxPort inbox, UserRepository users, NotificationSender sender) {
        this.inbox = inbox;
        this.users = users;
        this.sender = sender;
    }

    public record Command(
            UUID eventId, String eventType, UUID sellerId, String shopName, String period,
            int orderCount, long grossAmount, long commissionAmount, long netAmount,
            String transferReference, Instant paidAt) {
    }

    @Transactional
    public void execute(Command c) {
        if (!inbox.tryClaim(CONSUMER_NAME, c.eventId(), c.eventType())) {
            log.info("Bỏ qua event đã xử lý: eventId={}", c.eventId());
            return;
        }
        var user = users.findById(UserId.of(c.sellerId())).orElse(null);
        if (user == null) {
            // Thử lại cũng vô ích: tài khoản không còn tồn tại.
            log.warn("Không tìm thấy seller {} để báo chi trả kỳ {}", c.sellerId(), c.period());
            return;
        }
        sender.sendMonthlySettlementPaid(user.getEmail().getValue(), new SettlementPaidNotice(
                c.shopName(), c.period(), c.orderCount(), c.grossAmount(), c.commissionAmount(),
                c.netAmount(), c.transferReference(), c.paidAt()));
    }
}
