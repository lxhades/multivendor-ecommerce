package com.chatservice.infrastructure.serviceclient;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

import java.util.UUID;

@Component
public class InventoryServiceClient {

    private static final Logger log =
            LoggerFactory.getLogger(InventoryServiceClient.class);

    private final RestClient inventoryRestClient;

    public InventoryServiceClient(
            RestClient inventoryRestClient
    ) {
        this.inventoryRestClient = inventoryRestClient;
    }


    public AvailableStock getAvailableStock(UUID variantId) {

        if (variantId == null) {
            throw new IllegalArgumentException(
                    "Variant ID must not be null"
            );
        }

        log.info(
                "[INVENTORY CLIENT] Calling getAvailableStock | variantId={}",
                variantId
        );

        long start = System.currentTimeMillis();

        try {
            JsonNode response = inventoryRestClient.get()
                    .uri("/api/inventories/variant/{variantId}", variantId)
                    .retrieve()
                    .body(JsonNode.class);

            JsonNode data = response != null
                    ? response.path("data")
                    : null;

            if (data == null
                    || data.isMissingNode()
                    || data.isNull()) {
                throw new IllegalStateException(
                        "Inventory response has no data"
                );
            }

            String returnedVariantId =
                    data.path("variantId").asString();

            long availableQuantity =
                    data.path("availableQuantity").asLong(-1);

            if (!variantId.toString().equals(returnedVariantId)
                    || availableQuantity < 0) {
                throw new IllegalStateException(
                        "Invalid inventory response"
                );
            }

            log.info(
                    "[INVENTORY CLIENT] getAvailableStock completed | variantId={} | availableQuantity={} | duration={}ms",
                    variantId,
                    availableQuantity,
                    System.currentTimeMillis() - start
            );

            return new AvailableStock(
                    UUID.fromString(returnedVariantId),
                    availableQuantity
            );

        } catch (HttpClientErrorException.NotFound e) {

            log.warn(
                    "[INVENTORY CLIENT] Inventory not found | variantId={}",
                    variantId
            );

            return null;

        } catch (Exception e) {

            log.error(
                    "[INVENTORY CLIENT] getAvailableStock failed | variantId={} | error={}",
                    variantId,
                    e.getMessage(),
                    e
            );

            throw e;
        }
    }

    public record AvailableStock(
            UUID variantId,
            long availableQuantity
    ) {
    }
}
