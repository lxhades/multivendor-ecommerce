package com.order_service.application.review.exception;

/** Người dùng chưa mua (hoặc đơn chưa giao) sản phẩm nên không được đánh giá. */
public class ReviewPurchaseRequiredException extends RuntimeException {
    public ReviewPurchaseRequiredException(String message) {
        super(message);
    }
}
