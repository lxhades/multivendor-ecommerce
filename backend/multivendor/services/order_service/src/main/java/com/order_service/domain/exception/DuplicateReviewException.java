package com.order_service.domain.exception;

/** Một đơn hàng chỉ được đánh giá một lần cho mỗi sản phẩm. */
public class DuplicateReviewException extends RuntimeException {
    public static final String MESSAGE = "Bạn đã đánh giá sản phẩm này trong đơn hàng này";

    public DuplicateReviewException() {
        super(MESSAGE);
    }

    public DuplicateReviewException(Throwable cause) {
        super(MESSAGE, cause);
    }
}
