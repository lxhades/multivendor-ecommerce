package com.chatservice.service;

import org.springframework.http.HttpStatus;

public class MessagingException extends RuntimeException {
    private final HttpStatus status;

    public MessagingException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus status() {
        return status;
    }
}
