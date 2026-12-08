package com.product_service.adapter.in.web.shop;

import com.product_service.adapter.in.web.Helper;
import com.common.dto.response.ApiResponse;
import com.product_service.application.shop.result.ShopResult;
import com.product_service.adapter.in.web.dto.request.ApproveShopRequest;
import com.product_service.adapter.in.web.dto.request.RejectShopRequest;
import com.product_service.application.shop.usecase.ChangeShopStatusUseCase;
import com.product_service.application.shop.usecase.ReviewShopRegistrationUseCase;
import jakarta.validation.Valid;
import com.product_service.application.shop.usecase.CloseShopUseCase;
import com.product_service.application.shop.usecase.GetShopUseCase;
import com.product_service.application.shop.usecase.ListShopsUseCase;
import com.product_service.domain.model.enumtype.ShopStatus;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController

@RequestMapping("/api/shops/admin")
@AllArgsConstructor
public class AdminShopController {

    private final GetShopUseCase getShopUseCase;
    private final ListShopsUseCase listShopsUseCase;
    private final CloseShopUseCase closeShopUseCase;
    private final ChangeShopStatusUseCase changeShopStatusUseCase;
    private final ReviewShopRegistrationUseCase reviewShopRegistrationUseCase;


    // Admin xem danh sách toàn bộ shop
    @GetMapping
    public ResponseEntity<ApiResponse<Page<ShopResult>>> list(
            @RequestParam(required = false) UUID sellerId,
            Pageable pageable) {

        Page<ShopResult> shopResultPage = listShopsUseCase.list(pageable);
        return ResponseEntity.ok(ApiResponse.success(shopResultPage));
    }

    // Admin xem hàng chờ duyệt (cũ nhất trước)
    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<Page<ShopResult>>> listPending(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(reviewShopRegistrationUseCase.listPending(pageable)));
    }

    @PostMapping("/{shopId}/approve")
    public ResponseEntity<ApiResponse<ShopResult>> approve(@PathVariable UUID shopId, Authentication actor,
            @Valid @RequestBody ApproveShopRequest request) {
        ShopResult result = reviewShopRegistrationUseCase.approve(shopId, Helper.currentUserId(actor), request.reason());
        return ResponseEntity.ok(ApiResponse.success("Đã duyệt cửa hàng", result));
    }

    @PostMapping("/{shopId}/reject")
    public ResponseEntity<ApiResponse<ShopResult>> reject(
            @PathVariable UUID shopId,
            Authentication actor,
            @Valid @RequestBody RejectShopRequest request) {
        ShopResult result = reviewShopRegistrationUseCase.reject(shopId, Helper.currentUserId(actor), request.reason());
        return ResponseEntity.ok(ApiResponse.success("Đã từ chối đăng ký cửa hàng", result));
    }

    // Admin xem chi tiết shop
    @GetMapping("/{shopId}")
    public ResponseEntity<ApiResponse<ShopResult>> findById(@PathVariable UUID shopId) {
        ShopResult result = getShopUseCase.get(shopId);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // Admin đổi trạng thái shop (Khóa/Mở khóa)
    @PatchMapping("/{shopId}/status")
    public ResponseEntity<ApiResponse<ShopResult>> changeStatus(
            @PathVariable UUID shopId,
            Authentication actor,
            @RequestParam ShopStatus shopStatus,
            @RequestParam(required = false) String reason) {

        UUID actorAdminId = Helper.currentUserId(actor);
        ShopResult updatedShopResult = changeShopStatusUseCase.change(shopId, actorAdminId, shopStatus, true, reason);

        return ResponseEntity.ok(
                ApiResponse.success("Admin đã cập nhật trạng thái cửa hàng", updatedShopResult)
        );
    }


    @DeleteMapping("/{shopId}")
    public ResponseEntity<ApiResponse<Void>> close(
            @PathVariable UUID shopId,
            Authentication actor) {

        UUID actorAdminId = Helper.currentUserId(actor);
        closeShopUseCase.close(shopId, actorAdminId);

        return ResponseEntity.ok(ApiResponse.success("Admin đã đóng cửa hàng thành công", null));
    }

}