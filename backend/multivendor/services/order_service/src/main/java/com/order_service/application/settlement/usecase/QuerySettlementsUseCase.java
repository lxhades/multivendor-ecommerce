package com.order_service.application.settlement.usecase;

import com.common.exception.DomainException;
import com.common.exception.ErrorCode;
import com.order_service.application.settlement.dto.PageResult;
import com.order_service.application.settlement.dto.PeriodSummary;
import com.order_service.application.settlement.dto.SettlementItemView;
import com.order_service.application.settlement.dto.SettlementQuery;
import com.order_service.application.settlement.dto.SettlementView;
import com.order_service.application.settlement.port.SettlementQueryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.UUID;

/** Đọc bảng quyết toán cho admin. Seller dùng {@link SellerSettlementsUseCase}. */
@Service
public class QuerySettlementsUseCase {

    public static final int MAX_PAGE_SIZE = 100;

    private final SettlementQueryPort query;

    public QuerySettlementsUseCase(SettlementQueryPort query) {
        this.query = query;
    }

    @Transactional(readOnly = true)
    public PageResult<SettlementView> list(SettlementQuery q) {
        return query.list(normalize(q));
    }

    @Transactional(readOnly = true)
    public SettlementView get(UUID id) {
        return query.find(id).orElseThrow(() -> new DomainException(ErrorCode.SETTLEMENT_NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public PageResult<SettlementItemView> items(UUID id, int page, int size) {
        get(id);
        return query.items(id, Math.max(page, 0), clampSize(size));
    }

    @Transactional(readOnly = true)
    public PeriodSummary summary(String period) {
        return query.summary(YearMonth.parse(period).toString());
    }

    static SettlementQuery normalize(SettlementQuery q) {
        String period = q.period() == null || q.period().isBlank() ? null : YearMonth.parse(q.period()).toString();
        String year = q.year() == null || q.year().isBlank() ? null : q.year().strip();
        if (year != null && !year.matches("\\d{4}")) {
            throw new IllegalArgumentException("Năm phải gồm 4 chữ số");
        }
        return new SettlementQuery(period, year, q.status(), q.shopId(), Math.max(q.page(), 0), clampSize(q.size()));
    }

    static int clampSize(int size) {
        return Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
    }
}
