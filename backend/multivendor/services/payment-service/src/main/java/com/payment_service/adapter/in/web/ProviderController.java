package com.payment_service.adapter.in.web;

import com.payment_service.application.port.MockGatewaySimulator;
import com.payment_service.application.usecase.HandleProviderCallbackUseCase;
import com.payment_service.domain.model.PaymentProvider;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/** Các đường dẫn trình duyệt đi qua, không có token: bảo vệ bằng chữ ký. */
@RestController
@RequestMapping("/api/payments")
class ProviderController {
    private final HandleProviderCallbackUseCase callbacks;
    private final ObjectProvider<MockGatewaySimulator> mock;
    private final String frontendUrl;

    ProviderController(HandleProviderCallbackUseCase callbacks, ObjectProvider<MockGatewaySimulator> mock,
                       @Value("${payment.frontend-url}") String frontendUrl) {
        this.callbacks = callbacks;
        this.mock = mock;
        this.frontendUrl = frontendUrl;
    }

    @GetMapping(value = "/mock/checkout", produces = MediaType.TEXT_HTML_VALUE + ";charset=UTF-8")
    ResponseEntity<String> page(@RequestParam Map<String, String> parameters) {
        MockGatewaySimulator simulator = mock.getIfAvailable();
        if (simulator == null) {
            return ResponseEntity.notFound().build();
        }
        var request = simulator.read(parameters);
        // Chỉ chèn số và URL do server tạo, không chèn chuỗi người dùng gửi lên.
        String html = """
                <!doctype html><html lang="vi"><head><meta charset="utf-8">
                <meta name="viewport" content="width=device-width,initial-scale=1"><title>Cổng thanh toán giả lập</title>
                <style>body{font-family:system-ui,sans-serif;background:#f6f4fa;display:grid;place-items:center;min-height:100vh;margin:0}
                main{background:#fff;padding:32px;border-radius:16px;width:min(320px,80vw);text-align:center}
                a{display:block;padding:14px;border-radius:10px;margin-top:12px;text-decoration:none;font-weight:700}
                .ok{background:#542a78;color:#fff}.no{border:1px solid #ccc;color:#333}b{display:block;font-size:28px}</style></head>
                <body><main><h1>Cổng thanh toán giả lập</h1><p>Chỉ dùng để thử, không trừ tiền thật.</p><b>%s đ</b>
                <a class="ok" href="%s">Thanh toán thành công</a><a class="no" href="%s">Thanh toán thất bại</a></main></body></html>
                """.formatted(NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN")).format(request.amount()),
                escape(simulator.callbackUrl(request.attemptId(), request.amount(), true)),
                escape(simulator.callbackUrl(request.attemptId(), request.amount(), false)));
        return ResponseEntity.ok().header("Cache-Control", "no-store").body(html);
    }

    @GetMapping("/callback/mock")
    ResponseEntity<Void> mockCallback(@RequestParam Map<String, String> parameters) {
        UUID checkoutId = callbacks.execute(PaymentProvider.MOCK, parameters);
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(frontendUrl + "/payment/result?checkoutId=" + checkoutId)).build();
    }

    private static String escape(String value) {
        return value.replace("&", "&amp;");
    }
}
