package com.order_service.application.review.port;

import java.util.UUID;

public interface PurchaseVerificationPort {
    /** Đơn của buyer đã ở trạng thái DELIVERED và có chứa sản phẩm này. */
    boolean hasDeliveredProduct(UUID orderId, UUID buyerId, UUID productId);
}
