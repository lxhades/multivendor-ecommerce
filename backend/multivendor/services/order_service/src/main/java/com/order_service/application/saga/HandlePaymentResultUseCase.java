package com.order_service.application.saga;

import com.order_service.application.checkout.port.OutboxPort;
import com.order_service.application.event.RefundRequested;
import com.order_service.application.saga.port.InboxPort;
import com.order_service.domain.model.aggregate.Checkout;
import com.order_service.domain.model.aggregate.Order;
import com.order_service.domain.model.enums.CheckoutStatus;
import com.order_service.domain.model.enums.PaymentStatus;
import com.order_service.domain.repository.CheckoutRepository;
import com.order_service.domain.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Nhận kết quả từ payment-service. */
@Service
public class HandlePaymentResultUseCase {
    private static final String CONSUMER_NAME = "order-payment-result-consumer";

    private final InboxPort inbox;
    private final CheckoutRepository checkouts;
    private final OrderRepository orders;
    private final OutboxPort outbox;
    private final Clock clock;

    public HandlePaymentResultUseCase(InboxPort inbox, CheckoutRepository checkouts, OrderRepository orders,
                                      OutboxPort outbox, Clock clock) {
        this.inbox = inbox;
        this.checkouts = checkouts;
        this.orders = orders;
        this.outbox = outbox;
        this.clock = clock;
    }

    @Transactional
    public void paymentSucceeded(UUID eventId, UUID checkoutId) {
        if (!inbox.tryClaim(CONSUMER_NAME, eventId, "PaymentSucceeded")) {
            return;
        }
        Checkout checkout = checkouts.findById(checkoutId)
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy phiên thanh toán: " + checkoutId));
        List<Order> checkoutOrders = orders.findByCheckoutId(checkoutId);
        Instant now = clock.instant();
        if (checkout.getStatus() == CheckoutStatus.AWAITING_PAYMENT) {
            checkoutOrders.forEach(order -> order.markPaid(now));
            orders.saveAll(checkoutOrders);
            checkout.completePayment(now);
            checkouts.save(checkout);
        } else if (checkout.getStatus() == CheckoutStatus.EXPIRED) {
            // Đơn đã hủy và hàng đã nhả trước khi tiền về: hoàn từng đơn.
            for (Order order : checkoutOrders) {
                if (order.getPaymentStatus() != PaymentStatus.UNPAID) {
                    continue;
                }
                order.refundLatePayment(now);
                outbox.saveRefundRequested(new RefundRequested(UUID.randomUUID(), RefundRequested.EVENT_TYPE,
                        checkoutId, order.getId(), order.getTotalAmount(), "Thanh toán sau khi đơn hết hạn"));
            }
            orders.saveAll(checkoutOrders);
        } else if (checkout.getStatus() != CheckoutStatus.COMPLETED) {
            throw new IllegalStateException("Phiên thanh toán không chờ thanh toán: " + checkout.getStatus());
        }
    }

    @Transactional
    public void paymentRefunded(UUID eventId, UUID orderId) {
        if (!inbox.tryClaim(CONSUMER_NAME, eventId, "PaymentRefunded")) {
            return;
        }
        Order order = orders.findById(orderId)
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy đơn hàng: " + orderId));
        order.markRefunded(clock.instant());
        orders.save(order);
    }
}
