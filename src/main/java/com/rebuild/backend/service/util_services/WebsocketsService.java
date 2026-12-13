package com.rebuild.backend.service.util_services;

import com.rebuild.backend.model.dtos.websocket_dtos.chat_dtos.NewChatNotificationDTO;
import com.rebuild.backend.model.dtos.websocket_dtos.chat_dtos.NewMessageNotificationDTO;
import com.rebuild.backend.model.entities.chat_entities.Message;
import com.rebuild.backend.model.entities.user_entities.User;
import com.rebuild.backend.model.entities.chat_entities.Chat;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class WebsocketsService {

    private final SimpMessagingTemplate simpMessagingTemplate;

    public WebsocketsService(SimpMessagingTemplate simpMessagingTemplate) {
        this.simpMessagingTemplate = simpMessagingTemplate;
    }


    private String determineContentPreview(String fullContent)
    {
        //If the length of the message is more than the length cutoff, truncate it and set that as the preview
        int CONTENT_LENGTH_CUTOFF = 50;
        if (fullContent.length() > CONTENT_LENGTH_CUTOFF)
        {
            return fullContent.substring(0, CONTENT_LENGTH_CUTOFF);
        }
        return fullContent;
    }

    public void sendNewMessageNotification(Chat chat, User sender, Message sentMessage) {
        String fullContent = sentMessage.getContent();

        String contentPreview = determineContentPreview(fullContent);


        NewMessageNotificationDTO newMessageNotificationDTO =
                new NewMessageNotificationDTO(chat.getId(), sender.getId(), sentMessage.getId(),
                        contentPreview, sentMessage.getCreatedAt().toString(), sender.getForumUsername());

        //Send this DTO to every user that is subscribed to this channel.
        simpMessagingTemplate.convertAndSend(
                "/new_messages/" + chat.getId(),
                newMessageNotificationDTO
        );

    }

    public void sendNewChatNotification(Chat newChat, User sender, Message sentMessage, User recipient){
        String fullContent = sentMessage.getContent();

        String contentPreview = determineContentPreview(fullContent);

        NewChatNotificationDTO newChatNotificationDTO = new NewChatNotificationDTO(newChat.getId(), sender.getId(), sentMessage.getId(),
                contentPreview, sender.getForumUsername());

        simpMessagingTemplate.convertAndSendToUser(recipient.getForumUsername(),
                "/new_chat_notifications",
                newChatNotificationDTO);
    }
}
