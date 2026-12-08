package com.order_service.application.settlement.usecase;

import com.order_service.application.settlement.port.CommissionRatePort;
import com.order_service.application.settlement.port.SettlementSourcePort;
import com.order_service.domain.model.aggregate.MonthlySettlement;
import com.order_service.domain.model.entity.SettlementItem;
import com.order_service.domain.repository.MonthlySettlementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

/** Tạo bảng quyết toán cho một shop trong một transaction riêng, để một shop lỗi không kéo các shop khác. */
@Service
public class GenerateShopSettlementUseCase {

    private final SettlementSourcePort source;
    private final MonthlySettlementRepository settlements;
    private final CommissionRatePort commissionRate;
    private final Clock clock;

    public GenerateShopSettlementUseCase(SettlementSourcePort source, MonthlySettlementRepository settlements,
                                         CommissionRatePort commissionRate, Clock clock) {
        this.source = source;
        this.settlements = settlements;
        this.commissionRate = commissionRate;
        this.clock = clock;
    }

    /**
     * Gom mọi đơn đã giao trước {@code until} mà chưa quyết toán (kể cả đơn trễ của các tháng trước).
     * Trả false nếu shop đã có bảng cho tháng này hoặc không có đơn nào.
     */
    @Transactional
    public boolean execute(UUID shopId, YearMonth period, Instant until) {
        if (settlements.existsByShopIdAndPeriod(shopId, period)) {
            return false;
        }
        List<SettlementItem> items = source.unsettledOrders(shopId, until).stream()
                .map(o -> new SettlementItem(o.orderId(), o.amount(), o.deliveredAt()))
                .toList();
        long gross = items.stream().mapToLong(SettlementItem::amount).sum();
        if (items.isEmpty() || gross <= 0) {
            return false;
        }
        MonthlySettlement settlement = MonthlySettlement.create(
                UUID.randomUUID(), shopId, period, items,
                commissionRate.current().commissionBps(), clock.instant());
        settlements.create(settlement, items);
        return true;
    }
}
