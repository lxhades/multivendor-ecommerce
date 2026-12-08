package com.order_service.application.review.dto;

import com.order_service.domain.model.aggregate.ProductReview;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Public representation: does not expose the buyer UUID or the proof-of-purchase order ID. */
public record ReviewResult(UUID id, UUID productId, String buyerName, int rating, String comment,
                           List<String> mediaUrls, Instant createdAt, Instant updatedAt) {
    public static ReviewResult from(ProductReview review) {
        return new ReviewResult(review.getId(), review.getProductId(), review.getBuyerName(), review.getRating(),
                review.getComment(), List.copyOf(review.getMediaUrls()), review.getCreatedAt(), review.getUpdatedAt());
    }
}
