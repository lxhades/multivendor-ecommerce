package com.auth_service.application.command;

public record UpdateProfileCommand(String userId, String fullName, String phone, String avatarUrl) {
}
