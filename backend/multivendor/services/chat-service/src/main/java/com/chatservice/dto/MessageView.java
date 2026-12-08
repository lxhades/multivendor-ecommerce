package com.chatservice.dto;

import com.chatservice.model.Message;

import java.time.Instant;
import java.util.UUID;

public record MessageView(long id, boolean mine, UUID clientId, String content, Instant createdAt) {

    public static MessageView of(Message m, UUID viewerId) {
        boolean mine = m.getSenderId().equals(viewerId);
        return new MessageView(m.getId(), mine, mine ? m.getClientId() : null, m.getContent(), m.getCreatedAt());
    }
}
