package com.product_service.application.shop.usecase;

import com.product_service.application.shop.mapper.ShopMapper;
import com.product_service.application.shop.result.ShopResult;
import com.product_service.domain.model.enumtype.ShopStatus;
import com.product_service.domain.repository.ShopRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;

/** Admin xem hàng chờ, duyệt hoặc từ chối đăng ký gian hàng. */
@Service
public class ReviewShopRegistrationUseCase {
    private final ShopRepository repository;
    private final Clock clock;

    public ReviewShopRegistrationUseCase(ShopRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public Page<ShopResult> listPending(Pageable pageable) {
        return repository.findByStatus(ShopStatus.PENDING, pageable).map(ShopMapper::toResult);
    }

    @Transactional
    public ShopResult approve(UUID shopId, UUID adminId, String reason) {
        var shop = ShopBusinessSupport.requireShop(repository, shopId);
        shop.approve(adminId, reason, clock.instant());
        return ShopMapper.toResult(repository.save(shop));
    }

    @Transactional
    public ShopResult reject(UUID shopId, UUID adminId, String reason) {
        var shop = ShopBusinessSupport.requireShop(repository, shopId);
        shop.reject(adminId, reason, clock.instant());
        return ShopMapper.toResult(repository.save(shop));
    }
}
