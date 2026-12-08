package com.payment_service.application.usecase;

import com.common.exception.DomainException;
import com.common.exception.ErrorCode;
import com.payment_service.application.port.PaymentEventPort;
import com.payment_service.domain.model.Refund;
import com.payment_service.domain.model.RefundStatus;
import com.payment_service.domain.repository.RefundRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

@Service
public class AdminRefundUseCase {
    private final RefundRepository refunds;
    private final PaymentEventPort events;
    private final Clock clock;

    public AdminRefundUseCase(RefundRepository refunds, PaymentEventPort events, Clock clock) {
        this.refunds = refunds;
        this.events = events;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<RefundView> list(RefundStatus status) {
        return refunds.findByStatus(status, 200).stream().map(RefundView::from).toList();
    }

    @Transactional
    public RefundView complete(UUID adminId, UUID refundId, String transferReference) {
        Refund refund = refunds.findById(refundId)
                .orElseThrow(() -> new DomainException(ErrorCode.REFUND_NOT_FOUND));
        refund.complete(adminId, transferReference, clock.instant());
        Refund saved = refunds.save(refund);
        if (saved.orderId() != null) {
            events.paymentRefunded(saved.checkoutId(), saved.orderId(), saved.amount());
        }
        return RefundView.from(saved);
    }
}
