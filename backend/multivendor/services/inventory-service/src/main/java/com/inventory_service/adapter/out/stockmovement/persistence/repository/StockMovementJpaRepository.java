package com.inventory_service.adapter.out.stockmovement.persistence.repository;

import com.inventory_service.adapter.out.stockmovement.persistence.entity.StockMovementJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface StockMovementJpaRepository
        extends JpaRepository<StockMovementJpaEntity, UUID>, JpaSpecificationExecutor<StockMovementJpaEntity> {
}
