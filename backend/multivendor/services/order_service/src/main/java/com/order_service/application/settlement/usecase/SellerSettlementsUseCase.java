package com.order_service.application.settlement.usecase;

import com.common.exception.DomainException;
import com.common.exception.ErrorCode;
import com.order_service.application.report.usecase.SellerReportAccess;
import com.order_service.application.settlement.dto.PageResult;
import com.order_service.application.settlement.dto.SettlementItemView;
import com.order_service.application.settlement.dto.SettlementQuery;
import com.order_service.application.settlement.dto.SettlementView;
import com.order_service.application.settlement.port.SettlementQueryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/** Seller xem lịch sử thanh toán hàng tháng của chính shop mình. */
@Service
public class SellerSettlementsUseCase {

    private final SellerReportAccess access;
    private final SettlementQueryPort query;

    public SellerSettlementsUseCase(SellerReportAccess access, SettlementQueryPort query) {
        this.access = access;
        this.query = query;
    }

    @Transactional(readOnly = true)
    public PageResult<SettlementView> history(UUID sellerId, UUID shopId, String year, int page, int size) {
        access.requireOwner(sellerId, shopId);
        return query.list(QuerySettlementsUseCase.normalize(new SettlementQuery(null, year, null, shopId, page, size)));
    }

    @Transactional(readOnly = true)
    public SettlementView detail(UUID sellerId, UUID shopId, UUID settlementId) {
        access.requireOwner(sellerId, shopId);
        return ownSettlement(shopId, settlementId);
    }

    @Transactional(readOnly = true)
    public PageResult<SettlementItemView> items(UUID sellerId, UUID shopId, UUID settlementId, int page, int size) {
        access.requireOwner(sellerId, shopId);
        ownSettlement(shopId, settlementId);
        return query.items(settlementId, Math.max(page, 0), QuerySettlementsUseCase.clampSize(size));
    }

    private SettlementView ownSettlement(UUID shopId, UUID settlementId) {
        return query.find(settlementId)
                .filter(s -> s.shopId().equals(shopId))
                .orElseThrow(() -> new DomainException(ErrorCode.SETTLEMENT_NOT_FOUND));
    }
}
