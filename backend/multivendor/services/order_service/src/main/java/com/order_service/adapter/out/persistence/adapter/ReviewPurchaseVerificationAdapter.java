package com.order_service.adapter.out.persistence.adapter;

import com.order_service.adapter.out.persistence.jpa.SpringOrderJpaRepository;
import com.order_service.application.review.port.PurchaseVerificationPort;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ReviewPurchaseVerificationAdapter implements PurchaseVerificationPort {
    private final SpringOrderJpaRepository orders;

    public ReviewPurchaseVerificationAdapter(SpringOrderJpaRepository orders) {
        this.orders = orders;
    }

    @Override
    public boolean hasDeliveredProduct(UUID orderId, UUID buyerId, UUID productId) {
        return orders.hasDeliveredProduct(orderId, buyerId, productId);
    }
}
