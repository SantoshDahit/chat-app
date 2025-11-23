package com.kayple.chat.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TypingIndicatorDto {
    private Long conversationId;
    private Long userId;
    private String username;
    private boolean isTyping;
}
