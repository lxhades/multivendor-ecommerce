package com.payment_service.application.usecase;

import com.common.exception.DomainException;
import com.common.exception.ErrorCode;
import com.payment_service.application.port.PaymentGateway;
import com.payment_service.domain.model.Payment;
import com.payment_service.domain.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

/** Người mua xem giao dịch của mình và lấy đường dẫn thanh toán. */
@Service
public class BuyerPaymentUseCase {
    private final PaymentRepository payments;
    private final List<PaymentGateway> gateways;
    private final Clock clock;

    public BuyerPaymentUseCase(PaymentRepository payments, List<PaymentGateway> gateways, Clock clock) {
        this.payments = payments;
        this.gateways = gateways;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public PaymentView get(UUID buyerId, UUID checkoutId) {
        return PaymentView.from(owned(buyerId, checkoutId));
    }

    @Transactional
    public String start(UUID buyerId, UUID checkoutId) {
        Payment payment = owned(buyerId, checkoutId);
        PaymentGateway gateway = gateways.stream().filter(item -> item.provider() == payment.provider()).findFirst()
                .orElseThrow(() -> new DomainException(ErrorCode.PAYMENT_METHOD_UNSUPPORTED));
        UUID attemptId = payment.startAttempt(UUID.randomUUID(), clock.instant()).id();
        payments.save(payment);
        return gateway.paymentUrl(attemptId, payment.amount(), payment.expiresAt());
    }

    private Payment owned(UUID buyerId, UUID checkoutId) {
        // Không phân biệt "không có" và "của người khác" để không lộ mã checkout.
        return payments.findByCheckoutId(checkoutId).filter(payment -> payment.buyerId().equals(buyerId))
                .orElseThrow(() -> new DomainException(ErrorCode.PAYMENT_NOT_FOUND));
    }
}
