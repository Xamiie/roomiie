package com.roommate.platform.message;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, UUID> {
    Page<Message> findByConversationIdOrderBySentAtDesc(UUID conversationId, Pageable pageable);

    @Query("SELECT COUNT(DISTINCT m.conversationId) FROM Message m WHERE m.senderId = :senderId")
    long countConversationsInitiatedBy(@Param("senderId") UUID senderId);
}
