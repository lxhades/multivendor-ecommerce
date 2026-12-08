package com.payment_service.adapter.in.web;

import com.common.dto.response.ErrorResponse;
import com.common.exception.DomainException;
import com.common.exception.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice
class ApiExceptionHandler {

    @ExceptionHandler(DomainException.class)
    ResponseEntity<ErrorResponse> domain(DomainException failure, HttpServletRequest request) {
        ErrorCode code = failure.getErrorCode();
        return response(code.getHttpStatus(), code.name(), code.getMessage(), request);
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    ResponseEntity<ErrorResponse> conflict(HttpServletRequest request) {
        return response(HttpStatus.CONFLICT, "CONFLICT", "Giao dịch vừa thay đổi, hãy thử lại", request);
    }

    private static ResponseEntity<ErrorResponse> response(HttpStatus status, String error, String message,
                                                          HttpServletRequest request) {
        return ResponseEntity.status(status).body(new ErrorResponse(Instant.now(), status.value(), error, message,
                List.of(), request.getRequestURI()));
    }
}
