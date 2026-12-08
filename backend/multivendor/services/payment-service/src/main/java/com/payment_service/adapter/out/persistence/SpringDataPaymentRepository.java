package com.payment_service.adapter.out.persistence;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface SpringDataPaymentRepository extends JpaRepository<PaymentEntity, UUID> {
    Optional<PaymentEntity> findByCheckoutId(UUID checkoutId);

    @Query("select p from PaymentEntity p where p.id in (select q.id from PaymentEntity q join q.attempts a where a.attemptId = :attemptId)")
    Optional<PaymentEntity> findByAttemptId(@Param("attemptId") UUID attemptId);

    @Query("select p.checkoutId from PaymentEntity p where p.status = 'PENDING' and p.expiresAt <= :now order by p.expiresAt")
    List<UUID> findOverdue(@Param("now") Instant now, Pageable page);
}
