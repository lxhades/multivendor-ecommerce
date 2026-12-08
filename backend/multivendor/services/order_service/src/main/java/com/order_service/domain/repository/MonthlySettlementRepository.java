package com.order_service.domain.repository;

import com.order_service.domain.model.aggregate.MonthlySettlement;
import com.order_service.domain.model.entity.SettlementItem;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MonthlySettlementRepository {

    Optional<MonthlySettlement> findById(UUID id);

    boolean existsByShopIdAndPeriod(UUID shopId, YearMonth period);

    /** Lưu bảng mới cùng các dòng đơn trong một transaction. */
    MonthlySettlement create(MonthlySettlement settlement, List<SettlementItem> items);

    /** Cập nhật trạng thái; không đụng tới danh sách đơn. */
    MonthlySettlement save(MonthlySettlement settlement);
}
