package com.inventory_service.adapter.out.stockmovement.persistence;

import com.inventory_service.adapter.out.stockmovement.persistence.entity.StockMovementJpaEntity;
import com.inventory_service.adapter.out.stockmovement.persistence.repository.StockMovementJpaRepository;
import com.inventory_service.application.stockmovement.port.StockMovementQueryPort;
import com.inventory_service.domain.model.entity.StockMovement;
import com.inventory_service.domain.repository.StockMovementRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Repository
public class StockMovementPersistenceAdapter implements StockMovementRepository, StockMovementQueryPort {

    private final StockMovementJpaRepository jpa;

    public StockMovementPersistenceAdapter(StockMovementJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    @Transactional
    public StockMovement save(StockMovement m) {
        StockMovementJpaEntity e = new StockMovementJpaEntity();
        e.setId(m.getId());
        e.setInventoryId(m.getInventoryId());
        e.setVariantId(m.getVariantId());
        e.setProductId(m.getProductId());
        e.setShopId(m.getShopId());
        e.setType(m.getType());
        e.setOnHandDelta(m.getOnHandDelta());
        e.setReservedDelta(m.getReservedDelta());
        e.setOnHandAfter(m.getOnHandAfter());
        e.setReservedAfter(m.getReservedAfter());
        e.setReferenceType(m.getReferenceType());
        e.setReferenceId(m.getReferenceId());
        e.setActorId(m.getActorId());
        e.setNote(m.getNote());
        e.setCreatedAt(m.getCreatedAt());
        jpa.save(e);
        return m;
    }

    @Override
    @Transactional(readOnly = true)
    public Result search(Query q) {
        Specification<StockMovementJpaEntity> spec = (root, cq, cb) -> {
            List<Predicate> p = new ArrayList<>();
            if (q.variantId() != null) p.add(cb.equal(root.get("variantId"), q.variantId()));
            if (q.shopId() != null) p.add(cb.equal(root.get("shopId"), q.shopId()));
            if (q.type() != null) p.add(cb.equal(root.get("type"), q.type()));
            p.add(cb.greaterThanOrEqualTo(root.get("createdAt"), q.from()));
            p.add(cb.lessThan(root.get("createdAt"), q.to()));
            return cb.and(p.toArray(Predicate[]::new));
        };
        var page = jpa.findAll(spec, PageRequest.of(q.page(), q.size(), Sort.by(Sort.Direction.DESC, "seq")));
        List<Row> rows = page.getContent().stream().map(StockMovementPersistenceAdapter::toRow).toList();
        return new Result(rows, page.getTotalElements());
    }

    private static Row toRow(StockMovementJpaEntity e) {
        return new Row(e.getId(), e.getInventoryId(), e.getVariantId(), e.getProductId(), e.getShopId(),
                e.getType(), e.getOnHandDelta(), e.getReservedDelta(), e.getOnHandAfter(), e.getReservedAfter(),
                e.getReferenceType().name(), e.getReferenceId(), e.getActorId(), e.getNote(), e.getCreatedAt());
    }
}
