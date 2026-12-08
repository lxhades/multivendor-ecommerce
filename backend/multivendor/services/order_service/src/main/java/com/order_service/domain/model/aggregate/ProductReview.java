package com.order_service.domain.model.aggregate;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Đánh giá sản phẩm của người mua, gắn với đơn hàng đã giao (chống đánh giá trùng theo order + product). */
public final class ProductReview {
    public static final String DEFAULT_BUYER_NAME = "Người mua";
    public static final int MAX_BUYER_NAME_LENGTH = 255;
    public static final int MAX_COMMENT_LENGTH = 2000;

    private final UUID id;
    private final UUID orderId;
    private final UUID productId;
    private final UUID buyerId;
    private final String buyerName;
    private final int rating;
    private final String comment;
    private final List<String> mediaUrls;
    private final Instant createdAt;
    private final Instant updatedAt;

    private ProductReview(UUID id, UUID orderId, UUID productId, UUID buyerId, String buyerName, int rating,
                          String comment, List<String> mediaUrls, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.orderId = orderId;
        this.productId = productId;
        this.buyerId = buyerId;
        this.buyerName = buyerName;
        this.rating = rating;
        this.comment = comment;
        this.mediaUrls = List.copyOf(mediaUrls);
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /** Tạo đánh giá mới; kiểm tra invariant và chuẩn hóa tên người mua. */
    public static ProductReview create(UUID orderId, UUID productId, UUID buyerId, String buyerName, int rating,
                                       String comment, List<String> mediaUrls, Instant now) {
        if (orderId == null || productId == null || buyerId == null) {
            throw new IllegalArgumentException("orderId, productId và buyerId là bắt buộc");
        }
        if (rating < 1 || rating > 5) throw new IllegalArgumentException("Số sao phải từ 1 đến 5");
        if (comment == null || comment.isBlank() || comment.length() > MAX_COMMENT_LENGTH) {
            throw new IllegalArgumentException("Bình luận không được trống và tối đa 2000 ký tự");
        }
        return new ProductReview(UUID.randomUUID(), orderId, productId, buyerId, normalizeBuyerName(buyerName),
                rating, comment, mediaUrls == null ? List.of() : mediaUrls, now, now);
    }

    /** Dựng lại từ dữ liệu đã lưu (không kiểm tra lại invariant). */
    public static ProductReview restore(UUID id, UUID orderId, UUID productId, UUID buyerId, String buyerName,
                                        int rating, String comment, List<String> mediaUrls,
                                        Instant createdAt, Instant updatedAt) {
        return new ProductReview(id, orderId, productId, buyerId, buyerName, rating, comment,
                mediaUrls == null ? List.of() : mediaUrls, createdAt, updatedAt);
    }

    private static String normalizeBuyerName(String name) {
        if (name == null || name.isBlank()) return DEFAULT_BUYER_NAME;
        String stripped = name.strip();
        return stripped.length() > MAX_BUYER_NAME_LENGTH ? stripped.substring(0, MAX_BUYER_NAME_LENGTH) : stripped;
    }

    public UUID getId() { return id; }
    public UUID getOrderId() { return orderId; }
    public UUID getProductId() { return productId; }
    public UUID getBuyerId() { return buyerId; }
    public String getBuyerName() { return buyerName; }
    public int getRating() { return rating; }
    public String getComment() { return comment; }
    public List<String> getMediaUrls() { return mediaUrls; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
