package com.order_service.adapter.in.web.controller;

import com.common.dto.response.ApiResponse;
import com.order_service.application.settlement.dto.CommissionRateView;
import com.order_service.application.settlement.dto.GenerateResult;
import com.order_service.application.settlement.dto.PageResult;
import com.order_service.application.settlement.dto.PeriodSummary;
import com.order_service.application.settlement.dto.SettlementItemView;
import com.order_service.application.settlement.dto.SettlementQuery;
import com.order_service.application.settlement.dto.SettlementView;
import com.order_service.application.settlement.usecase.CommissionRateUseCase;
import com.order_service.application.settlement.usecase.GenerateMonthlySettlementsUseCase;
import com.order_service.application.settlement.usecase.MarkSettlementPaidUseCase;
import com.order_service.application.settlement.usecase.QuerySettlementsUseCase;
import com.order_service.application.settlement.usecase.ReviewSettlementUseCase;
import com.order_service.domain.model.enums.SettlementStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.UUID;

/** Trang duyệt và chi trả doanh thu tháng cho shop (chỉ ADMIN, xem SecurityConfig). */
@RestController
@RequestMapping("/api/settlements/admin")
public class AdminSettlementController {

    private final QuerySettlementsUseCase query;
    private final GenerateMonthlySettlementsUseCase generate;
    private final ReviewSettlementUseCase review;
    private final MarkSettlementPaidUseCase markPaid;
    private final CommissionRateUseCase commission;

    public AdminSettlementController(QuerySettlementsUseCase query, GenerateMonthlySettlementsUseCase generate,
                                     ReviewSettlementUseCase review, MarkSettlementPaidUseCase markPaid,
                                     CommissionRateUseCase commission) {
        this.query = query;
        this.generate = generate;
        this.review = review;
        this.markPaid = markPaid;
        this.commission = commission;
    }

    @GetMapping
    public ApiResponse<PageResult<SettlementView>> list(
            @RequestParam(required = false) String period,
            @RequestParam(required = false) SettlementStatus status,
            @RequestParam(required = false) UUID shopId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(query.list(new SettlementQuery(period, null, status, shopId, page, size)));
    }

    /** Tổng hợp một tháng: tổng doanh thu, hoa hồng nền tảng, số bảng theo trạng thái. */
    @GetMapping("/summary")
    public ApiResponse<PeriodSummary> summary(@RequestParam String period) {
        return ApiResponse.success(query.summary(period));
    }

    @GetMapping("/{id}")
    public ApiResponse<SettlementView> detail(@PathVariable UUID id) {
        return ApiResponse.success(query.get(id));
    }

    @GetMapping("/{id}/items")
    public ApiResponse<PageResult<SettlementItemView>> items(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return ApiResponse.success(query.items(id, page, size));
    }

    /** Tạo thủ công bảng quyết toán cho một tháng đã kết thúc; bỏ trống thì lấy tháng trước. */
    @PostMapping("/generate")
    public ApiResponse<GenerateResult> generate(@RequestParam(required = false) String period) {
        YearMonth target = period == null || period.isBlank() ? generate.previousMonth() : YearMonth.parse(period);
        return ApiResponse.success("Đã tạo bảng quyết toán", generate.execute(target));
    }

    @PostMapping("/{id}/approve")
    public ApiResponse<SettlementView> approve(@PathVariable UUID id, Authentication actor) {
        return ApiResponse.success("Đã duyệt bảng quyết toán", review.approve(id, adminId(actor)));
    }

    @PostMapping("/{id}/hold")
    public ApiResponse<SettlementView> hold(@PathVariable UUID id, Authentication actor,
                                            @Valid @RequestBody HoldRequest request) {
        return ApiResponse.success("Đã tạm giữ bảng quyết toán", review.hold(id, adminId(actor), request.reason()));
    }

    @PostMapping("/{id}/release")
    public ApiResponse<SettlementView> release(@PathVariable UUID id) {
        return ApiResponse.success("Đã gỡ tạm giữ, bảng quay lại chờ duyệt", review.release(id));
    }

    @PostMapping("/{id}/mark-paid")
    public ApiResponse<SettlementView> markPaid(@PathVariable UUID id, Authentication actor,
                                                @Valid @RequestBody MarkPaidRequest request) {
        return ApiResponse.success("Đã xác nhận chi trả",
                markPaid.execute(id, adminId(actor), request.transferReference()));
    }

    @GetMapping("/commission-rate")
    public ApiResponse<CommissionRateView> commissionRate() {
        return ApiResponse.success(commission.current());
    }

    @PutMapping("/commission-rate")
    public ApiResponse<CommissionRateView> updateCommissionRate(Authentication actor,
                                                                @Valid @RequestBody CommissionRateRequest request) {
        return ApiResponse.success("Đã cập nhật tỷ lệ hoa hồng",
                commission.update(request.commissionBps(), adminId(actor)));
    }

    private static UUID adminId(Authentication actor) {
        return UUID.fromString(actor.getName());
    }

    public record HoldRequest(
            @NotBlank(message = "Lý do tạm giữ không được để trống")
            @Size(max = 500, message = "Lý do tối đa 500 ký tự")
            String reason) {
    }

    public record MarkPaidRequest(
            @NotBlank(message = "Mã giao dịch chuyển khoản không được để trống")
            @Size(max = 100, message = "Mã giao dịch tối đa 100 ký tự")
            String transferReference) {
    }

    /** 500 = 5%. Tối đa 5000 (50%). */
    public record CommissionRateRequest(
            @NotNull(message = "Tỷ lệ hoa hồng không được để trống")
            @Min(value = 0, message = "Tỷ lệ hoa hồng không được âm")
            @Max(value = 5000, message = "Tỷ lệ hoa hồng tối đa 5000 (50%)")
            Integer commissionBps) {
    }
}
