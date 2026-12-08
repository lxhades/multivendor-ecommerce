package com.chatservice.infrastructure.memory;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;


@Repository
@Slf4j
public class RedisChatMemoryRepository implements ChatMemoryRepository {

    private static final String KEY_PREFIX = "ai:chat:memory:";
    private static final TypeReference<List<StoredMessage>> MESSAGE_LIST_TYPE = new TypeReference<>() {};

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final Duration ttl;

    public RedisChatMemoryRepository(
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper,
            @Value("${app.ai.memory.ttl-hours:24}") long ttlHours
    ) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.ttl = Duration.ofHours(Math.max(1, ttlHours));
    }

    @Override
    public List<String> findConversationIds() {
        Set<String> keys = redisTemplate.keys(KEY_PREFIX + "*");
        if (keys == null || keys.isEmpty()) {
            return List.of();
        }
        return keys.stream()
                .map(key -> key.substring(KEY_PREFIX.length()))
                .toList();
    }

    @Override
    public List<Message> findByConversationId(String conversationId) {
        String raw = redisTemplate.opsForValue().get(KEY_PREFIX + conversationId);
        if (raw == null || raw.isBlank()) {
            return List.of();
        }

        List<StoredMessage> stored = objectMapper.readValue(raw, MESSAGE_LIST_TYPE);
        if (stored == null || stored.isEmpty()) {
            return List.of();
        }

        List<Message> messages = new ArrayList<>(stored.size());
        for (StoredMessage item : stored) {
            messages.add(toSpringMessage(item));
        }
        return messages;
    }

    @Override
    public void saveAll(String conversationId, List<Message> messages) {
        String key = KEY_PREFIX + conversationId;
        if (messages == null || messages.isEmpty()) {
            redisTemplate.delete(key);
            return;
        }

        List<StoredMessage> stored = messages.stream()
                .map(msg -> new StoredMessage(msg.getMessageType().name(), msg.getText()))
                .toList();

        String json = objectMapper.writeValueAsString(stored);
        redisTemplate.opsForValue().set(key, json, ttl);
    }

    @Override
    public void deleteByConversationId(String conversationId) {
        redisTemplate.delete(KEY_PREFIX + conversationId);
    }

    private Message toSpringMessage(StoredMessage stored) {
        MessageType type = MessageType.valueOf(stored.role());
        String content = stored.content() == null ? "" : stored.content();
        return switch (type) {
            case USER -> new UserMessage(content);
            case ASSISTANT -> new AssistantMessage(content);
            case SYSTEM -> new SystemMessage(content);
            default -> {
                log.debug("Unsupported message type '{}' in Redis memory, mapping as USER", type);
                yield new UserMessage(content);
            }
        };
    }

    public record StoredMessage(String role, String content) {}
}
