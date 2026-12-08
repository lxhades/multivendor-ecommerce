package com.order_service.application.settlement.dto;

import com.order_service.domain.model.enums.SettlementStatus;

import java.util.UUID;

/** Bộ lọc danh sách; mọi trường lọc đều tùy chọn. {@code year} là "2026", {@code period} là "2026-11". */
public record SettlementQuery(String period, String year, SettlementStatus status, UUID shopId, int page, int size) {
}
