package com.chatservice.dto;

import com.chatservice.model.Conversation;

import java.time.Instant;
import java.util.UUID;

/** Cuộc trò chuyện nhìn từ phía người đang đăng nhập; không lộ UUID của người bên kia. */
public record ConversationView(UUID id, UUID shopId, String title, String side,
                               String lastMessage, Instant lastMessageAt, int unread) {

    public static ConversationView of(Conversation c, UUID viewerId) {
        boolean buyer = c.getBuyerId().equals(viewerId);
        String title = buyer ? c.getShopName() : "Khách #" + c.getBuyerId().toString().substring(30).toUpperCase();
        return new ConversationView(c.getId(), c.getShopId(), title, buyer ? "BUYER" : "SELLER",
                c.getLastMessage(), c.getLastMessageAt(), buyer ? c.getBuyerUnread() : c.getSellerUnread());
    }
}
