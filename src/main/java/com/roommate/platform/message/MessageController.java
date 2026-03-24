package com.roommate.platform.message;

import com.roommate.platform.user.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @PostMapping("/{receiverId}")
    public ResponseEntity<Message> sendMessage(
            @AuthenticationPrincipal CustomUserDetailsService.CustomUserDetails userDetails,
            @PathVariable UUID receiverId,
            @RequestBody String content) {
        Message message = messageService.sendMessage(userDetails.getId(), receiverId, content);
        return ResponseEntity.status(HttpStatus.CREATED).body(message);
    }

    @GetMapping("/conversations")
    public ResponseEntity<Page<Conversation>> getUserConversations(
            @AuthenticationPrincipal CustomUserDetailsService.CustomUserDetails userDetails,
            Pageable pageable) {
        return ResponseEntity.ok(messageService.getUserConversations(userDetails.getId(), pageable));
    }

    @GetMapping("/conversations/{conversationId}")
    public ResponseEntity<Page<Message>> getMessagesInConversation(
            @AuthenticationPrincipal CustomUserDetailsService.CustomUserDetails userDetails,
            @PathVariable UUID conversationId,
            Pageable pageable) {
        // Simple demonstration. In a real system, verify the caller belongs to the conversation.
        return ResponseEntity.ok(messageService.getMessages(conversationId, pageable));
    }
}
