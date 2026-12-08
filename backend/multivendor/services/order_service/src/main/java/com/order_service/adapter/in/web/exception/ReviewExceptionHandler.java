package com.order_service.adapter.in.web.exception;

import com.common.dto.response.ErrorResponse;
import com.order_service.adapter.in.web.controller.ReviewController;
import com.order_service.application.review.exception.InvalidReviewPageException;
import com.order_service.application.review.exception.ReviewPurchaseRequiredException;
import com.order_service.domain.exception.DuplicateReviewException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

@RestControllerAdvice(assignableTypes = ReviewController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ReviewExceptionHandler {
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> status(ResponseStatusException e, HttpServletRequest request) {
        return error(HttpStatus.valueOf(e.getStatusCode().value()), e.getReason(), request);
    }

    @ExceptionHandler(ReviewPurchaseRequiredException.class)
    public ResponseEntity<ErrorResponse> purchaseRequired(ReviewPurchaseRequiredException e, HttpServletRequest request) {
        return error(HttpStatus.FORBIDDEN, e.getMessage(), request);
    }

    @ExceptionHandler(DuplicateReviewException.class)
    public ResponseEntity<ErrorResponse> duplicate(DuplicateReviewException e, HttpServletRequest request) {
        return error(HttpStatus.CONFLICT, e.getMessage(), request);
    }

    @ExceptionHandler(InvalidReviewPageException.class)
    public ResponseEntity<ErrorResponse> invalidPage(InvalidReviewPageException e, HttpServletRequest request) {
        return error(HttpStatus.BAD_REQUEST, e.getMessage(), request);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentNotValidException.class,
            MethodArgumentTypeMismatchException.class, IllegalArgumentException.class})
    public ResponseEntity<ErrorResponse> invalid(Exception e, HttpServletRequest request) {
        return error(HttpStatus.BAD_REQUEST, "Dữ liệu đánh giá không hợp lệ: kiểm tra ID, rating (1–5), comment (1–2000 ký tự) và mediaUrls", request);
    }

    private ResponseEntity<ErrorResponse> error(HttpStatus status, String message, HttpServletRequest request) {
        return ResponseEntity.status(status).body(new ErrorResponse(Instant.now(), status.value(),
                status.getReasonPhrase(), message, null, request.getRequestURI()));
    }
}
