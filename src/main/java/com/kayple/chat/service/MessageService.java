package com.kayple.chat.service;

import com.kayple.chat.dto.ChatMessageDto;
import com.kayple.chat.entity.Conversation;
import com.kayple.chat.entity.Message;
import com.kayple.chat.entity.User;
import com.kayple.chat.enums.MessageType;
import com.kayple.chat.repository.ConversationRepository;
import com.kayple.chat.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MessageService {
    
    private final MessageRepository messageRepository;
    private final ConversationRepository conversationRepository;
    private final UserService userService;
    
    public List<ChatMessageDto> getConversationMessages(Long conversationId, int page, int size) {
        List<Message> messages = messageRepository.findByConversationIdOrderByCreatedAtDesc(
                conversationId, 
                PageRequest.of(page, size)
        ).getContent();
        
        return messages.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public Message saveMessage(Long conversationId, Long senderId, String content, MessageType type) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));
        
        User sender = userService.findById(senderId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Message message = Message.builder()
                .conversation(conversation)
                .sender(sender)
                .content(content)
                .messageType(type != null ? type : MessageType.TEXT)
                .isEdited(false)
                .isDeleted(false)
                .build();
        
        message = messageRepository.save(message);
        
        conversation.setLastMessageAt(LocalDateTime.now());
        conversationRepository.save(conversation);
        
        return message;
    }
    
    @Transactional
    public ChatMessageDto saveMessage(ChatMessageDto messageDto) {
        Conversation conversation = conversationRepository.findById(messageDto.getConversationId())
                .orElseThrow(() -> new RuntimeException("Conversation not found"));
        
        User sender = userService.findById(messageDto.getSenderId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Message message = Message.builder()
                .conversation(conversation)
                .sender(sender)
                .content(messageDto.getContent())
                .messageType(messageDto.getMessageType() != null ? messageDto.getMessageType() : MessageType.TEXT)
                .isEdited(false)
                .isDeleted(false)
                .build();
        
        message = messageRepository.save(message);
        
        conversation.setLastMessageAt(LocalDateTime.now());
        conversationRepository.save(conversation);
        
        return convertToDto(message);
    }
    
    public List<ChatMessageDto> getRecentMessages(Long conversationId) {
        List<Message> messages = messageRepository.findTop50ByConversationIdOrderByCreatedAtDesc(conversationId);
        return messages.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    private ChatMessageDto convertToDto(Message message) {
        return ChatMessageDto.builder()
                .id(message.getId())
                .conversationId(message.getConversation().getId())
                .senderId(message.getSender().getId())
                .senderName(message.getSender().getDisplayName() != null ? 
                        message.getSender().getDisplayName() : message.getSender().getUsername())
                .senderAvatar(message.getSender().getAvatarUrl())
                .content(message.getContent())
                .messageType(message.getMessageType())
                .timestamp(message.getCreatedAt())
                .isEdited(message.getIsEdited())
                .build();
    }
}
