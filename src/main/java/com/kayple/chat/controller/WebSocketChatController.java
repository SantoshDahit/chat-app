package com.kayple.chat.controller;

import com.kayple.chat.dto.ChatMessageDto;
import com.kayple.chat.dto.TypingIndicatorDto;
import com.kayple.chat.enums.UserStatus;
import com.kayple.chat.service.ConversationService;
import com.kayple.chat.service.MessageService;
import com.kayple.chat.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
@Slf4j
public class WebSocketChatController {

    private final MessageService messageService;
    private final ConversationService conversationService;
    private final UserService userService;
    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat.send/{conversationId}")
    @SendTo("/topic/conversation/{conversationId}")
    public ChatMessageDto sendMessage(
        @DestinationVariable Long conversationId,
        @Payload ChatMessageDto messageDto
    ) {
        log.info("Received message for conversation {}: {}", conversationId, messageDto.getContent());
        
        messageDto.setConversationId(conversationId);
        ChatMessageDto savedMessage = messageService.saveMessage(messageDto);
        
        log.info("Broadcasting message {} to conversation {}", savedMessage.getId(), conversationId);
        return savedMessage;
    }

    @MessageMapping("/chat.private")
    public void sendPrivateMessage(@Payload ChatMessageDto messageDto) {
        log.info("Received private message from {} to conversation {}", 
            messageDto.getSenderId(), messageDto.getConversationId());
        
        ChatMessageDto savedMessage = messageService.saveMessage(messageDto);
        
        messagingTemplate.convertAndSend(
            "/topic/conversation/" + messageDto.getConversationId(),
            savedMessage
        );
    }

    @MessageMapping("/chat.typing/{conversationId}")
    @SendTo("/topic/typing/{conversationId}")
    public TypingIndicatorDto handleTyping(
        @DestinationVariable Long conversationId,
        @Payload TypingIndicatorDto indicator
    ) {
        log.debug("User {} typing in conversation {}: {}", 
            indicator.getUserId(), conversationId, indicator.isTyping());
        return indicator;
    }

    @MessageMapping("/chat.markRead")
    public void markAsRead(@Payload ChatMessageDto messageDto) {
        conversationService.updateLastReadTime(
            messageDto.getConversationId(),
            messageDto.getSenderId()
        );
        
        log.info("Marked conversation {} as read by user {}", 
            messageDto.getConversationId(), messageDto.getSenderId());
    }

    @MessageMapping("/user.status")
    public void updateUserStatus(@Payload UserStatusUpdate statusUpdate) {
        userService.updateUserStatus(statusUpdate.getUserId(), statusUpdate.getStatus());
        
        messagingTemplate.convertAndSend("/topic/user.status", statusUpdate);
    }

    @lombok.Data
    public static class UserStatusUpdate {
        private Long userId;
        private UserStatus status;
    }
}
