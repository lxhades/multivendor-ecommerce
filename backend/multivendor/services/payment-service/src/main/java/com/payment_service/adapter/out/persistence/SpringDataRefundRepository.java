package com.payment_service.adapter.out.persistence;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface SpringDataRefundRepository extends JpaRepository<RefundEntity, UUID> {
    Optional<RefundEntity> findBySourceKey(String sourceKey);
    List<RefundEntity> findByPaymentId(UUID paymentId);
    List<RefundEntity> findByStatusOrderByCreatedAtDesc(String status, Pageable page);
}
