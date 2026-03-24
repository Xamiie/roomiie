package com.roommate.platform.integration;

import com.roommate.platform.common.error.SubscriptionException;
import com.roommate.platform.message.MessageService;
import com.roommate.platform.subscription.PlanType;
import com.roommate.platform.subscription.Subscription;
import com.roommate.platform.subscription.SubscriptionRepository;
import com.roommate.platform.user.User;
import com.roommate.platform.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MessageSubscriptionIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MessageService messageService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    private User sender;
    private User receiver;

    @BeforeEach
    void setup() {
        userRepository.deleteAll();
        subscriptionRepository.deleteAll();

        sender = User.builder()
                .email("sender@example.com")
                .password("password123")
                .firstName("Sender")
                .lastName("Smith")
                .country("US")
                .currency("USD")
                .isEmailVerified(true)
                .build();
        userRepository.save(sender);

        receiver = User.builder()
                .email("receiver@example.com")
                .password("password123")
                .firstName("Receiver")
                .lastName("Jones")
                .country("US")
                .currency("USD")
                .isEmailVerified(true)
                .build();
        userRepository.save(receiver);
    }

    @Test
    void shouldAllowSendingMessageOnFreePlanBelowLimit() {
        Subscription sub = Subscription.builder()
                .userId(sender.getId())
                .planType(PlanType.FREE)
                .build();
        subscriptionRepository.save(sub);

        var message = messageService.sendMessage(sender.getId(), receiver.getId(), "Hello!");
        assertThat(message).isNotNull();
        assertThat(message.getContent()).isEqualTo("Hello!");
    }

    @Test
    void shouldBlockSendingMessageOnFreePlanOverLimit() {
        Subscription sub = Subscription.builder()
                .userId(sender.getId())
                .planType(PlanType.FREE)
                .build();
        subscriptionRepository.save(sub);

        // Send 5 messages in 5 different conversations to hit the limit
        for (int i = 0; i < 5; i++) {
            User testRec = User.builder()
                .email("receiver" + i + "@example.com")
                .password("password123")
                .firstName("Receiver" + i)
                .lastName("Jones")
                .country("US")
                .currency("USD")
                .isEmailVerified(true)
                .build();
            userRepository.save(testRec);
            messageService.sendMessage(sender.getId(), testRec.getId(), "Hello " + i);
        }

        // 6th should fail (new conversation)
        User testRec6 = User.builder()
            .email("receiver6@example.com")
            .password("password123")
            .firstName("Receiver6")
            .lastName("Jones")
            .country("US")
            .currency("USD")
            .isEmailVerified(true)
            .build();
        userRepository.save(testRec6);

        SubscriptionException exception = assertThrows(SubscriptionException.class, () -> {
            messageService.sendMessage(sender.getId(), testRec6.getId(), "Hello 6");
        });

        assertThat(exception.getErrorCode()).isEqualTo("SUB_003");
    }
}
