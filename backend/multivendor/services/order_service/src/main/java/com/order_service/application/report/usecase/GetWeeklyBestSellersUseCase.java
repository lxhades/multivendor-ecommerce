package com.order_service.application.report.usecase;

import com.order_service.application.report.port.BestSellerQueryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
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

    @Transactional(readOnly = true)
    public List<BestSellerQueryPort.BestSeller> execute() {
        return query.topSince(clock.instant().minus(Duration.ofDays(7)), CANDIDATES);
    }
}
