package com.payment_service.application.usecase;

import com.common.exception.DomainException;
import com.common.exception.ErrorCode;
import com.payment_service.application.port.PaymentEventPort;
import com.payment_service.application.port.PaymentGateway;
import com.payment_service.domain.model.Payment;
import com.payment_service.domain.model.PaymentProvider;
import com.payment_service.domain.model.Refund;
import com.payment_service.domain.repository.PaymentRepository;
import com.payment_service.domain.repository.RefundRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Nhận kết quả từ cổng thanh toán. An toàn khi cổng gọi lặp. */
@Service
public class HandleProviderCallbackUseCase {
    private final PaymentRepository payments;
    private final RefundRepository refunds;
    private final PaymentEventPort events;
    private final List<PaymentGateway> gateways;
    private final Clock clock;

    public HandleProviderCallbackUseCase(PaymentRepository payments, RefundRepository refunds, PaymentEventPort events,
                                         List<PaymentGateway> gateways, Clock clock) {
        this.payments = payments;
        this.refunds = refunds;
        this.events = events;
        this.gateways = gateways;
        this.clock = clock;
    }

    @Transactional
    public UUID execute(PaymentProvider provider, Map<String, String> parameters) {
        PaymentGateway.Result result = gateways.stream().filter(item -> item.provider() == provider).findFirst()
                .orElseThrow(() -> new DomainException(ErrorCode.PAYMENT_METHOD_UNSUPPORTED))
                .verify(parameters);
        Payment payment = payments.findByAttemptId(result.attemptId())
                .filter(item -> item.provider() == provider)
                .orElseThrow(() -> new DomainException(ErrorCode.PAYMENT_NOT_FOUND));
        Instant now = clock.instant();
        Payment.Outcome outcome = payment.complete(result.attemptId(), result.success(), result.providerReference(),
                result.amount(), now);
        if (outcome == Payment.Outcome.DUPLICATE) {
            return payment.checkoutId();
        }
        payments.save(payment);
        if (outcome == Payment.Outcome.SUCCEEDED) {
            events.paymentSucceeded(payment.checkoutId(), payment.amount());
        } else if (outcome == Payment.Outcome.REFUND_REQUIRED) {
            refunds.save(Refund.request(UUID.randomUUID(), payment.id(), payment.checkoutId(), null, payment.buyerId(),
                    "attempt-" + result.attemptId(), payment.amount(), "Thu tiền khi giao dịch không còn hiệu lực", now));
        }
        return payment.checkoutId();
    }
}
