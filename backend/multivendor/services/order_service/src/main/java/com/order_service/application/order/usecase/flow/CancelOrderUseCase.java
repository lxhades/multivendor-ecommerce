package com.order_service.application.order.usecase.flow;

import com.order_service.application.event.RefundRequested;
import com.order_service.application.order.OrderRole;
import com.common.exception.DomainException;
import com.common.exception.ErrorCode;
import com.order_service.application.checkout.port.OutboxPort;
import com.order_service.application.event.InventoryReleaseRequested;
import com.order_service.application.checkout.port.ShopOwnershipPort;
import com.order_service.application.order.dto.OrderResult;

import com.order_service.domain.model.aggregate.Order;
import com.order_service.domain.model.enums.OrderStatus;
import com.order_service.domain.model.enums.PaymentMethod;
import com.order_service.domain.repository.OrderRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;

@Service
public class CancelOrderUseCase {

    private final OrderRepository orders;
    private final ShopOwnershipPort ownership;
    private final OutboxPort outbox;
    private final Clock clock;

    public CancelOrderUseCase(
            OrderRepository orders,
            ShopOwnershipPort ownership,
            OutboxPort outbox,
            Clock clock
    ) {
        this.orders = orders;
        this.ownership = ownership;
        this.outbox = outbox;
        this.clock = clock;
    }

    @Transactional
    public OrderResult execute(UUID actorId, UUID orderId, OrderRole role) {

        Order order = orders.findById(orderId)
                .orElseThrow(() ->
                        new DomainException(ErrorCode.ORDER_NOT_FOUND));

        if (role != OrderRole.ADMIN
                && !(role == OrderRole.BUYER && order.getBuyerId().equals(actorId))
                && !(role == OrderRole.SELLER && ownership.isOwner(actorId, order.getShopId()))) {
            throw new DomainException(ErrorCode.ACCESS_DENIED);
        }

        if (order.getOrderStatus() == OrderStatus.CANCELLED) {
            return OrderResult.from(order);
        }

        if (order.getOrderStatus() == OrderStatus.PENDING) {
            throw new DomainException(ErrorCode.INVALID_CANCEL_PENDING_ORDER);
        }

        if (order.getOrderStatus() != OrderStatus.CONFIRMED) {
            throw new DomainException(ErrorCode.ORDER_CANCEL_INVALID_STATUS);
        }

        // Đơn đã trả online thì hủy kèm yêu cầu hoàn tiền.
        boolean refund = order.getPaymentMethod() != PaymentMethod.COD;
        if (refund) {
            order.cancelForRefund(clock.instant());
        } else {
            order.cancel(clock.instant());
        }
        Order saved = orders.save(order);
        if (refund) {
            outbox.saveRefundRequested(new RefundRequested(UUID.randomUUID(), RefundRequested.EVENT_TYPE,
                    saved.getCheckoutId(), saved.getId(), saved.getTotalAmount(), "Hủy đơn đã thanh toán"));
        }

        outbox.saveInventoryReleaseRequested(
                new InventoryReleaseRequested(
                        UUID.randomUUID(),
                        InventoryReleaseRequested.EVENT_TYPE,
                        saved.getId()
                )
        );

        return OrderResult.from(saved);
    }
}
