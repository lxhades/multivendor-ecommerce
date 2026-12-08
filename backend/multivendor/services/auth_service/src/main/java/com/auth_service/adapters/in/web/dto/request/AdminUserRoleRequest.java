package com.auth_service.adapters.in.web.dto.request;

import com.auth_service.domain.model.enumtype.Role;
import jakarta.validation.constraints.NotNull;

public record AdminUserRoleRequest(@NotNull Role role) {}
