package com.order_service.application.saga;

import com.order_service.application.event.PaymentRequested;

import com.order_service.application.checkout.port.OutboxPort;
import com.order_service.application.event.InventoryReleaseRequested;
import com.order_service.application.saga.command.HandleInventoryResultCommand;
import com.order_service.application.saga.port.InboxPort;
import com.order_service.domain.model.aggregate.Checkout;
import com.order_service.domain.model.aggregate.Order;
import com.order_service.domain.model.enums.CheckoutStatus;
import com.order_service.domain.model.enums.PaymentMethod;
import com.order_service.domain.repository.CheckoutRepository;
import com.order_service.domain.repository.OrderRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class HandleInventoryResultUseCase {

    private static final String CONSUMER_NAME =
            "order-inventory-result-consumer";

    private final InboxPort inboxPort;
    private final CheckoutRepository checkoutRepository;
    private final OrderRepository orderRepository;
    private final OutboxPort outboxPort;
    private final Clock clock;

    public HandleInventoryResultUseCase(
            InboxPort inboxPort,
            CheckoutRepository checkoutRepository,
            OrderRepository orderRepository,
            OutboxPort outboxPort,
            Clock clock
    ) {
        this.inboxPort = Objects.requireNonNull(inboxPort);
        this.checkoutRepository =
                Objects.requireNonNull(checkoutRepository);
        this.orderRepository =
                Objects.requireNonNull(orderRepository);
        this.outboxPort = Objects.requireNonNull(outboxPort);
        this.clock = Objects.requireNonNull(clock);
    }

    @Transactional
    public void execute(HandleInventoryResultCommand command) {

        Objects.requireNonNull(command);

        // 1. Inbox Idempotency
        boolean claimed = inboxPort.tryClaim(
                CONSUMER_NAME,
                command.eventId(),
                command.eventType()
        );

        if (!claimed) {
            return;
        }

        // 2. Load Checkout
        Checkout checkout = checkoutRepository
                .findById(command.checkoutId())
                .orElseThrow(() -> new IllegalStateException(
                        "Không tìm thấy phiên thanh toán: " + command.checkoutId()
                ));

        // 3. Load tất cả Orders thuộc Checkout
        List<Order> orders = orderRepository
                .findByCheckoutId(command.checkoutId());

        if (orders.isEmpty()) {
            throw new IllegalStateException(
                    "Không tìm thấy đơn hàng cho phiên thanh toán: "
                            + command.checkoutId()
            );
        }

        Instant now = clock.instant();

        // 4. Xử lý theo eventType
        switch (command.eventType()) {

            case "InventoryReserved" -> handleReserved(checkout, orders, now);

            case "InventoryFailed" -> handleFailed(checkout, orders, now);

            default -> throw new IllegalArgumentException(
                    "Loại sự kiện không được hỗ trợ: " + command.eventType()
            );
        }


    }

    private void handleReserved(
            Checkout checkout,
            List<Order> orders,
            Instant now
    ) {
        if (checkout.getStatus() == CheckoutStatus.EXPIRED) {
            // Inventory giữ hàng sau khi checkout đã hết hạn và các đơn đã bị hủy: phải nhả lại, nếu không hàng bị giữ mãi.
            requestReleaseForLateReservation(orders);
            return;
        }

        if (checkout.getStatus() != CheckoutStatus.PROCESSING) {
            throw new IllegalStateException(
                    "Phiên thanh toán không ở trạng thái PROCESSING: " + checkout.getStatus()
            );
        }

        if (checkout.getPaymentMethod() == PaymentMethod.COD) {

            // COD: xác nhận đơn nhưng chưa thanh toán
            for (Order order : orders) {
                order.confirmCod(now);
            }

            orderRepository.saveAll(orders);

            // Checkout hoàn tất bước đặt hàng COD
            checkout.complete(now);
            checkoutRepository.save(checkout);


        }
        else if (checkout.getPaymentMethod() == PaymentMethod.MOCK) {
            // Giữ được hàng rồi mới thu tiền. Đơn vẫn PENDING_PAYMENT đến khi payment-service báo thành công.
            checkout.awaitPayment(now);
            checkoutRepository.save(checkout);
            outboxPort.savePaymentRequested(new PaymentRequested(
                    UUID.randomUUID(), PaymentRequested.EVENT_TYPE, checkout.getId(), checkout.getBuyerId(),
                    orders.stream().mapToLong(Order::getTotalAmount).sum(),
                    checkout.getPaymentMethod().name(), checkout.getExpiresAt().toString()));
        }
        else {
            throw new IllegalStateException(
                    "Phương thức thanh toán không được hỗ trợ: "
                            + checkout.getPaymentMethod()
            );
        }
    }

    private void handleFailed(
            Checkout checkout,
            List<Order> orders,
            Instant now
    ) {
        if (checkout.getStatus() == CheckoutStatus.EXPIRED) {
            // Checkout đã hết hạn và đơn đã bị hủy; inventory báo thiếu hàng nên không có gì cần nhả.
            return;
        }

        if (checkout.getStatus() != CheckoutStatus.PROCESSING) {
            throw new IllegalStateException(
                    "Phiên thanh toán không ở trạng thái PROCESSING: " + checkout.getStatus()
            );
        }

        // Hủy tất cả Order thuộc Checkout
        for (Order order : orders) {
            order.cancel(now);
        }

        orderRepository.saveAll(orders);

        // Đánh dấu Checkout thất bại
        checkout.fail(now);
        checkoutRepository.save(checkout);
    }

    private void requestReleaseForLateReservation(List<Order> orders) {
        for (Order order : orders) {
            outboxPort.saveInventoryReleaseRequested(new InventoryReleaseRequested(
                    UUID.randomUUID(), InventoryReleaseRequested.EVENT_TYPE, order.getId()));
        }
    }
}
