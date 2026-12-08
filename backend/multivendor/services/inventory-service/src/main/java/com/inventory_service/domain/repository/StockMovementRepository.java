package com.inventory_service.domain.repository;

import com.inventory_service.domain.model.entity.StockMovement;

public interface StockMovementRepository {

    StockMovement save(StockMovement movement);
}
