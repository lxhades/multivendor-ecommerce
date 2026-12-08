package com.chatservice.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "conversations")
public class Conversation {
    @Id
    private UUID id;
    private UUID buyerId;
    private UUID shopId;
    private UUID sellerId;
    private String shopName;
    private String lastMessage;
    private Instant lastMessageAt;
    private int buyerUnread;
    private int sellerUnread;
    private Instant createdAt;

    protected Conversation() {
    }

    public Conversation(UUID buyerId, UUID shopId, UUID sellerId, String shopName, Instant now) {
        this.id = UUID.randomUUID();
        this.buyerId = buyerId;
        this.shopId = shopId;
        this.sellerId = sellerId;
        this.shopName = shopName;
        this.createdAt = now;
    }

    public boolean hasParticipant(UUID userId) {
        return buyerId.equals(userId) || sellerId.equals(userId);
    }

    /** Ghi tin cuối và tăng số chưa đọc của bên còn lại. */
    public void received(UUID senderId, String content, Instant now) {
        lastMessage = content.length() > 200 ? content.substring(0, 200) : content;
        lastMessageAt = now;
        if (buyerId.equals(senderId)) {
            sellerUnread++;
        } else {
            buyerUnread++;
        }
    }

    public void markRead(UUID readerId) {
        if (buyerId.equals(readerId)) {
            buyerUnread = 0;
        } else {
            sellerUnread = 0;
        }
    }

    public UUID getId() { return id; }
    public UUID getBuyerId() { return buyerId; }
    public UUID getShopId() { return shopId; }
    public UUID getSellerId() { return sellerId; }
    public String getShopName() { return shopName; }
    public String getLastMessage() { return lastMessage; }
    public Instant getLastMessageAt() { return lastMessageAt; }
    public int getBuyerUnread() { return buyerUnread; }
    public int getSellerUnread() { return sellerUnread; }
}
