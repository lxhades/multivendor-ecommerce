package com.order_service.application.checkout.usecase;

import com.order_service.domain.model.aggregate.Checkout;
import com.order_service.domain.repository.CheckoutRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.List;

/**
 * Quét các checkout đã quá hạn và hết hạn từng cái trong transaction riêng
 * (qua {@link ExpireCheckoutUseCase}), để một checkout lỗi không chặn các checkout còn lại.
 * Cố ý không đánh dấu @Transactional ở lớp này.
 */
@Service
public class ExpireOverdueCheckoutsUseCase {
    private static final Logger log = LoggerFactory.getLogger(ExpireOverdueCheckoutsUseCase.class);

    private final CheckoutRepository checkouts;
    private final ExpireCheckoutUseCase expireCheckout;
    private final Clock clock;

    public ExpireOverdueCheckoutsUseCase(CheckoutRepository checkouts, ExpireCheckoutUseCase expireCheckout,
                                         Clock clock) {
        this.checkouts = checkouts;
        this.expireCheckout = expireCheckout;
        this.clock = clock;
    }

    /** @return số checkout đã hết hạn thành công trong lượt này */
    public int execute(int batchSize) {
        if (batchSize < 1) throw new IllegalArgumentException("batchSize phải >= 1");
        List<Checkout> overdue = checkouts.findExpiredInProgress(clock.instant(), batchSize);
        int expired = 0;
        for (Checkout checkout : overdue) {
            try {
                expireCheckout.execute(checkout.getId());
                expired++;
            } catch (RuntimeException e) {
                // Thường là xung đột đồng thời (kết quả inventory vừa đến) hoặc trạng thái đã đổi; lượt sau sẽ thử lại.
                log.warn("Không thể hết hạn checkout {}: {}", checkout.getId(), e.toString());
            }
        }
        return expired;
    }
}
