package com.order_service.application.review.usecase;

import com.order_service.application.review.command.CreateReviewCommand;
import com.order_service.application.review.dto.ReviewResult;
import com.order_service.application.review.exception.ReviewPurchaseRequiredException;
import com.order_service.application.review.port.PurchaseVerificationPort;
import com.order_service.domain.exception.DuplicateReviewException;
import com.order_service.domain.model.aggregate.ProductReview;
import com.order_service.domain.repository.ProductReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;

@Service
public class CreateReviewUseCase {
    public static final String PURCHASE_REQUIRED = "Bạn chưa mua sản phẩm này hoặc đơn hàng chưa hoàn thành";

    private final PurchaseVerificationPort purchases;
    private final ProductReviewRepository reviews;
    private final Clock clock;

    public CreateReviewUseCase(PurchaseVerificationPort purchases, ProductReviewRepository reviews, Clock clock) {
        this.purchases = purchases;
        this.reviews = reviews;
        this.clock = clock;
    }

    @Transactional
    public ReviewResult execute(UUID buyerId, String buyerName, CreateReviewCommand command) {
        if (buyerId == null || !purchases.hasDeliveredProduct(command.orderId(), buyerId, command.productId())) {
            throw new ReviewPurchaseRequiredException(PURCHASE_REQUIRED);
        }
        if (reviews.existsByOrderIdAndProductId(command.orderId(), command.productId())) {
            throw new DuplicateReviewException();
        }
        ProductReview review = ProductReview.create(command.orderId(), command.productId(), buyerId, buyerName,
                command.rating(), command.comment(), command.mediaUrls(), clock.instant());
        return ReviewResult.from(reviews.save(review));
    }
}
