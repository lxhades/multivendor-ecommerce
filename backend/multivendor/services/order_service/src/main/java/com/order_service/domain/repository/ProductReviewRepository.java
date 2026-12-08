package com.order_service.domain.repository;

import com.order_service.domain.exception.DuplicateReviewException;
import com.order_service.domain.model.aggregate.ProductReview;

import java.util.UUID;

public interface ProductReviewRepository {
    boolean existsByOrderIdAndProductId(UUID orderId, UUID productId);

    /** @throws DuplicateReviewException nếu vi phạm ràng buộc duy nhất (order, product) do tranh chấp đồng thời */
    ProductReview save(ProductReview review);
}
