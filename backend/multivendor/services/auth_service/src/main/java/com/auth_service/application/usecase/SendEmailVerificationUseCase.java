package com.auth_service.application.usecase;

import com.auth_service.application.port.out.EmailVerificationStore;
import com.auth_service.application.port.out.NotificationSender;
import com.auth_service.domain.model.aggregate.User;
import com.auth_service.domain.model.vo.Email;
import com.common.exception.DomainException;
import com.common.exception.ErrorCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;

/** Sinh OTP, lưu tạm và gửi qua email. Dùng khi đăng ký và khi gửi lại mã. */
@Service
public class SendEmailVerificationUseCase {

    private final EmailVerificationStore store;
    private final NotificationSender notificationSender;
    private final Duration otpTtl;
    private final Duration resendCooldown;
    private final SecureRandom random = new SecureRandom();

    public SendEmailVerificationUseCase(
            EmailVerificationStore store,
            NotificationSender notificationSender,
            @Value("${auth.email-verification.otp-ttl-seconds:600}") long otpTtlSeconds,
            @Value("${auth.email-verification.resend-cooldown-seconds:60}") long resendCooldownSeconds) {
        this.store = store;
        this.notificationSender = notificationSender;
        this.otpTtl = Duration.ofSeconds(otpTtlSeconds);
        this.resendCooldown = Duration.ofSeconds(resendCooldownSeconds);
    }

    /** Gửi mã cho user chưa xác thực. Lỗi gửi mail được ném lại sau khi nhả khoảng chờ. */
    public void send(User user) {
        if (user.isEmailVerified()) {
            throw new DomainException(ErrorCode.EMAIL_ALREADY_VERIFIED);
        }
        Email email = user.getEmail();
        if (!store.tryAcquireResendSlot(email, resendCooldown)) {
            throw new DomainException(ErrorCode.OTP_RESEND_TOO_SOON);
        }
        String code = String.format("%06d", random.nextInt(1_000_000));
        try {
            store.issue(email, code, otpTtl);
            notificationSender.sendEmailVerificationCode(email.getValue(), code);
        } catch (RuntimeException e) {
            store.clear(email);
            throw e;
        }
    }
}
