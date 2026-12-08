package com.chatservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class ProductServiceConfig {

    @Bean
    public RestClient productRestClient(
            @Value("${product-service.base-url}") String baseUrl
    ) {
        SimpleClientHttpRequestFactory requestFactory =
                new SimpleClientHttpRequestFactory();

        // Thời gian tối đa để thiết lập kết nối
        requestFactory.setConnectTimeout(Duration.ofSeconds(5));

        // Thời gian tối đa chờ Product Service phản hồi
        requestFactory.setReadTimeout(Duration.ofSeconds(20));

        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }

    @Bean
    public RestClient inventoryRestClient(
            @Value("${inventory-service.base-url}") String baseUrl
    ) {
        SimpleClientHttpRequestFactory requestFactory =
                new SimpleClientHttpRequestFactory();

        // Thời gian tối đa để thiết lập kết nối
        requestFactory.setConnectTimeout(Duration.ofSeconds(5));

        // Thời gian tối đa chờ Product Service phản hồi
        requestFactory.setReadTimeout(Duration.ofSeconds(20));

        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }
}
