package com.product_service.application.shop.usecase;

import com.common.exception.DomainException;
import com.common.exception.ErrorCode;
import com.product_service.application.shop.mapper.ShopMapper;
import com.product_service.application.shop.result.ShopResult;
import com.product_service.domain.model.vo.ShopId;
import com.product_service.domain.repository.ShopRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class GetShopUseCase {
    private final ShopRepository repository;

    public GetShopUseCase(ShopRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public ShopResult get(UUID id) {
        return ShopMapper.toResult(
                repository.findById(new ShopId(id)).orElseThrow(() -> new DomainException(ErrorCode.SHOP_NOT_FOUND)));
    }

    /** Shop chờ duyệt hoặc bị từ chối coi như không tồn tại với người xem công khai. */
    @Transactional(readOnly = true)
    public ShopResult getPublic(UUID id) {
        var shop = repository.findById(new ShopId(id))
                .orElseThrow(() -> new DomainException(ErrorCode.SHOP_NOT_FOUND));
        if (!shop.isPubliclyVisible()) {
            throw new DomainException(ErrorCode.SHOP_NOT_FOUND);
        }
        return ShopMapper.toResult(shop);
    }
}
