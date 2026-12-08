package com.order_service.adapter.out.persistence.adapter;

import com.order_service.domain.exception.DuplicateCheckoutException;
import org.springframework.dao.DataIntegrityViolationException;
import com.order_service.adapter.out.persistence.jpa.SpringCheckoutJpaRepository;
import com.order_service.adapter.out.persistence.mapper.CheckoutJpaMapper;
import com.order_service.domain.model.aggregate.Checkout;
import com.order_service.domain.repository.CheckoutRepository;
import com.order_service.domain.model.enums.CheckoutStatus;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class CheckoutPersistenceAdapter implements CheckoutRepository {

    private final SpringCheckoutJpaRepository jpa;

    public CheckoutPersistenceAdapter(SpringCheckoutJpaRepository jpa) {
        this.jpa = jpa;
    }

    public Checkout save(Checkout c) {
        try {
            // Phiên mới flush ngay để lỗi trùng khóa nổi lên ở đây, không phải lúc commit.
            var entity = CheckoutJpaMapper.toJpa(c);
            return CheckoutJpaMapper.toDomain(c.getVersion() == null ? jpa.saveAndFlush(entity) : jpa.save(entity));
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateCheckoutException(ex);
        }
    }

    public Optional<Checkout> findById(UUID id) {
        return jpa.findById(id)
                .map(CheckoutJpaMapper::toDomain);
    }

    @Override
    public List<Checkout> findExpiredInProgress(Instant now, int limit) {
        return jpa.findByStatusInAndExpiresAtLessThanEqualOrderByExpiresAtAsc(
                        List.of(CheckoutStatus.PENDING.name(), CheckoutStatus.PROCESSING.name(),
                                CheckoutStatus.AWAITING_PAYMENT.name()),
                        now, PageRequest.of(0, limit))
                .stream()
                .map(CheckoutJpaMapper::toDomain)
                .toList();
    }

    public Optional<Checkout> findByBuyerIdAndIdempotencyKey(UUID buyer, String key) {
        return jpa.findByBuyerIdAndIdempotencyKey(buyer, key)
                .map(CheckoutJpaMapper::toDomain);
    }
}