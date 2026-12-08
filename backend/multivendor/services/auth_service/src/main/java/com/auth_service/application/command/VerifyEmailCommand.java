package com.auth_service.application.command;

public record VerifyEmailCommand(String email, String code) {
}
