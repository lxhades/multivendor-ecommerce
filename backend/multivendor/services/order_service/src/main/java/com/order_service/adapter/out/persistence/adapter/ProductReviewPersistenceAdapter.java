package com.order_service.adapter.out.persistence.adapter;

import com.order_service.adapter.out.persistence.jpa.SpringProductReviewJpaRepository;
import com.order_service.adapter.out.persistence.mapper.ProductReviewJpaMapper;
import com.order_service.application.review.dto.ReviewPageResult;
import com.order_service.application.review.dto.ReviewResult;
import com.order_service.application.review.port.ProductReviewQueryPort;
import com.order_service.domain.exception.DuplicateReviewException;
import com.order_service.domain.model.aggregate.ProductReview;
import com.order_service.domain.repository.ProductReviewRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.UUID;

/** Cài đặt phía ghi (domain repository) và phía đọc (query port) của đánh giá sản phẩm bằng JPA. */
@Component
public class ProductReviewPersistenceAdapter implements ProductReviewRepository, ProductReviewQueryPort {
    private static final String UNIQUE_ORDER_PRODUCT = "uk_product_reviews_order_product";

    private final SpringProductReviewJpaRepository jpa;

    public ProductReviewPersistenceAdapter(SpringProductReviewJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public boolean existsByOrderIdAndProductId(UUID orderId, UUID productId) {
        return jpa.existsByOrderIdAndProductId(orderId, productId);
    }

    @Override
    public ProductReview save(ProductReview review) {
        try {
            return ProductReviewJpaMapper.toDomain(jpa.saveAndFlush(ProductReviewJpaMapper.toJpa(review)));
        } catch (DataIntegrityViolationException e) {
            for (Throwable cause = e; cause != null; cause = cause.getCause()) {
                if (cause instanceof ConstraintViolationException violation
                        && violation.getConstraintName() != null
                        && violation.getConstraintName().toLowerCase(Locale.ROOT).contains(UNIQUE_ORDER_PRODUCT)) {
                    throw new DuplicateReviewException(e);
                }
            }
            throw e;
        }
    }

    @Override
    public ReviewPageResult findByProduct(UUID productId, int page, int size) {
        var result = jpa.findByProductId(productId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt", "id")));
        return new ReviewPageResult(
                result.getContent().stream()
                        .map(ProductReviewJpaMapper::toDomain)
                        .map(ReviewResult::from)
                        .toList(),
                page, size, result.getTotalElements(), result.getTotalPages(), jpa.averageRating(productId));
    }
}
