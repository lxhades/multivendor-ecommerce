package com.auth_service.domain.model.enumtype;

import java.util.List;

public enum Role {
    BUYER,
    SELLER,
    ADMIN;

    public List<String> effectiveRoles() {
        return switch (this) {
            case BUYER -> List.of(BUYER.name());
            case SELLER -> List.of(BUYER.name(), SELLER.name());
            // Admin chỉ quản trị sàn, không mua và không bán (ADR 0010).
            case ADMIN -> List.of(ADMIN.name());
        };
    }
}