package com.auth_service.infrastructure.persistence.redis;

import com.auth_service.application.port.out.EmailVerificationStore;
import com.auth_service.application.port.out.RefreshTokenHasher;
import com.auth_service.domain.model.vo.Email;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.List;

@Repository
public class RedisEmailVerificationStore implements EmailVerificationStore {

    private static final String OTP_PREFIX = "email_verify:otp:";
    private static final String ATTEMPTS_PREFIX = "email_verify:attempts:";
    private static final String COOLDOWN_PREFIX = "email_verify:cooldown:";

    private final StringRedisTemplate redis;
    private final RefreshTokenHasher hasher;
    private final int maxAttempts;

    public RedisEmailVerificationStore(
            StringRedisTemplate redis,
            RefreshTokenHasher hasher,
            @Value("${auth.email-verification.max-attempts:5}") int maxAttempts) {
        this.redis = redis;
        this.hasher = hasher;
        this.maxAttempts = maxAttempts;
    }

    @Override
    public void issue(Email email, String code, Duration ttl) {
        redis.opsForValue().set(OTP_PREFIX + email.getValue(), digest(email, code), ttl);
        redis.delete(ATTEMPTS_PREFIX + email.getValue());
    }

    @Override
    public VerifyOutcome verify(Email email, String code) {
        String otpKey = OTP_PREFIX + email.getValue();
        String attemptsKey = ATTEMPTS_PREFIX + email.getValue();

        String stored = redis.opsForValue().get(otpKey);
        if (stored == null) {
            return VerifyOutcome.INVALID;
        }

        Long attempts = redis.opsForValue().increment(attemptsKey);
        if (attempts != null && attempts == 1L) {
            Long ttl = redis.getExpire(otpKey);
            redis.expire(attemptsKey, Duration.ofSeconds(ttl == null || ttl <= 0 ? 600 : ttl));
        }
        if (attempts != null && attempts > maxAttempts) {
            redis.delete(List.of(otpKey, attemptsKey));
            return VerifyOutcome.TOO_MANY_ATTEMPTS;
        }

        boolean match = MessageDigest.isEqual(
                stored.getBytes(StandardCharsets.UTF_8),
                digest(email, code).getBytes(StandardCharsets.UTF_8));
        if (!match) {
            return VerifyOutcome.INVALID;
        }
        redis.delete(List.of(otpKey, attemptsKey));
        return VerifyOutcome.OK;
    }

    @Override
    public boolean tryAcquireResendSlot(Email email, Duration cooldown) {
        return Boolean.TRUE.equals(
                redis.opsForValue().setIfAbsent(COOLDOWN_PREFIX + email.getValue(), "1", cooldown));
    }

    @Override
    public void clear(Email email) {
        redis.delete(List.of(
                OTP_PREFIX + email.getValue(),
                ATTEMPTS_PREFIX + email.getValue(),
                COOLDOWN_PREFIX + email.getValue()));
    }

    private String digest(Email email, String code) {
        return hasher.hash(email.getValue() + ":" + code);
    }
}
