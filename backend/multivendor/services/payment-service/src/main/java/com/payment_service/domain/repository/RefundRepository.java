package com.payment_service.domain.repository;

import com.payment_service.domain.model.Refund;
import com.payment_service.domain.model.RefundStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RefundRepository {
    Refund save(Refund refund);
    Optional<Refund> findById(UUID id);
    Optional<Refund> findBySourceKey(String sourceKey);
    List<Refund> findByPaymentId(UUID paymentId);
    List<Refund> findByStatus(RefundStatus status, int limit);
}
