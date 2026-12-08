package com.order_service.application.review.usecase;

import com.order_service.application.review.dto.ReviewPageResult;
import com.order_service.application.review.exception.InvalidReviewPageException;
import com.order_service.application.review.port.ProductReviewQueryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ListProductReviewsUseCase {
    private final ProductReviewQueryPort reviews;

    public ListProductReviewsUseCase(ProductReviewQueryPort reviews) { this.reviews = reviews; }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public ReviewPageResult execute(UUID productId, int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new InvalidReviewPageException("page phải >= 0, size phải từ 1 đến 100");
        }
        return reviews.findByProduct(productId, page, size);
    }
}
