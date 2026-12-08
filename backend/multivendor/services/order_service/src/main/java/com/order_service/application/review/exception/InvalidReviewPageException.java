package com.order_service.application.review.exception;

public class InvalidReviewPageException extends RuntimeException {
    public InvalidReviewPageException(String message) {
        super(message);
    }
}
