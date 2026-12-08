package com.order_service.application.settlement.dto;

import java.util.List;

public record PageResult<T>(List<T> items, long total, int page, int size) {
}
