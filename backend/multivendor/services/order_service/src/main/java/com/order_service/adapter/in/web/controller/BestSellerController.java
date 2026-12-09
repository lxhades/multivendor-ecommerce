package com.order_service.adapter.in.web.controller;

import com.common.dto.response.ApiResponse;
import com.order_service.application.report.port.BestSellerQueryPort;
import com.order_service.application.report.usecase.GetWeeklyBestSellersUseCase;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class BestSellerController {
    private final GetWeeklyBestSellersUseCase useCase;

    public BestSellerController(GetWeeklyBestSellersUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping("/api/orders/best-sellers")
    public ApiResponse<List<BestSellerQueryPort.BestSeller>> weekly(@RequestParam(defaultValue = "WEEK") GetWeeklyBestSellersUseCase.Period period) {
        return ApiResponse.success(useCase.execute(period));
    }
}
