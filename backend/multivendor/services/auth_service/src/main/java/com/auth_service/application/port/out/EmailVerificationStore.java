package com.auth_service.application.port.out;

import com.auth_service.domain.model.vo.Email;

import java.time.Duration;

/** Lưu mã OTP xác thực email tạm thời (có hạn dùng và giới hạn số lần thử). */
public interface EmailVerificationStore {

    enum VerifyOutcome {OK, INVALID, TOO_MANY_ATTEMPTS}

    /** Lưu mã mới, ghi đè mã cũ và xóa bộ đếm số lần thử. */
    void issue(Email email, String code, Duration ttl);

    VerifyOutcome verify(Email email, String code);

    /** Trả false nếu vừa gửi mã trong khoảng chờ. */
    boolean tryAcquireResendSlot(Email email, Duration cooldown);

    void clear(Email email);
}
