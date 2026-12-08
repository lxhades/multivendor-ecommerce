package com.order_service.adapter.out.persistence.adapter;

import com.order_service.adapter.out.persistence.entity.MonthlySettlementEntity;
import com.order_service.adapter.out.persistence.entity.SettlementItemEntity;
import com.order_service.adapter.out.persistence.jpa.SpringMonthlySettlementJpaRepository;
import com.order_service.adapter.out.persistence.jpa.SpringSettlementItemJpaRepository;
import com.order_service.domain.model.aggregate.MonthlySettlement;
import com.order_service.domain.model.entity.SettlementItem;
import com.order_service.domain.model.vo.PayeeSnapshot;
import com.order_service.domain.repository.MonthlySettlementRepository;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Repository
public class MonthlySettlementPersistenceAdapter implements MonthlySettlementRepository {

    private final SpringMonthlySettlementJpaRepository settlements;
    private final SpringSettlementItemJpaRepository items;

    public MonthlySettlementPersistenceAdapter(SpringMonthlySettlementJpaRepository settlements,
                                               SpringSettlementItemJpaRepository items) {
        this.settlements = settlements;
        this.items = items;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MonthlySettlement> findById(UUID id) {
        return settlements.findById(id).map(MonthlySettlementPersistenceAdapter::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByShopIdAndPeriod(UUID shopId, YearMonth period) {
        return settlements.existsByShopIdAndPeriod(shopId, period.toString());
    }

    @Override
    @Transactional
    public MonthlySettlement create(MonthlySettlement s, List<SettlementItem> lines) {
        MonthlySettlementEntity e = new MonthlySettlementEntity();
        e.setId(s.getId());
        e.setShopId(s.getShopId());
        e.setPeriod(s.getPeriod().toString());
        e.setOrderCount(s.getOrderCount());
        e.setGrossAmount(s.getGrossAmount());
        e.setCommissionBps(s.getCommissionBps());
        e.setCommissionAmount(s.getCommissionAmount());
        e.setNetAmount(s.getNetAmount());
        e.setCreatedAt(s.getCreatedAt());
        copyMutable(s, e);
        MonthlySettlementEntity saved = settlements.saveAndFlush(e);

        items.saveAll(lines.stream().map(line -> {
            SettlementItemEntity item = new SettlementItemEntity();
            item.setId(UUID.randomUUID());
            item.setSettlementId(s.getId());
            item.setOrderId(line.orderId());
            item.setAmount(line.amount());
            item.setDeliveredAt(line.deliveredAt());
            return item;
        }).toList());
        items.flush();
        return toDomain(saved);
    }

    @Override
    @Transactional
    public MonthlySettlement save(MonthlySettlement s) {
        MonthlySettlementEntity e = settlements.findById(s.getId()).orElseThrow(
                () -> new ObjectOptimisticLockingFailureException(MonthlySettlementEntity.class, s.getId()));
        if (!Objects.equals(e.getVersion(), s.getVersion())) {
            throw new ObjectOptimisticLockingFailureException(MonthlySettlementEntity.class, s.getId());
        }
        copyMutable(s, e);
        return toDomain(settlements.saveAndFlush(e));
    }

    private static void copyMutable(MonthlySettlement s, MonthlySettlementEntity e) {
        e.setStatus(s.getStatus());
        PayeeSnapshot p = s.getPayee();
        e.setSellerId(p == null ? null : p.sellerId());
        e.setShopName(p == null ? null : p.shopName());
        e.setBankName(p == null ? null : p.bankName());
        e.setBankAccountNumber(p == null ? null : p.bankAccountNumber());
        e.setBankAccountName(p == null ? null : p.bankAccountName());
        e.setHoldReason(s.getHoldReason());
        e.setReviewedBy(s.getReviewedBy());
        e.setReviewedAt(s.getReviewedAt());
        e.setTransferReference(s.getTransferReference());
        e.setPaidBy(s.getPaidBy());
        e.setPaidAt(s.getPaidAt());
        e.setUpdatedAt(s.getUpdatedAt());
    }

    private static MonthlySettlement toDomain(MonthlySettlementEntity e) {
        PayeeSnapshot payee = e.getSellerId() == null ? null : new PayeeSnapshot(
                e.getSellerId(), e.getShopName(), e.getBankName(), e.getBankAccountNumber(), e.getBankAccountName());
        return MonthlySettlement.restore(e.getId(), e.getShopId(), YearMonth.parse(e.getPeriod()),
                e.getOrderCount(), e.getGrossAmount(), e.getCommissionBps(), e.getCommissionAmount(),
                e.getNetAmount(), e.getStatus(), payee, e.getHoldReason(), e.getReviewedBy(), e.getReviewedAt(),
                e.getTransferReference(), e.getPaidBy(), e.getPaidAt(), e.getCreatedAt(), e.getUpdatedAt(),
                e.getVersion());
    }
}
