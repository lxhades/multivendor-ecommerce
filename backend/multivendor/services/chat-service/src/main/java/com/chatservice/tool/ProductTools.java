
package com.chatservice.tool;



import com.chatservice.infrastructure.serviceclient.InventoryServiceClient;
import com.chatservice.infrastructure.serviceclient.ProductServiceClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import tools.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
public class ProductTools {

    private static final Logger log =
            LoggerFactory.getLogger(ProductTools.class);

    private final ProductServiceClient productClient;
    private final InventoryServiceClient inventoryClient;

    public ProductTools(
            ProductServiceClient productClient,
            InventoryServiceClient inventoryClient
    ) {
        this.productClient = productClient;
        this.inventoryClient = inventoryClient;
    }

    // ==========================================
    // SEARCH PRODUCTS
    // ==========================================

    @Tool(description = """
        Tìm kiếm sản phẩm công khai.

        Sử dụng khi người dùng muốn:
        - Tìm sản phẩm theo tên hoặc từ khóa.
        - Lọc theo cửa hàng hoặc danh mục.
        - Lọc theo khoảng giá.
        - Sắp xếp theo giá hoặc độ mới.

        Sort:
        RELEVANCE, NEWEST, PRICE_ASC, PRICE_DESC.

        Page bắt đầu từ 1, size tối đa 48.
        """)
    public JsonNode searchProducts(

            @ToolParam(description = "Tên hoặc từ khóa sản phẩm", required = false)
            String q,

            @ToolParam(description = "UUID cửa hàng", required = false)
            UUID shopId,

            @ToolParam(description = "UUID danh mục", required = false)
            UUID categoryId,

            @ToolParam(description = "Có lấy sản phẩm thuộc danh mục con không", required = false)
            Boolean includeChildren,

            @ToolParam(description = "Giá tối thiểu VND", required = false)
            Long minPrice,

            @ToolParam(description = "Giá tối đa VND", required = false)
            Long maxPrice,

            @ToolParam(description = "RELEVANCE, NEWEST, PRICE_ASC, PRICE_DESC", required = false)
            String sort,

            @ToolParam(description = "Trang bắt đầu từ 1", required = false)
            Integer page,

            @ToolParam(description = "Số sản phẩm mỗi trang", required = false)
            Integer size
    ) {

        log.info("[AI TOOL] searchProducts called | q={}", q);

        JsonNode result = productClient.searchProducts(
                q,
                shopId,
                categoryId,
                includeChildren != null && includeChildren,
                minPrice,
                maxPrice,
                sort,
                page != null ? page : 1,
                size != null ? size : 12
        );

        log.info("[AI TOOL] searchProducts completed");

        return result;
    }

    // ==========================================
    // PRODUCT DETAILS
    // ==========================================

    @Tool(description = """
        Lấy thông tin chi tiết sản phẩm theo productId.

        Sử dụng khi người dùng hỏi về:
        - Thông tin chi tiết sản phẩm.
        - Giá và các biến thể sản phẩm.
        - SKU hoặc thuộc tính của biến thể.
        """)
    public JsonNode getProductDetails(

            @ToolParam(description = "UUID sản phẩm")
            UUID productId
    ) {

        log.info(
                "[AI TOOL] getProductDetails called | productId={}",
                productId
        );

        JsonNode result = productClient.getProduct(productId);

        log.info("[AI TOOL] getProductDetails completed");

        return result;
    }

    // ==========================================
    // CATEGORIES
    // ==========================================

    @Tool(description = """
        Lấy danh sách danh mục sản phẩm công khai.
        Sử dụng khi người dùng hỏi về danh mục sản phẩm.
        """)
    public JsonNode getCategories() {

        log.info("[AI TOOL] getCategories called");

        JsonNode result = productClient.listCategories();

        log.info("[AI TOOL] getCategories completed");

        return result;
    }

    // ==========================================
    // INVENTORY
    // ==========================================

    @Tool(description = """
        Kiểm tra số lượng tồn kho khả dụng của một sản phẩm.

        Sử dụng khi người dùng hỏi:
        - Sản phẩm còn hàng không?
        - Tồn kho của hàng/ sản phẩm?
        - Sản phẩm còn bao nhiêu?
        - Sản phẩm có thể mua được không?
        - Các biến thể của sản phẩm còn hàng không?

        Input là productId, KHÔNG phải variantId.

        Tool sẽ tự động:
        1. Lấy thông tin chi tiết sản phẩm.
        2. Lấy danh sách các biến thể đang hoạt động.
        3. Lấy variantId của từng biến thể.
        4. Gọi Inventory Service để kiểm tra tồn kho từng biến thể.

        Chỉ sử dụng availableQuantity để trả lời người dùng.
        Không tự suy đoán số lượng tồn kho.
        """)
    public ProductInventoryResult checkProductInventory(

            @ToolParam(description = "UUID sản phẩm cần kiểm tra tồn kho")
            UUID productId
    ) {

        if (productId == null) {
            throw new IllegalArgumentException(
                    "Product ID must not be null"
            );
        }

        log.info(
                "[AI TOOL] checkProductInventory called | productId={}",
                productId
        );

        // 1. Lấy chi tiết sản phẩm.
        JsonNode productResponse = productClient.getProduct(productId);

        JsonNode productData = productResponse != null
                ? productResponse.path("data")
                : null;

        if (productData == null
                || productData.isMissingNode()
                || productData.isNull()) {
            throw new IllegalStateException(
                    "Product details not found"
            );
        }

        String productName =
                productData.path("name").asString("");

        // 2. Lấy danh sách biến thể.
        JsonNode variants = productData.path("variants");

        if (!variants.isArray()) {
            throw new IllegalStateException(
                    "Product variants response is invalid"
            );
        }

        List<VariantStock> stockResults = new ArrayList<>();

        // 3. Kiểm tra tồn kho từng biến thể.
        for (JsonNode variant : variants) {

            String variantIdValue =
                    variant.path("id").asString();

            if (variantIdValue == null || variantIdValue.isBlank()) {
                continue;
            }

            UUID variantId = UUID.fromString(variantIdValue);

            String sku = variant.path("sku").asString("");

            String variantName =
                    variant.path("variantName").asString("");

            log.info(
                    "[AI TOOL] Checking variant inventory | variantId={} | sku={}",
                    variantId,
                    sku
            );

            // 4. Gọi Inventory Service.
            InventoryServiceClient.AvailableStock stock =
                    inventoryClient.getAvailableStock(variantId);

            if (stock == null) {

                stockResults.add(
                        new VariantStock(
                                variantId,
                                sku,
                                variantName,
                                null,
                                "UNKNOWN"
                        )
                );

                continue;
            }

            String status = stock.availableQuantity() > 0
                    ? "IN_STOCK"
                    : "OUT_OF_STOCK";

            stockResults.add(
                    new VariantStock(
                            variantId,
                            sku,
                            variantName,
                            stock.availableQuantity(),
                            status
                    )
            );
        }

        log.info(
                "[AI TOOL] checkProductInventory completed | productId={} | variantCount={}",
                productId,
                stockResults.size()
        );

        return new ProductInventoryResult(
                productId,
                productName,
                stockResults
        );
    }

    // ==========================================
    // TOOL RESULT DTO
    // ==========================================

    public record ProductInventoryResult(
            UUID productId,
            String productName,
            List<VariantStock> variants
    ) {
    }

    public record VariantStock(
            UUID variantId,
            String sku,
            String variantName,
            Long availableQuantity,
            String status
    ) {
    }
}
