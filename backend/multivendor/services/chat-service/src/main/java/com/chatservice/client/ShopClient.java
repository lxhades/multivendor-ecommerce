package com.chatservice.client;

import com.chatservice.service.MessagingException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.UUID;

/** Đọc cửa hàng đang hoạt động từ product_service (chỉ đọc). */
@Component
public class ShopClient {
    private final RestClient client;

    public ShopClient(@Qualifier("productRestClient") RestClient client) {
        this.client = client;
    }

    public Shop get(UUID shopId) {
        try {
            Envelope body = client.get().uri("/shops/{id}", shopId).retrieve().body(Envelope.class);
            if (body == null || body.data() == null || body.data().sellerId() == null) {
                throw unavailable();
            }
            return body.data();
        } catch (HttpClientErrorException.NotFound missing) {
            throw new MessagingException(HttpStatus.NOT_FOUND, "Cửa hàng không tồn tại hoặc đang ngừng hoạt động");
        } catch (RestClientException failure) {
            throw unavailable();
        }
    }

    private static MessagingException unavailable() {
        return new MessagingException(HttpStatus.SERVICE_UNAVAILABLE, "Chưa kiểm tra được cửa hàng, vui lòng thử lại");
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Shop(UUID id, UUID sellerId, String name) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Envelope(Shop data) {
    }
}
