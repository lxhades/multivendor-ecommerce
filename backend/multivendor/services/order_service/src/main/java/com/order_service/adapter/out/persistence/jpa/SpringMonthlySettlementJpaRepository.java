package com.order_service.adapter.out.persistence.jpa;

import com.order_service.adapter.out.persistence.entity.MonthlySettlementEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SpringMonthlySettlementJpaRepository extends JpaRepository<MonthlySettlementEntity, UUID> {

    boolean existsByShopIdAndPeriod(UUID shopId, String period);
}
