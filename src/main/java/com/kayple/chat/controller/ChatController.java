package com.kayple.chat.controller;

import com.kayple.chat.dto.ConversationDto;
import com.kayple.chat.entity.Conversation;
import com.kayple.chat.entity.User;
import com.kayple.chat.security.CustomUserDetails;
import com.kayple.chat.service.ConversationService;
import com.kayple.chat.service.MessageService;
import com.kayple.chat.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class ChatController {

    private final ConversationService conversationService;
    private final MessageService messageService;
    private final UserService userService;

    @GetMapping("/chat")
    public String chatPage(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        try {
            if (userDetails == null || userDetails.getUser() == null) {
                return "redirect:/login";
            }
            
            Long userId = userDetails.getId();
            
            List<ConversationDto> conversations = conversationService.getUserConversations(userId);
            List<User> allUsers = userService.findAllUsers();
            allUsers.removeIf(u -> u.getId().equals(userId));
            
            model.addAttribute("conversations", conversations != null ? conversations : List.of());
            model.addAttribute("users", allUsers != null ? allUsers : List.of());
            model.addAttribute("currentUser", userDetails.getUser());
            
            return "chat";
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "Error loading chat: " + e.getMessage());
            return "error";
        }
    }

    @GetMapping("/chat/{conversationId}")
    public String openConversation(
        @PathVariable Long conversationId,
        @AuthenticationPrincipal CustomUserDetails userDetails,
        Model model
    ) {
        Long userId = userDetails.getId();
        
        List<ConversationDto> conversations = conversationService.getUserConversations(userId);
        List<User> allUsers = userService.findAllUsers();
        allUsers.removeIf(u -> u.getId().equals(userId));
        
        model.addAttribute("conversations", conversations);
        model.addAttribute("users", allUsers);
        model.addAttribute("currentUser", userDetails.getUser());
        model.addAttribute("activeConversationId", conversationId);
        
        return "chat";
    }

    @PostMapping("/conversation/direct")
    @ResponseBody
    public Conversation createDirectConversation(
        @RequestParam Long recipientId,
        @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return conversationService.createDirectConversation(userDetails.getId(), recipientId);
    }

    @PostMapping("/conversation/group")
    @ResponseBody
    public Conversation createGroupConversation(
        @RequestParam String name,
        @RequestParam List<Long> participantIds,
        @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        participantIds.add(userDetails.getId());
        return conversationService.createGroupConversation(name, userDetails.getId(), participantIds);
    }
}
