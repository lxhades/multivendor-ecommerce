package com.order_service.adapter.out.http;

import com.order_service.application.settlement.port.ShopPayoutInfoPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

@Component
public class ShopPayoutInfoHttpAdapter implements ShopPayoutInfoPort {

    private final RestClient client;
    private final ObjectMapper mapper;

    public ShopPayoutInfoHttpAdapter(RestClient.Builder builder,
                                     ObjectMapper mapper,
                                     @Value("${services.product.base-url}") String baseUrl) {
        this.client = builder.baseUrl(baseUrl).build();
        this.mapper = mapper;
    }

    @Override
    public ShopPayoutInfo fetch(UUID shopId) {
        if (!(SecurityContextHolder.getContext().getAuthentication() instanceof JwtAuthenticationToken admin)) {
            throw new IllegalStateException("Thiếu thông tin xác thực của admin");
        }
        String body = client.get()
                .uri("/api/shops/admin/{shopId}", shopId)
                .headers(h -> h.setBearerAuth(admin.getToken().getTokenValue()))
                .retrieve()
                .body(String.class);
        JsonNode data = mapper.readTree(body).path("data");
        if (data.isMissingNode() || data.isNull()) {
            throw new IllegalStateException("Phản hồi thông tin cửa hàng rỗng");
        }

        UUID sellerId = UUID.fromString(data.path("sellerId").asString());
        String shopName = data.path("name").asString();
        JsonNode business = data.path("business");
        if (business.isObject() && !business.path("bankAccountNumber").asString("").isBlank()) {
            return new ShopPayoutInfo(sellerId, shopName, business.path("bankName").asString(),
                    business.path("bankAccountNumber").asString(), business.path("bankAccountName").asString());
        }

        String legacy = data.path("bankDetails").asString("");
        if (legacy.isBlank()) {
            throw new IllegalArgumentException("Shop chưa có thông tin ngân hàng");
        }
        JsonNode bank = mapper.readTree(legacy);
        return new ShopPayoutInfo(sellerId, shopName, bank.path("bankCode").asString(""),
                bank.path("accountNumber").asString(""), bank.path("accountName").asString(""));
    }
}
