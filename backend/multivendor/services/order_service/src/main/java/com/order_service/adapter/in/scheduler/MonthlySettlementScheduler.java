package com.order_service.adapter.in.scheduler;

import com.order_service.application.settlement.dto.GenerateResult;
import com.order_service.application.settlement.usecase.GenerateMonthlySettlementsUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Đầu mỗi tháng tạo bảng quyết toán cho tháng trước (mặc định 00:30 ngày 1, giờ Việt Nam).
 * Chạy trùng hoặc nhiều instance đều an toàn nhờ ràng buộc duy nhất ở DB.
 */
@Component
public class MonthlySettlementScheduler {
    private static final Logger log = LoggerFactory.getLogger(MonthlySettlementScheduler.class);

    private final GenerateMonthlySettlementsUseCase generate;
    private final boolean enabled;

    public MonthlySettlementScheduler(GenerateMonthlySettlementsUseCase generate,
                                      @Value("${order.settlement.enabled:true}") boolean enabled) {
        this.generate = generate;
        this.enabled = enabled;
    }

    @Scheduled(cron = "${order.settlement.cron:0 30 0 1 * *}", zone = "${order.settlement.zone:Asia/Ho_Chi_Minh}")
    public void generatePreviousMonth() {
        if (!enabled) {
            return;
        }
        GenerateResult result = generate.execute(generate.previousMonth());
        log.info("Quyết toán tự động tháng {}: tạo {}, bỏ qua {}, lỗi {}",
                result.period(), result.created(), result.skipped(), result.failed());
    }
}
