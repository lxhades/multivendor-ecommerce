package com.order_service.application.report.usecase;

import com.order_service.application.checkout.port.ShopOwnershipPort;
import org.springframework.stereotype.Component;
import com.common.exception.DomainException;
import com.common.exception.ErrorCode;
import java.util.UUID;

@Component
public class SellerReportAccess {
    private final ShopOwnershipPort ownership;
    public SellerReportAccess(ShopOwnershipPort ownership) { this.ownership = ownership; }

    public void requireOwner(UUID sellerId, UUID shopId) {
        boolean owner;
        try { owner = ownership.isOwner(sellerId, shopId); }
        catch (RuntimeException e) {
            throw new DomainException(ErrorCode.SHOP_OWNERSHIP_UNVERIFIABLE, e);
        }
        if (!owner) throw new DomainException(ErrorCode.SHOP_NOT_OWNED);
    }
}
