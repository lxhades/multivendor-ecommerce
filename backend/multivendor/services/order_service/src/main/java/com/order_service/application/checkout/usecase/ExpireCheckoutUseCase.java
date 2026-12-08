package com.order_service.application.checkout.usecase;

import com.order_service.application.checkout.dto.CheckoutResult;
import com.order_service.application.checkout.port.OutboxPort;
import com.order_service.application.event.InventoryReleaseRequested;
import com.order_service.domain.model.aggregate.Checkout;
import com.order_service.domain.model.aggregate.Order;
import com.order_service.domain.model.enums.CheckoutStatus;
import com.order_service.domain.repository.CheckoutRepository;
import com.order_service.domain.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Hết hạn một checkout: hủy mọi đơn thuộc checkout và yêu cầu inventory nhả hàng đã giữ.
 * Idempotent: gọi lại trên checkout đã EXPIRED chỉ trả về kết quả hiện tại.
 */
@Service
public class ExpireCheckoutUseCase {
    private final CheckoutRepository checkouts;
    private final OrderRepository orders;
    private final OutboxPort outbox;
    private final Clock clock;

    public ExpireCheckoutUseCase(CheckoutRepository checkouts, OrderRepository orders,
                                 OutboxPort outbox, Clock clock) {
        this.checkouts = checkouts;
        this.orders = orders;
        this.outbox = outbox;
        this.clock = clock;
    }

    @Transactional
    public CheckoutResult execute(UUID checkoutId) {
        Objects.requireNonNull(checkoutId, "Mã phiên thanh toán không được để trống");
        Checkout checkout = checkouts.findById(checkoutId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy phiên thanh toán"));

        if (checkout.getStatus() == CheckoutStatus.EXPIRED) {
            return CheckoutResult.from(checkout);
        }

        Instant now = clock.instant();
        checkout.expire(now);

        List<Order> checkoutOrders = orders.findByCheckoutId(checkoutId);
        for (Order order : checkoutOrders) {
            order.cancel(now);
        }
        orders.saveAll(checkoutOrders);

        // Mỗi đơn một yêu cầu nhả hàng (inventory nhả theo orderId).
        for (Order order : checkoutOrders) {
            outbox.saveInventoryReleaseRequested(new InventoryReleaseRequested(
                    UUID.randomUUID(), InventoryReleaseRequested.EVENT_TYPE, order.getId()));
        }

        return CheckoutResult.from(checkouts.save(checkout));
    }
}
