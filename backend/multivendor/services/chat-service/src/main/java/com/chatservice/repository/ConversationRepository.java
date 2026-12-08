package com.chatservice.repository;

import com.chatservice.model.Conversation;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConversationRepository extends JpaRepository<Conversation, UUID> {

    Optional<Conversation> findByBuyerIdAndShopId(UUID buyerId, UUID shopId);

    /** Khóa cuộc trò chuyện để tin trong cùng cuộc được đánh số đúng thứ tự commit. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Conversation c where c.id = :id")
    Optional<Conversation> findForUpdate(@Param("id") UUID id);

    @Query("select c from Conversation c where c.buyerId = :userId and c.lastMessageAt is not null order by c.lastMessageAt desc")
    List<Conversation> findAsBuyer(@Param("userId") UUID userId, Pageable page);

    @Query("select c from Conversation c where c.sellerId = :userId and c.lastMessageAt is not null order by c.lastMessageAt desc")
    List<Conversation> findAsSeller(@Param("userId") UUID userId, Pageable page);

    @Query("select coalesce(sum(c.buyerUnread), 0) from Conversation c where c.buyerId = :userId")
    long unreadAsBuyer(@Param("userId") UUID userId);

    @Query("select coalesce(sum(c.sellerUnread), 0) from Conversation c where c.sellerId = :userId")
    long unreadAsSeller(@Param("userId") UUID userId);
}
