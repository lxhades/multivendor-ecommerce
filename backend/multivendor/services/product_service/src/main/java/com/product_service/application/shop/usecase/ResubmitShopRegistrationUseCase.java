package com.product_service.application.shop.usecase;

import com.product_service.application.shop.command.BusinessInfoCommand;
import com.product_service.application.shop.mapper.ShopMapper;
import com.product_service.application.shop.result.ShopResult;
import com.product_service.domain.model.vo.BusinessProfile;
import com.product_service.domain.model.vo.SellerId;
import com.product_service.domain.repository.ShopRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;

/** Seller sửa hồ sơ kinh doanh và nộp lại khi shop đang chờ duyệt hoặc bị từ chối. */
@Service
public class ResubmitShopRegistrationUseCase {
    private final ShopRepository repository;
    private final Clock clock;

    public ResubmitShopRegistrationUseCase(ShopRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional
    public ShopResult resubmit(UUID shopId, UUID actorSellerId, BusinessInfoCommand command) {
        var shop = ShopBusinessSupport.requireShop(repository, shopId);
        shop.assertOwner(new SellerId(actorSellerId));

        BusinessProfile business = ShopBusinessSupport.toProfile(command);
        ShopBusinessSupport.assertTaxCodeFree(repository, business, shop.getId());

        shop.submitRegistration(business, clock.instant());
        return ShopMapper.toResult(repository.save(shop));
    }
}
