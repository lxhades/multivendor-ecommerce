package com.order_service.application.review.port;

import com.order_service.application.review.dto.ReviewPageResult;

import java.util.UUID;

/** Phía đọc (query side): trả thẳng DTO, không dựng aggregate. Mới nhất trước. */
public interface ProductReviewQueryPort {
    ReviewPageResult findByProduct(UUID productId, int page, int size);
}
