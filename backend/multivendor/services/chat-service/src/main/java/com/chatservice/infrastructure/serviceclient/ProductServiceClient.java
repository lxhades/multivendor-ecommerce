
package com.chatservice.infrastructure.serviceclient;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

import java.util.UUID;

@Component
public class ProductServiceClient {

    private final RestClient productRestClient;

    private static final Logger log =
            LoggerFactory.getLogger(ProductServiceClient.class);

    public ProductServiceClient(RestClient productRestClient) {
        this.productRestClient = productRestClient;
    }

    public JsonNode listProducts(
            UUID shopId,
            UUID categoryId,
            boolean includeChildren
    ) {
        log.info(
                "[PRODUCT CLIENT] Calling listProducts | shopId={} | categoryId={} | includeChildren={}",
                shopId, categoryId, includeChildren
        );

        long start = System.currentTimeMillis();

        try {
            JsonNode result = productRestClient.get()
                    .uri(uriBuilder -> {
                        uriBuilder.path("/api/products");

                        if (shopId != null) {
                            uriBuilder.queryParam("shopId", shopId);
                        }

                        if (categoryId != null) {
                            uriBuilder.queryParam("categoryId", categoryId);
                        }

                        uriBuilder.queryParam("includeChildren", includeChildren);

                        return uriBuilder.build();
                    })
                    .retrieve()
                    .body(JsonNode.class);

            log.info(
                    "[PRODUCT CLIENT] listProducts completed | duration={}ms",
                    System.currentTimeMillis() - start
            );

            return result;

        } catch (Exception e) {
            log.error("[PRODUCT CLIENT] listProducts failed | error={}",
                    e.getMessage(), e);
            throw e;
        }
    }

    public JsonNode searchProducts(
            String q,
            UUID shopId,
            UUID categoryId,
            boolean includeChildren,
            Long minPrice,
            Long maxPrice,
            String sort,
            int page,
            int size
    ) {
        log.info(
                "[PRODUCT CLIENT] Calling searchProducts | q={} | shopId={} | categoryId={} | includeChildren={} | minPrice={} | maxPrice={} | sort={} | page={} | size={}",
                q, shopId, categoryId, includeChildren,
                minPrice, maxPrice, sort, page, size
        );

        long start = System.currentTimeMillis();

        try {
            JsonNode result = productRestClient.get()
                    .uri(uriBuilder -> {
                        uriBuilder.path("/api/products/search");

                        if (q != null && !q.isBlank()) {
                            uriBuilder.queryParam("q", q.strip());
                        }

                        if (shopId != null) {
                            uriBuilder.queryParam("shopId", shopId);
                        }

                        if (categoryId != null) {
                            uriBuilder.queryParam("categoryId", categoryId);
                            uriBuilder.queryParam("includeChildren", includeChildren);
                        }

                        if (minPrice != null) {
                            uriBuilder.queryParam("minPrice", minPrice);
                        }

                        if (maxPrice != null) {
                            uriBuilder.queryParam("maxPrice", maxPrice);
                        }

                        if (sort != null && !sort.isBlank()) {
                            uriBuilder.queryParam("sort", sort);
                        }

                        uriBuilder.queryParam("page", page);
                        uriBuilder.queryParam("size", size);

                        return uriBuilder.build();
                    })
                    .retrieve()
                    .body(JsonNode.class);

            log.info(
                    "[PRODUCT CLIENT] searchProducts completed | duration={}ms",
                    System.currentTimeMillis() - start
            );

            return result;

        } catch (Exception e) {
            log.error("[PRODUCT CLIENT] searchProducts failed | error={}",
                    e.getMessage(), e);
            throw e;
        }
    }

    public JsonNode getProduct(UUID productId) {

        if (productId == null) {
            throw new IllegalArgumentException("Product ID must not be null");
        }

        log.info("[PRODUCT CLIENT] Calling getProduct | productId={}", productId);

        long start = System.currentTimeMillis();

        try {
            JsonNode result = productRestClient.get()
                    .uri("/api/products/{id}", productId)
                    .retrieve()
                    .body(JsonNode.class);

            log.info(
                    "[PRODUCT CLIENT] getProduct completed | duration={}ms",
                    System.currentTimeMillis() - start
            );

            return result;

        } catch (Exception e) {
            log.error("[PRODUCT CLIENT] getProduct failed | productId={} | error={}",
                    productId, e.getMessage(), e);
            throw e;
        }
    }

    public JsonNode listCategories() {

        log.info("[PRODUCT CLIENT] Calling listCategories");

        long start = System.currentTimeMillis();

        try {
            JsonNode result = productRestClient.get()
                    .uri("/categories")
                    .retrieve()
                    .body(JsonNode.class);

            log.info(
                    "[PRODUCT CLIENT] listCategories completed | duration={}ms",
                    System.currentTimeMillis() - start
            );

            return result;

        } catch (Exception e) {
            log.error("[PRODUCT CLIENT] listCategories failed | error={}",
                    e.getMessage(), e);
            throw e;
        }
    }
}
