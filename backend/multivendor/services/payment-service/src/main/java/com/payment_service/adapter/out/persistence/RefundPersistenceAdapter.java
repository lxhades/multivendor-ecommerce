package com.payment_service.adapter.out.persistence;

import com.payment_service.domain.model.Refund;
import com.payment_service.domain.model.RefundStatus;
import com.payment_service.domain.repository.RefundRepository;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Repository
class RefundPersistenceAdapter implements RefundRepository {
    private final SpringDataRefundRepository repository;

    RefundPersistenceAdapter(SpringDataRefundRepository repository) {
        this.repository = repository;
    }

    @Override
    public Refund save(Refund refund) {
        RefundEntity entity = repository.findById(refund.id()).orElseGet(RefundEntity::new);
        if (entity.version != null && !Objects.equals(entity.version, refund.version())) {
            throw new OptimisticLockingFailureException("Yêu cầu hoàn tiền đã được cập nhật");
        }
        entity.id = refund.id();
        entity.paymentId = refund.paymentId();
        entity.checkoutId = refund.checkoutId();
        entity.orderId = refund.orderId();
        entity.buyerId = refund.buyerId();
        entity.sourceKey = refund.sourceKey();
        entity.amount = refund.amount();
        entity.reason = refund.reason();
        entity.status = refund.status().name();
        entity.transferReference = refund.transferReference();
        entity.completedBy = refund.completedBy();
        entity.createdAt = refund.createdAt();
        entity.completedAt = refund.completedAt();
        return toDomain(repository.saveAndFlush(entity));
    }

    @Override
    public Optional<Refund> findById(UUID id) {
        return repository.findById(id).map(RefundPersistenceAdapter::toDomain);
    }

    @Override
    public Optional<Refund> findBySourceKey(String sourceKey) {
        return repository.findBySourceKey(sourceKey).map(RefundPersistenceAdapter::toDomain);
    }

    @Override
    public List<Refund> findByPaymentId(UUID paymentId) {
        return repository.findByPaymentId(paymentId).stream().map(RefundPersistenceAdapter::toDomain).toList();
    }

    @Override
    public List<Refund> findByStatus(RefundStatus status, int limit) {
        return repository.findByStatusOrderByCreatedAtDesc(status.name(), PageRequest.of(0, limit)).stream()
                .map(RefundPersistenceAdapter::toDomain).toList();
    }

    private static Refund toDomain(RefundEntity e) {
        return Refund.restore(e.id, e.paymentId, e.checkoutId, e.orderId, e.buyerId, e.sourceKey, e.amount, e.reason,
                RefundStatus.valueOf(e.status), e.transferReference, e.completedBy, e.createdAt, e.completedAt, e.version);
    }
}
