package com.order_service.application.settlement.usecase;

import com.common.exception.DomainException;
import com.common.exception.ErrorCode;
import com.order_service.application.settlement.dto.SettlementView;
import com.order_service.application.settlement.port.ShopPayoutInfoPort;
import com.order_service.domain.model.aggregate.MonthlySettlement;
import com.order_service.domain.model.vo.PayeeSnapshot;
import com.order_service.domain.repository.MonthlySettlementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;

/** Admin duyệt, tạm giữ hoặc gỡ tạm giữ bảng quyết toán. */
@Service
public class ReviewSettlementUseCase {

    private final MonthlySettlementRepository settlements;
    private final ShopPayoutInfoPort payoutInfo;
    private final Clock clock;

    public ReviewSettlementUseCase(MonthlySettlementRepository settlements, ShopPayoutInfoPort payoutInfo,
                                   Clock clock) {
        this.settlements = settlements;
        this.payoutInfo = payoutInfo;
        this.clock = clock;
    }

    /** Duyệt số liệu và chụp thông tin ngân hàng hiện tại của shop. */
    @Transactional
    public SettlementView approve(UUID settlementId, UUID adminId) {
        MonthlySettlement settlement = load(settlementId);
        PayeeSnapshot payee = fetchPayee(settlement.getShopId());
        settlement.approve(adminId, payee, clock.instant());
        return SettlementView.from(settlements.save(settlement));
    }

    @Transactional
    public SettlementView hold(UUID settlementId, UUID adminId, String reason) {
        MonthlySettlement settlement = load(settlementId);
        settlement.hold(adminId, reason, clock.instant());
        return SettlementView.from(settlements.save(settlement));
    }

    @Transactional
    public SettlementView release(UUID settlementId) {
        MonthlySettlement settlement = load(settlementId);
        settlement.release(clock.instant());
        return SettlementView.from(settlements.save(settlement));
    }

    private MonthlySettlement load(UUID id) {
        return settlements.findById(id).orElseThrow(() -> new DomainException(ErrorCode.SETTLEMENT_NOT_FOUND));
    }

    private PayeeSnapshot fetchPayee(UUID shopId) {
        try {
            var info = payoutInfo.fetch(shopId);
            return new PayeeSnapshot(info.sellerId(), info.shopName(), info.bankName(),
                    info.bankAccountNumber(), info.bankAccountName());
        } catch (RuntimeException e) {
            // Gồm cả IllegalArgumentException khi shop thiếu thông tin ngân hàng.
            throw new DomainException(ErrorCode.SHOP_PAYOUT_INFO_UNAVAILABLE, e);
        }
    }
}
