package com.payment_service.adapter.out.gateway;

import com.common.exception.DomainException;
import com.common.exception.ErrorCode;
import com.payment_service.application.port.MockGatewaySimulator;
import com.payment_service.application.port.PaymentGateway;
import com.payment_service.domain.model.PaymentProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Cổng giả lập để chạy trọn vòng đời khi chưa có VNPAY. Ký HMAC-SHA512 giống VNPAY.
 * Ai có đường dẫn đều tự bấm "thành công" được, nên phải tắt khi chạy thật.
 */
@Component
@ConditionalOnProperty(name = "payment.mock.enabled", havingValue = "true")
class MockPaymentGateway implements PaymentGateway, MockGatewaySimulator {
    private final String publicUrl;
    private final byte[] secret;

    MockPaymentGateway(@Value("${payment.public-url}") String publicUrl,
                       @Value("${payment.mock.secret:}") String secret) {
        this.publicUrl = publicUrl;
        // Không cấu hình thì sinh khóa ngẫu nhiên cho lần chạy này, để không có khóa nằm trong mã nguồn.
        this.secret = (secret.isBlank() ? UUID.randomUUID().toString() : secret).getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public PaymentProvider provider() {
        return PaymentProvider.MOCK;
    }

    @Override
    public String paymentUrl(UUID attemptId, long amount, Instant expiresAt) {
        Map<String, String> parameters = new LinkedHashMap<>();
        parameters.put("ref", attemptId.toString());
        parameters.put("amount", Long.toString(amount));
        parameters.put("signature", sign(parameters));
        return publicUrl + "/api/payments/mock/checkout?" + query(parameters);
    }

    @Override
    public Request read(Map<String, String> parameters) {
        verifySignature(parameters);
        return new Request(parse(parameters.get("ref")), parseAmount(parameters.get("amount")));
    }

    @Override
    public String callbackUrl(UUID attemptId, long amount, boolean success) {
        Map<String, String> parameters = new LinkedHashMap<>();
        parameters.put("ref", attemptId.toString());
        parameters.put("amount", Long.toString(amount));
        parameters.put("result", success ? "SUCCESS" : "FAILED");
        parameters.put("transaction", "MOCK-" + attemptId.toString().substring(0, 8));
        parameters.put("signature", sign(parameters));
        return publicUrl + "/api/payments/callback/mock?" + query(parameters);
    }

    @Override
    public Result verify(Map<String, String> parameters) {
        verifySignature(parameters);
        String result = parameters.get("result");
        if (!"SUCCESS".equals(result) && !"FAILED".equals(result)) {
            throw new DomainException(ErrorCode.PAYMENT_CALLBACK_INVALID);
        }
        return new Result(parse(parameters.get("ref")), "SUCCESS".equals(result), parameters.get("transaction"),
                parseAmount(parameters.get("amount")));
    }

    private void verifySignature(Map<String, String> parameters) {
        Map<String, String> signed = new LinkedHashMap<>(parameters);
        String signature = signed.remove("signature");
        if (signature == null || !MessageDigest.isEqual(sign(signed).getBytes(StandardCharsets.UTF_8),
                signature.getBytes(StandardCharsets.UTF_8))) {
            throw new DomainException(ErrorCode.PAYMENT_CALLBACK_INVALID);
        }
    }

    private String sign(Map<String, String> parameters) {
        try {
            Mac mac = Mac.getInstance("HmacSHA512");
            mac.init(new SecretKeySpec(secret, "HmacSHA512"));
            return HexFormat.of().formatHex(mac.doFinal(query(new TreeMap<>(parameters)).getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException(ex);
        }
    }

    // Mọi giá trị chỉ gồm chữ, số và dấu gạch nối nên không cần mã hóa URL.
    private static String query(Map<String, String> parameters) {
        return parameters.entrySet().stream().map(entry -> entry.getKey() + "=" + entry.getValue())
                .collect(Collectors.joining("&"));
    }

    private static UUID parse(String value) {
        if (value == null) {
            throw new DomainException(ErrorCode.PAYMENT_CALLBACK_INVALID);
        }
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException ex) {
            throw new DomainException(ErrorCode.PAYMENT_CALLBACK_INVALID, ex);
        }
    }

    private static long parseAmount(String value) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException ex) {
            throw new DomainException(ErrorCode.PAYMENT_CALLBACK_INVALID, ex);
        }
    }
}
