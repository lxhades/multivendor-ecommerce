package com.order_service.application.report.usecase;

import com.order_service.application.report.port.BestSellerQueryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

/** Xếp hạng công khai cho trang chủ: chỉ có mã sản phẩm và số lượng, không có doanh thu. */
@Service
public class GetWeeklyBestSellersUseCase {
    private static final int CANDIDATES = 20;

    private final BestSellerQueryPort query;
    private final Clock clock;

    public GetWeeklyBestSellersUseCase(BestSellerQueryPort query, Clock clock) {
        this.query = query;
        this.clock = clock;
    }

    /** Khoảng thời gian xếp hạng: 7 ngày, 30 ngày hoặc toàn bộ. */
    public enum Period { WEEK, MONTH, ALL }

    @Transactional(readOnly = true)
    public List<BestSellerQueryPort.BestSeller> execute() {
        return execute(Period.WEEK);
    }

    @Transactional(readOnly = true)
    public List<BestSellerQueryPort.BestSeller> execute(Period period) {
        Instant since = switch (period) {
            case WEEK -> clock.instant().minus(Duration.ofDays(7));
            case MONTH -> clock.instant().minus(Duration.ofDays(30));
            case ALL -> Instant.EPOCH;
        };
        return query.topSince(since, CANDIDATES);
    }
}
