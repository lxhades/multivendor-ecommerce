package com.chatservice.service;

import com.chatservice.client.ShopClient;
import com.chatservice.dto.ConversationView;
import com.chatservice.dto.MessageView;
import com.chatservice.model.Conversation;
import com.chatservice.model.Message;
import com.chatservice.repository.ConversationRepository;
import com.chatservice.repository.MessageRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
public class MessagingService {
    static final int MAX_PER_MINUTE = 30;
    private static final int MAX_CONVERSATIONS = 100;

    private final ConversationRepository conversations;
    private final MessageRepository messages;
    private final ShopClient shops;

    public MessagingService(ConversationRepository conversations, MessageRepository messages, ShopClient shops) {
        this.conversations = conversations;
        this.messages = messages;
        this.shops = shops;
    }

    /** Không đặt @Transactional: gọi HTTP ngoài transaction và đọc lại được khi hai request cùng tạo. */
    public ConversationView open(UUID buyerId, UUID shopId) {
        var existing = conversations.findByBuyerIdAndShopId(buyerId, shopId);
        if (existing.isPresent()) {
            return ConversationView.of(existing.get(), buyerId);
        }
        ShopClient.Shop shop = shops.get(shopId);
        if (shop.sellerId().equals(buyerId)) {
            throw new MessagingException(HttpStatus.BAD_REQUEST, "Bạn không thể nhắn tin cho cửa hàng của chính mình");
        }
        try {
            return ConversationView.of(conversations.saveAndFlush(
                    new Conversation(buyerId, shopId, shop.sellerId(), shop.name(), Instant.now())), buyerId);
        } catch (DataIntegrityViolationException duplicate) {
            return ConversationView.of(conversations.findByBuyerIdAndShopId(buyerId, shopId).orElseThrow(() -> duplicate), buyerId);
        }
    }

    @Transactional(readOnly = true)
    public List<ConversationView> list(UUID userId, boolean asSeller) {
        var page = PageRequest.of(0, MAX_CONVERSATIONS);
        var found = asSeller ? conversations.findAsSeller(userId, page) : conversations.findAsBuyer(userId, page);
        return found.stream().map(c -> ConversationView.of(c, userId)).toList();
    }

    @Transactional(readOnly = true)
    public ConversationView get(UUID userId, UUID conversationId) {
        return ConversationView.of(requireParticipant(conversations.findById(conversationId).orElse(null), userId), userId);
    }

    /** Có after: tin mới hơn; có before: tin cũ hơn; không có: 50 tin gần nhất. Luôn trả theo thứ tự cũ đến mới. */
    @Transactional(readOnly = true)
    public List<MessageView> messages(UUID userId, UUID conversationId, Long after, Long before) {
        requireParticipant(conversations.findById(conversationId).orElse(null), userId);
        List<Message> found;
        if (after != null) {
            found = messages.findTop100ByConversationIdAndIdGreaterThanOrderByIdAsc(conversationId, after);
        } else {
            found = new ArrayList<>(before != null
                    ? messages.findTop50ByConversationIdAndIdLessThanOrderByIdDesc(conversationId, before)
                    : messages.findTop50ByConversationIdOrderByIdDesc(conversationId));
            Collections.reverse(found);
        }
        return found.stream().map(m -> MessageView.of(m, userId)).toList();
    }

    @Transactional
    public MessageView send(UUID senderId, UUID conversationId, UUID clientId, String content) {
        Conversation conversation = requireParticipant(conversations.findForUpdate(conversationId).orElse(null), senderId);
        var sent = messages.findByConversationIdAndSenderIdAndClientId(conversationId, senderId, clientId);
        if (sent.isPresent()) {
            return MessageView.of(sent.get(), senderId);
        }
        Instant now = Instant.now();
        if (messages.countBySenderIdAndCreatedAtAfter(senderId, now.minus(Duration.ofMinutes(1))) >= MAX_PER_MINUTE) {
            throw new MessagingException(HttpStatus.TOO_MANY_REQUESTS, "Bạn gửi quá nhanh, vui lòng chờ một chút");
        }
        String text = content.strip();
        Message message = messages.save(new Message(conversationId, senderId, clientId, text, now));
        conversation.received(senderId, text, now);
        return MessageView.of(message, senderId);
    }

    @Transactional
    public void markRead(UUID userId, UUID conversationId) {
        requireParticipant(conversations.findForUpdate(conversationId).orElse(null), userId).markRead(userId);
    }

    @Transactional(readOnly = true)
    public Unread unread(UUID userId) {
        return new Unread(conversations.unreadAsBuyer(userId), conversations.unreadAsSeller(userId));
    }

    // Người ngoài cuộc nhận cùng lỗi 404 để không dò được cuộc trò chuyện có tồn tại.
    private static Conversation requireParticipant(Conversation conversation, UUID userId) {
        if (conversation == null || !conversation.hasParticipant(userId)) {
            throw new MessagingException(HttpStatus.NOT_FOUND, "Không tìm thấy cuộc trò chuyện");
        }
        return conversation;
    }

    public record Unread(long buyer, long seller) {
    }
}
