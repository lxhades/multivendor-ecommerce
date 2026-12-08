package com.order_service.adapter.out.persistence.mapper;

import com.order_service.adapter.out.persistence.entity.ProductReviewEntity;
import com.order_service.domain.model.aggregate.ProductReview;

public final class ProductReviewJpaMapper {

    private ProductReviewJpaMapper() {
    }

    public static ProductReviewEntity toJpa(ProductReview r) {
        var e = new ProductReviewEntity();
        e.id = r.getId();
        e.orderId = r.getOrderId();
        e.productId = r.getProductId();
        e.buyerId = r.getBuyerId();
        e.buyerName = r.getBuyerName();
        e.rating = r.getRating();
        e.comment = r.getComment();
        e.mediaUrls = r.getMediaUrls();
        e.createdAt = r.getCreatedAt();
        e.updatedAt = r.getUpdatedAt();
        return e;
    }

    public static ProductReview toDomain(ProductReviewEntity e) {
        return ProductReview.restore(e.id, e.orderId, e.productId, e.buyerId, e.buyerName, e.rating, e.comment,
                e.mediaUrls, e.createdAt, e.updatedAt);
    }
}
