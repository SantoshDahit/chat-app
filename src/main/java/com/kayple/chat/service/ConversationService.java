package com.kayple.chat.service;

import com.kayple.chat.dto.ConversationDto;
import com.kayple.chat.entity.Conversation;
import com.kayple.chat.entity.ConversationParticipant;
import com.kayple.chat.entity.Message;
import com.kayple.chat.entity.User;
import com.kayple.chat.enums.ConversationType;
import com.kayple.chat.enums.ParticipantRole;
import com.kayple.chat.repository.ConversationParticipantRepository;
import com.kayple.chat.repository.ConversationRepository;
import com.kayple.chat.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ConversationService {
    
    private final ConversationRepository conversationRepository;
    private final ConversationParticipantRepository participantRepository;
    private final MessageRepository messageRepository;
    private final UserService userService;
    
    public List<ConversationDto> getUserConversations(Long userId) {
        List<Conversation> conversations = conversationRepository.findByUserIdOrderByLastMessageAtDesc(userId);
        return conversations.stream()
                .map(conv -> convertToDto(conv, userId))
                .collect(Collectors.toList());
    }
    
    @Transactional
    public Conversation createOrGetDirectConversation(Long user1Id, Long user2Id) {
        return conversationRepository.findDirectConversation(ConversationType.DIRECT, user1Id, user2Id)
                .orElseGet(() -> createDirectConversation(user1Id, user2Id));
    }
    
    @Transactional
    public Conversation createDirectConversation(Long user1Id, Long user2Id) {
        User user1 = userService.findById(user1Id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        User user2 = userService.findById(user2Id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Conversation conversation = Conversation.builder()
                .type(ConversationType.DIRECT)
                .createdBy(user1)
                .participants(new ArrayList<>())
                .messages(new ArrayList<>())
                .build();
        
        conversation = conversationRepository.save(conversation);
        
        ConversationParticipant participant1 = ConversationParticipant.builder()
                .conversation(conversation)
                .user(user1)
                .role(ParticipantRole.MEMBER)
                .build();
        
        ConversationParticipant participant2 = ConversationParticipant.builder()
                .conversation(conversation)
                .user(user2)
                .role(ParticipantRole.MEMBER)
                .build();
        
        participantRepository.save(participant1);
        participantRepository.save(participant2);
        
        return conversation;
    }
    
    @Transactional
    public Conversation createGroupConversation(String name, Long creatorId, List<Long> participantIds) {
        User creator = userService.findById(creatorId)
                .orElseThrow(() -> new RuntimeException("Creator not found"));
        
        Conversation conversation = Conversation.builder()
                .type(ConversationType.GROUP)
                .name(name)
                .createdBy(creator)
                .participants(new ArrayList<>())
                .messages(new ArrayList<>())
                .build();
        
        conversation = conversationRepository.save(conversation);
        
        ConversationParticipant creatorParticipant = ConversationParticipant.builder()
                .conversation(conversation)
                .user(creator)
                .role(ParticipantRole.ADMIN)
                .build();
        participantRepository.save(creatorParticipant);
        
        for (Long userId : participantIds) {
            if (!userId.equals(creatorId)) {
                User user = userService.findById(userId)
                        .orElseThrow(() -> new RuntimeException("User not found"));
                
                ConversationParticipant participant = ConversationParticipant.builder()
                        .conversation(conversation)
                        .user(user)
                        .role(ParticipantRole.MEMBER)
                        .build();
                participantRepository.save(participant);
            }
        }
        
        return conversation;
    }
    
    @Transactional
    public void updateLastReadTime(Long conversationId, Long userId) {
        participantRepository.findByConversationIdAndUserId(conversationId, userId)
                .ifPresent(participant -> {
                    participant.setLastReadAt(LocalDateTime.now());
                    participantRepository.save(participant);
                });
    }
    
    private ConversationDto convertToDto(Conversation conversation, Long currentUserId) {
        ConversationDto dto = new ConversationDto();
        dto.setId(conversation.getId());
        dto.setLastMessageAt(conversation.getLastMessageAt());
        
        if (conversation.getType() == ConversationType.DIRECT) {
            User otherUser = conversation.getParticipants().stream()
                    .map(ConversationParticipant::getUser)
                    .filter(u -> !u.getId().equals(currentUserId))
                    .findFirst()
                    .orElse(null);
            
            if (otherUser != null) {
                dto.setOtherUserId(otherUser.getId());
                dto.setOtherUserName(otherUser.getDisplayName() != null ? 
                        otherUser.getDisplayName() : otherUser.getUsername());
                dto.setOtherUserStatus(otherUser.getStatus().toString());
                dto.setName(dto.getOtherUserName());
                dto.setAvatarUrl(otherUser.getAvatarUrl());
            }
        } else {
            dto.setName(conversation.getName());
            dto.setAvatarUrl(conversation.getAvatarUrl());
        }
        
        List<Message> messages = conversation.getMessages();
        if (!messages.isEmpty()) {
            Message lastMessage = messages.get(messages.size() - 1);
            dto.setLastMessage(lastMessage.getContent());
        }
        
        return dto;
    }
}
