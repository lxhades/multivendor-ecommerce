package com.order_service.application.settlement.port;

import com.order_service.application.settlement.dto.PageResult;
import com.order_service.application.settlement.dto.PeriodSummary;
import com.order_service.application.settlement.dto.SettlementItemView;
import com.order_service.application.settlement.dto.SettlementQuery;
import com.order_service.application.settlement.dto.SettlementView;

import java.util.Optional;
import java.util.UUID;

public interface SettlementQueryPort {

    PageResult<SettlementView> list(SettlementQuery query);

    Optional<SettlementView> find(UUID settlementId);

    PageResult<SettlementItemView> items(UUID settlementId, int page, int size);

    PeriodSummary summary(String period);
}
