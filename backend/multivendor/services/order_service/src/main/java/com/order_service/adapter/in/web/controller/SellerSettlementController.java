package com.order_service.adapter.in.web.controller;

import com.common.dto.response.ApiResponse;
import com.order_service.application.settlement.dto.PageResult;
import com.order_service.application.settlement.dto.SettlementItemView;
import com.order_service.application.settlement.dto.SettlementView;
import com.order_service.application.settlement.usecase.SellerSettlementsUseCase;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/** Lịch sử thanh toán doanh thu hàng tháng của shop (SELLER sở hữu shop). */
@RestController
@RequestMapping("/api/settlements/seller/shops/{shopId}")
public class SellerSettlementController {

    private final SellerSettlementsUseCase settlements;

    public SellerSettlementController(SellerSettlementsUseCase settlements) {
        this.settlements = settlements;
    }

    @GetMapping
    public ApiResponse<PageResult<SettlementView>> history(
            Authentication actor, @PathVariable UUID shopId,
            @RequestParam(required = false) String year,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ApiResponse.success(settlements.history(sellerId(actor), shopId, year, page, size));
    }

    @GetMapping("/{settlementId}")
    public ApiResponse<SettlementView> detail(Authentication actor, @PathVariable UUID shopId,
                                              @PathVariable UUID settlementId) {
        return ApiResponse.success(settlements.detail(sellerId(actor), shopId, settlementId));
    }

    @GetMapping("/{settlementId}/items")
    public ApiResponse<PageResult<SettlementItemView>> items(
            Authentication actor, @PathVariable UUID shopId, @PathVariable UUID settlementId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return ApiResponse.success(settlements.items(sellerId(actor), shopId, settlementId, page, size));
    }

    private static UUID sellerId(Authentication actor) {
        return UUID.fromString(actor.getName());
    }
}
