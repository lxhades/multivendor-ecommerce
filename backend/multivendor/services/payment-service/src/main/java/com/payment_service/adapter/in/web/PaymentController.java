package com.payment_service.adapter.in.web;

import com.common.dto.response.ApiResponse;
import com.payment_service.application.usecase.AdminRefundUseCase;
import com.payment_service.application.usecase.BuyerPaymentUseCase;
import com.payment_service.application.usecase.PaymentView;
import com.payment_service.application.usecase.RefundView;
import com.payment_service.domain.model.RefundStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
class PaymentController {
    private final BuyerPaymentUseCase buyer;
    private final AdminRefundUseCase admin;

    PaymentController(BuyerPaymentUseCase buyer, AdminRefundUseCase admin) {
        this.buyer = buyer;
        this.admin = admin;
    }

    @GetMapping("/checkouts/{checkoutId}")
    ApiResponse<PaymentView> get(@PathVariable("checkoutId") UUID checkoutId, @AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.success(buyer.get(UUID.fromString(jwt.getSubject()), checkoutId));
    }

    @PostMapping("/checkouts/{checkoutId}/attempts")
    ApiResponse<Map<String, String>> start(@PathVariable("checkoutId") UUID checkoutId,
                                           @AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.success(Map.of("paymentUrl", buyer.start(UUID.fromString(jwt.getSubject()), checkoutId)));
    }

    @GetMapping("/admin/refunds")
    ApiResponse<List<RefundView>> refunds(@RequestParam(name = "status", defaultValue = "PENDING") RefundStatus status) {
        return ApiResponse.success(admin.list(status));
    }

    @PostMapping("/admin/refunds/{refundId}/complete")
    ApiResponse<RefundView> complete(@PathVariable("refundId") UUID refundId, @RequestBody Map<String, String> body,
                                     @AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.success(admin.complete(UUID.fromString(jwt.getSubject()), refundId,
                body.get("transferReference")));
    }
}
