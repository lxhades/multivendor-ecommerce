package com.order_service.application.settlement.usecase;

import com.common.exception.DomainException;
import com.common.exception.ErrorCode;
import com.order_service.application.settlement.dto.CommissionRateView;
import com.order_service.application.settlement.port.CommissionRatePort;
import com.order_service.domain.model.aggregate.MonthlySettlement;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;

/** Tỷ lệ hoa hồng toàn sàn. Đổi tỷ lệ chỉ áp cho bảng tạo sau đó; bảng cũ giữ tỷ lệ đã chốt. */
@Service
public class CommissionRateUseCase {

    private final CommissionRatePort port;
    private final Clock clock;

    public CommissionRateUseCase(CommissionRatePort port, Clock clock) {
        this.port = port;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public CommissionRateView current() {
        return port.current();
    }

    @Transactional
    public CommissionRateView update(int commissionBps, UUID adminId) {
        if (commissionBps < 0 || commissionBps > MonthlySettlement.MAX_COMMISSION_BPS) {
            throw new DomainException(ErrorCode.INVALID_COMMISSION_RATE);
        }
        port.update(commissionBps, adminId, clock.instant());
        return port.current();
    }
}
