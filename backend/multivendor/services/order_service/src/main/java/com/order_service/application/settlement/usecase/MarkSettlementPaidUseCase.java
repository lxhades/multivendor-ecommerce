package com.order_service.application.settlement.usecase;

import com.common.exception.DomainException;
import com.common.exception.ErrorCode;
import com.order_service.application.checkout.port.OutboxPort;
import com.order_service.application.event.MonthlySettlementPaid;
import com.order_service.application.settlement.dto.SettlementView;
import com.order_service.domain.model.aggregate.MonthlySettlement;
import com.order_service.domain.repository.MonthlySettlementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

/** Admin xác nhận đã chuyển khoản; đồng thời phát sự kiện để báo cho seller (outbox, cùng transaction). */
@Service
public class MarkSettlementPaidUseCase {

    private final MonthlySettlementRepository settlements;
    private final OutboxPort outbox;
    private final Clock clock;

    public MarkSettlementPaidUseCase(MonthlySettlementRepository settlements, OutboxPort outbox, Clock clock) {
        this.settlements = settlements;
        this.outbox = outbox;
        this.clock = clock;
    }

    @Transactional
    public SettlementView execute(UUID settlementId, UUID adminId, String transferReference) {
        MonthlySettlement settlement = settlements.findById(settlementId)
                .orElseThrow(() -> new DomainException(ErrorCode.SETTLEMENT_NOT_FOUND));
        Instant now = clock.instant();
        settlement.markPaid(adminId, transferReference, now);
        MonthlySettlement saved = settlements.save(settlement);

        outbox.saveMonthlySettlementPaid(new MonthlySettlementPaid(
                UUID.randomUUID(), MonthlySettlementPaid.EVENT_TYPE,
                saved.getId(), saved.getShopId(), saved.getPayee().sellerId(), saved.getPayee().shopName(),
                saved.getPeriod().toString(), saved.getOrderCount(), saved.getGrossAmount(),
                saved.getCommissionAmount(), saved.getNetAmount(), saved.getTransferReference(), now));
        return SettlementView.from(saved);
    }
}
