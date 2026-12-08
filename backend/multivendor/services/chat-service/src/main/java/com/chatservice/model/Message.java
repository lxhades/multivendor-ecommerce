package com.chatservice.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "messages")
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private UUID conversationId;
    private UUID senderId;
    private UUID clientId;
    private String content;
    private Instant createdAt;

    protected Message() {
    }

    public Message(UUID conversationId, UUID senderId, UUID clientId, String content, Instant now) {
        this.conversationId = conversationId;
        this.senderId = senderId;
        this.clientId = clientId;
        this.content = content;
        this.createdAt = now;
    }

    public Long getId() { return id; }
    public UUID getSenderId() { return senderId; }
    public UUID getClientId() { return clientId; }
    public String getContent() { return content; }
    public Instant getCreatedAt() { return createdAt; }
}
