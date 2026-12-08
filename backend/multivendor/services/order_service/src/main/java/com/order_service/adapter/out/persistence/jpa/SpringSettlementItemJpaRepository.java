package com.order_service.adapter.out.persistence.jpa;

import com.order_service.adapter.out.persistence.entity.SettlementItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SpringSettlementItemJpaRepository extends JpaRepository<SettlementItemEntity, UUID> {
}
