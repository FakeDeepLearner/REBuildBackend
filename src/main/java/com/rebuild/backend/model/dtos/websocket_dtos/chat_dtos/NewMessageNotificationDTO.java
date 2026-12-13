package com.rebuild.backend.model.dtos.websocket_dtos.chat_dtos;

import java.util.UUID;

public record NewMessageNotificationDTO(UUID chatId, UUID senderId, UUID messageId,
                                        String messageContent, String sentAt,
                                        String senderName) {
}
