package com.chatservice.repository;

import com.chatservice.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, Long> {

    Optional<Message> findByConversationIdAndSenderIdAndClientId(UUID conversationId, UUID senderId, UUID clientId);

    List<Message> findTop50ByConversationIdOrderByIdDesc(UUID conversationId);

    List<Message> findTop50ByConversationIdAndIdLessThanOrderByIdDesc(UUID conversationId, Long id);

    List<Message> findTop100ByConversationIdAndIdGreaterThanOrderByIdAsc(UUID conversationId, Long id);

    long countBySenderIdAndCreatedAtAfter(UUID senderId, Instant since);
}
