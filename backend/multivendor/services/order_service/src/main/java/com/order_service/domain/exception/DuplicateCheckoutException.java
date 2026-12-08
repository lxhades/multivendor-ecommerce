package com.order_service.domain.exception;

/** Cùng người mua và khóa chống trùng đã có một phiên thanh toán. */
public class DuplicateCheckoutException extends RuntimeException {
    public DuplicateCheckoutException(Throwable cause) {
        super("Phiên thanh toán đã tồn tại", cause);
    }
}
