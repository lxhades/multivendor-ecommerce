package com.product_service.domain.model.enumtype;

/**
 * PENDING: vừa đăng ký, chờ admin duyệt. REJECTED: admin từ chối, seller sửa hồ sơ rồi nộp lại.
 * Chỉ ACTIVE mới được bán hàng và hiển thị công khai.
 */
public enum ShopStatus {PENDING, REJECTED, ACTIVE, SUSPENDED, CLOSED, BANNED}
