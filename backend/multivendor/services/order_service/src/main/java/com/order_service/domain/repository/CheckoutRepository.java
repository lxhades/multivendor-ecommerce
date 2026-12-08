
package com.order_service.domain.repository;

import com.order_service.domain.model.aggregate.Checkout;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CheckoutRepository {

    Checkout save(Checkout checkout);

    Optional<Checkout> findById(UUID checkoutId);

    /** Checkout còn PENDING/PROCESSING nhưng đã quá hạn (expiresAt <= now), cũ nhất trước, tối đa limit. */
    List<Checkout> findExpiredInProgress(Instant now, int limit);

    Optional<Checkout> findByBuyerIdAndIdempotencyKey(
            UUID buyerId,
            String idempotencyKey
    );
}
