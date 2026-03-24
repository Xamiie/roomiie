package com.roommate.platform.message;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ConversationRepository extends JpaRepository<Conversation, UUID> {

    @Query("SELECT c FROM Conversation c WHERE (c.initiatorId = :user1 AND c.receiverId = :user2) OR (c.initiatorId = :user2 AND c.receiverId = :user1)")
    Optional<Conversation> findByParticipants(@Param("user1") UUID user1, @Param("user2") UUID user2);

    @Query("SELECT c FROM Conversation c WHERE c.initiatorId = :userId OR c.receiverId = :userId")
    Page<Conversation> findUserConversations(@Param("userId") UUID userId, Pageable pageable);

    long countByInitiatorId(UUID initiatorId);
}
