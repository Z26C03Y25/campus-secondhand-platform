package com.example.campussecondhand.dto;

import java.time.LocalDateTime;

public record ConversationSummary(Long userId, String username, String avatar, Long lastId,
                                  String lastMessage, LocalDateTime lastMessageTime, Long unreadCount) {}
