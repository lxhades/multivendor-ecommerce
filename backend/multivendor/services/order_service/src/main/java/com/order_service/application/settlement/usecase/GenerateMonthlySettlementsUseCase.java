package com.order_service.application.settlement.usecase;

import com.common.exception.DomainException;
import com.common.exception.ErrorCode;
import com.order_service.application.settlement.dto.GenerateResult;
import com.order_service.application.settlement.port.SettlementSourcePort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Objects;
import java.util.UUID;

/**
 * Tạo bảng quyết toán cho mọi shop trong một tháng đã kết thúc. Không dùng transaction chung:
 * mỗi shop một transaction. Chạy lại an toàn nhờ ràng buộc duy nhất (shop, tháng) và (đơn).
 */
@Service
public class GenerateMonthlySettlementsUseCase {

    private static final Logger log = LoggerFactory.getLogger(GenerateMonthlySettlementsUseCase.class);

    private final SettlementSourcePort source;
    private final GenerateShopSettlementUseCase generateForShop;
    private final Clock clock;
    private final ZoneId zone;

    public GenerateMonthlySettlementsUseCase(
            SettlementSourcePort source,
            GenerateShopSettlementUseCase generateForShop,
            Clock clock,
            @Value("${order.settlement.zone:Asia/Ho_Chi_Minh}") String zone) {
        this.source = source;
        this.generateForShop = generateForShop;
        this.clock = clock;
        this.zone = ZoneId.of(zone);
    }

    public YearMonth previousMonth() {
        return YearMonth.now(clock.withZone(zone)).minusMonths(1);
    }

    public GenerateResult execute(YearMonth period) {
        Objects.requireNonNull(period, "Tháng quyết toán không được để trống");
        YearMonth current = YearMonth.now(clock.withZone(zone));
        if (!period.isBefore(current)) {
            throw new DomainException(ErrorCode.SETTLEMENT_PERIOD_NOT_CLOSED);
        }
        Instant until = period.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant();

        int created = 0;
        int skipped = 0;
        int failed = 0;
        for (UUID shopId : source.shopsWithUnsettledOrders(until)) {
            try {
                if (generateForShop.execute(shopId, period, until)) {
                    created++;
                } else {
                    skipped++;
                }
            } catch (RuntimeException e) {
                failed++;
                log.error("Không tạo được bảng quyết toán {} cho shop {}", period, shopId, e);
            }
        }
        log.info("Quyết toán tháng {}: tạo {}, bỏ qua {}, lỗi {}", period, created, skipped, failed);
        return new GenerateResult(period.toString(), created, skipped, failed);
    }
}
