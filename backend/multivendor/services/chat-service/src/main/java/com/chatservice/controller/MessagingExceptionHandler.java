package com.chatservice.controller;

import com.chatservice.service.MessagingException;
import com.common.dto.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice(assignableTypes = MessagingController.class)
public class MessagingExceptionHandler {

    @ExceptionHandler(MessagingException.class)
    public ResponseEntity<ErrorResponse> handle(MessagingException failure, HttpServletRequest request) {
        return response(failure.status(), failure.getMessage(), List.of(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> invalid(MethodArgumentNotValidException failure, HttpServletRequest request) {
        List<String> details = failure.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage()).toList();
        return response(HttpStatus.BAD_REQUEST, "Dữ liệu không hợp lệ", details, request);
    }

    private static ResponseEntity<ErrorResponse> response(HttpStatus status, String message, List<String> details,
                                                          HttpServletRequest request) {
        return ResponseEntity.status(status).body(new ErrorResponse(Instant.now(), status.value(), status.name(),
                message, details, request.getRequestURI()));
    }
}
