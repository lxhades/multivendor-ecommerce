package com.inventory_service.adapter.in.web.controller;

import com.common.dto.response.ApiResponse;
import com.common.exception.DomainException;
import com.common.exception.ErrorCode;
import com.inventory_service.adapter.out.inventory.http.ShopOwnershipClient;
import com.inventory_service.application.inventory.usecase.GetInventoryUseCase;
import com.inventory_service.application.stockmovement.dto.StockMovementResponse;
import com.inventory_service.application.stockmovement.usecase.ListStockMovementsUseCase;
import com.inventory_service.domain.model.enums.StockMovementType;
import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.UUID;

/** Lịch sử xuất nhập kho: seller xem kho của shop mình, admin xem mọi shop. */
@RestController
@AllArgsConstructor
@RequestMapping("/api/inventories")
public class StockMovementController {

    private final ListStockMovementsUseCase listUseCase;
    private final GetInventoryUseCase getInventoryUseCase;
    private final ShopOwnershipClient ownership;

    @GetMapping("/seller/variants/{variantId}/movements")
    public ApiResponse<StockMovementResponse.Page> sellerVariantMovements(
            @PathVariable UUID variantId,
            @RequestParam(required = false) StockMovementType type,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication actor) {
        requireOwner(actor, getInventoryUseCase.getByVariantId(variantId).shopId());
        return ApiResponse.success(listUseCase.byVariant(variantId, type, from, to, page, size));
    }

    @GetMapping("/seller/movements")
    public ApiResponse<StockMovementResponse.Page> sellerShopMovements(
            @RequestParam UUID shopId,
            @RequestParam(required = false) StockMovementType type,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication actor) {
        requireOwner(actor, shopId);
        return ApiResponse.success(listUseCase.byShop(shopId, type, from, to, page, size));
    }

    @GetMapping("/admin/variants/{variantId}/movements")
    public ApiResponse<StockMovementResponse.Page> adminVariantMovements(
            @PathVariable UUID variantId,
            @RequestParam(required = false) StockMovementType type,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(listUseCase.byVariant(variantId, type, from, to, page, size));
    }

    @GetMapping("/admin/movements")
    public ApiResponse<StockMovementResponse.Page> adminShopMovements(
            @RequestParam UUID shopId,
            @RequestParam(required = false) StockMovementType type,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(listUseCase.byShop(shopId, type, from, to, page, size));
    }

    private void requireOwner(Authentication actor, UUID shopId) {
        if (!ownership.isOwner(UUID.fromString(actor.getName()), shopId)) {
            throw new DomainException(ErrorCode.ACCESS_DENIED);
        }
    }
}
