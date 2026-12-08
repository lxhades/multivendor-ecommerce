package com.order_service.adapter.out.persistence.jpa;

import com.order_service.adapter.out.persistence.entity.CheckoutJpaEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringCheckoutJpaRepository extends JpaRepository<CheckoutJpaEntity, UUID> {
    List<CheckoutJpaEntity> findByStatusInAndExpiresAtLessThanEqualOrderByExpiresAtAsc(
            Collection<String> statuses, Instant now, Pageable pageable);

    Optional<CheckoutJpaEntity> findByBuyerIdAndIdempotencyKey(UUID buyerId, String idempotencyKey);
}
