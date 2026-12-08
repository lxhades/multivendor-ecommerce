package com.order_service.application.settlement.dto;

public record GenerateResult(String period, int created, int skipped, int failed) {
}
