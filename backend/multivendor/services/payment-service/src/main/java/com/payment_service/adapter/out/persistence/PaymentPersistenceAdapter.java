package com.payment_service.adapter.out.persistence;

import com.payment_service.domain.model.Payment;
import com.payment_service.domain.model.PaymentAttempt;
import com.payment_service.domain.model.PaymentProvider;
import com.payment_service.domain.model.PaymentStatus;
import com.payment_service.domain.repository.PaymentRepository;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Repository
class PaymentPersistenceAdapter implements PaymentRepository {
    private final SpringDataPaymentRepository repository;

    PaymentPersistenceAdapter(SpringDataPaymentRepository repository) {
        this.repository = repository;
    }

    @Override
    public Payment save(Payment payment) {
        PaymentEntity entity = repository.findById(payment.id()).orElseGet(PaymentEntity::new);
        // Bản ghi đã đổi kể từ lúc nạp: không ghi đè.
        if (entity.version != null && !Objects.equals(entity.version, payment.version())) {
            throw new OptimisticLockingFailureException("Giao dịch đã được cập nhật");
        }
        entity.id = payment.id();
        entity.checkoutId = payment.checkoutId();
        entity.buyerId = payment.buyerId();
        entity.amount = payment.amount();
        entity.provider = payment.provider().name();
        entity.status = payment.status().name();
        entity.expiresAt = payment.expiresAt();
        entity.paidAt = payment.paidAt();
        entity.createdAt = payment.createdAt();
        entity.updatedAt = payment.updatedAt();
        entity.attempts.clear();
        payment.attempts().forEach(attempt -> {
            AttemptEmbeddable row = new AttemptEmbeddable();
            row.attemptId = attempt.id();
            row.status = attempt.status().name();
            row.providerReference = attempt.providerReference();
            row.createdAt = attempt.createdAt();
            row.completedAt = attempt.completedAt();
            entity.attempts.add(row);
        });
        return toDomain(repository.saveAndFlush(entity));
    }

    @Override
    public Optional<Payment> findByCheckoutId(UUID checkoutId) {
        return repository.findByCheckoutId(checkoutId).map(PaymentPersistenceAdapter::toDomain);
    }

    @Override
    public Optional<Payment> findByAttemptId(UUID attemptId) {
        return repository.findByAttemptId(attemptId).map(PaymentPersistenceAdapter::toDomain);
    }

    @Override
    public List<UUID> findOverdueCheckoutIds(Instant now, int limit) {
        return repository.findOverdue(now, PageRequest.of(0, limit));
    }

    private static Payment toDomain(PaymentEntity entity) {
        return Payment.restore(entity.id, entity.checkoutId, entity.buyerId, entity.amount,
                PaymentProvider.valueOf(entity.provider), PaymentStatus.valueOf(entity.status), entity.expiresAt,
                entity.paidAt, entity.createdAt, entity.updatedAt,
                entity.attempts.stream().map(row -> new PaymentAttempt(row.attemptId,
                        PaymentAttempt.Status.valueOf(row.status), row.providerReference, row.createdAt,
                        row.completedAt)).toList(),
                entity.version);
    }
}
