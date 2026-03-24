package com.roommate.platform.message;

import com.roommate.platform.common.error.SubscriptionException;
import com.roommate.platform.subscription.PlanType;
import com.roommate.platform.subscription.Subscription;
import com.roommate.platform.subscription.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;
    private final ConversationRepository conversationRepository;
    private final SubscriptionRepository subscriptionRepository;

    @Transactional
    public Message sendMessage(UUID senderId, UUID receiverId, String content) {
        Conversation conversation = conversationRepository.findByParticipants(senderId, receiverId)
                .orElse(null);

        boolean isNewConversation = false;
        if (conversation == null) {
            isNewConversation = true;
        }

        // Enforce Subscription Limits
        Subscription subscription = subscriptionRepository.findByUserId(senderId)
                .orElse(Subscription.builder().planType(PlanType.FREE).build());

        if (subscription.getPlanType() == PlanType.FREE) {
            if (isNewConversation) {
                long initiatedCount = conversationRepository.countByInitiatorId(senderId);
                if (initiatedCount >= 5) {
                    throw new SubscriptionException("SUB_003", "Free plan users can only initiate 5 conversations in a lifetime.");
                }
            }
        }

        if (conversation == null) {
            conversation = Conversation.builder()
                    .initiatorId(senderId)
                    .receiverId(receiverId)
                    .build();
            conversation = conversationRepository.save(conversation);
        } else {
            conversation.setUpdatedAt(OffsetDateTime.now());
            conversation = conversationRepository.save(conversation);
        }

        Message message = Message.builder()
                .senderId(senderId)
                .receiverId(receiverId)
                .conversationId(conversation.getId())
                .content(content)
                .build();

        return messageRepository.save(message);
    }

    @Transactional(readOnly = true)
    public Page<Message> getMessages(UUID conversationId, Pageable pageable) {
        return messageRepository.findByConversationIdOrderBySentAtDesc(conversationId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Conversation> getUserConversations(UUID userId, Pageable pageable) {
        return conversationRepository.findUserConversations(userId, pageable);
    }
}
