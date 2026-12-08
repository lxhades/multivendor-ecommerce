package com.product_service.application.shop.usecase;

import com.common.exception.DomainException;
import com.common.exception.ErrorCode;
import com.product_service.application.shop.command.BusinessInfoCommand;
import com.product_service.domain.model.aggregate.Shop;
import com.product_service.domain.model.vo.BusinessProfile;
import com.product_service.domain.model.vo.ShopId;
import com.product_service.domain.repository.ShopRepository;

import java.util.Objects;
import java.util.UUID;

/** Dùng chung cho đăng ký lần đầu, nộp lại hồ sơ và duyệt. */
final class ShopBusinessSupport {
    private ShopBusinessSupport() {
    }

    static BusinessProfile toProfile(BusinessInfoCommand c) {
        Objects.requireNonNull(c, "Hồ sơ kinh doanh không được để trống");
        return new BusinessProfile(c.ownerName(), c.businessLicenseNumber(), c.licenseImageUrl(),
                c.taxCode(), c.bankName(), c.bankAccountNumber(), c.bankAccountName());
    }

    static void assertTaxCodeFree(ShopRepository repository, BusinessProfile profile, ShopId self) {
        if (repository.existsByTaxCode(profile.taxCode(), self)) {
            throw new DomainException(ErrorCode.SHOP_TAX_CODE_ALREADY_EXISTS);
        }
    }

    static Shop requireShop(ShopRepository repository, UUID id) {
        return repository.findById(new ShopId(id))
                .orElseThrow(() -> new DomainException(ErrorCode.SHOP_NOT_FOUND));
    }
}
