package com.kayple.chat.controller;

import com.kayple.chat.dto.ChatMessageDto;
import com.kayple.chat.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiController {

    private final MessageService messageService;

    @GetMapping("/messages/{conversationId}")
    public ResponseEntity<List<ChatMessageDto>> getMessages(
        @PathVariable Long conversationId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "50") int size
    ) {
        List<ChatMessageDto> messages = messageService.getRecentMessages(conversationId);
        return ResponseEntity.ok(messages);
    }
}
