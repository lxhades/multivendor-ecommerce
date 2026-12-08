package com.payment_service.application.usecase;

import com.common.exception.DomainException;
import com.common.exception.ErrorCode;
import com.payment_service.application.port.InboxPort;
import com.payment_service.domain.model.Payment;
import com.payment_service.domain.model.PaymentProvider;
import com.payment_service.domain.model.PaymentStatus;
import com.payment_service.domain.model.Refund;
import com.payment_service.domain.repository.PaymentRepository;
import com.payment_service.domain.repository.RefundRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

/** Xử lý lệnh từ order_service: mở giao dịch và yêu cầu hoàn tiền. */
@Service
public class PaymentCommandUseCase {
    private static final String CONSUMER = "payment-command-consumer";

    private final InboxPort inbox;
    private final PaymentRepository payments;
    private final RefundRepository refunds;
    private final Clock clock;

    public PaymentCommandUseCase(InboxPort inbox, PaymentRepository payments, RefundRepository refunds, Clock clock) {
        this.inbox = inbox;
        this.payments = payments;
        this.refunds = refunds;
        this.clock = clock;
    }

    @Transactional
    public void open(UUID eventId, UUID checkoutId, UUID buyerId, long amount, PaymentProvider provider,
                     Instant expiresAt) {
        if (!inbox.tryClaim(CONSUMER, eventId, "PaymentRequested") || payments.findByCheckoutId(checkoutId).isPresent()) {
            return;
        }
        payments.save(Payment.open(UUID.randomUUID(), checkoutId, buyerId, amount, provider, expiresAt, clock.instant()));
    }

    @Transactional
    public void requestRefund(UUID eventId, UUID checkoutId, UUID orderId, long amount, String reason) {
        String sourceKey = "order-" + orderId;
        if (!inbox.tryClaim(CONSUMER, eventId, "RefundRequested") || refunds.findBySourceKey(sourceKey).isPresent()) {
            return;
        }
        Payment payment = payments.findByCheckoutId(checkoutId)
                .orElseThrow(() -> new DomainException(ErrorCode.PAYMENT_NOT_FOUND));
        long alreadyRequested = refunds.findByPaymentId(payment.id()).stream()
                .filter(item -> item.orderId() != null).mapToLong(Refund::amount).sum();
        if (payment.status() != PaymentStatus.SUCCEEDED || alreadyRequested + amount > payment.amount()) {
            throw new DomainException(ErrorCode.REFUND_INVALID);
        }
        refunds.save(Refund.request(UUID.randomUUID(), payment.id(), checkoutId, orderId, payment.buyerId(), sourceKey,
                amount, reason, clock.instant()));
    }
}
