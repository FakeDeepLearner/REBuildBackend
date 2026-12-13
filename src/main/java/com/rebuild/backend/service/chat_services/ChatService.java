package com.rebuild.backend.service.chat_services;

import com.rebuild.backend.model.entities.chat_entities.*;
import com.rebuild.backend.model.entities.user_entities.User;
import com.rebuild.backend.model.entities.chat_entities.Chat;
import com.rebuild.backend.model.responses.forum_responses.DisplayChatResponse;
import com.rebuild.backend.model.responses.forum_responses.LoadChatResponse;
import com.rebuild.backend.repository.chat_repositories.*;
import com.rebuild.backend.utils.exceptions.ApiException;
import com.rebuild.backend.utils.exceptions.BelongingException;
import com.rebuild.backend.utils.exceptions.NotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ChatService {


    private final ChatUtilService chatUtilService;

    private final ChatParticipationRepository participationRepository;

    private final ChatRepository chatRepository;

    @Autowired
    public ChatService(ChatUtilService chatUtilService, ChatParticipationRepository participationRepository,
                       ChatRepository chatRepository) {
        this.chatUtilService = chatUtilService;
        this.participationRepository = participationRepository;
        this.chatRepository = chatRepository;
    }


    public List<DisplayChatResponse> displayAllChats(User displayingUser)
    {
        List<ChatParticipation> privateParticipations = participationRepository.
                findPrivateParticipationsParticipatingUser(displayingUser);

        return chatUtilService.displayChatResponses(privateParticipations, displayingUser);
    }

    public LoadChatResponse loadChat(UUID chatId, User loadingUser, int pageNumber)
    {
        if (pageNumber < 0)
        {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Page number must be greater than or equal to 0.");
        }
        Chat chat = chatRepository.findById(chatId).orElseThrow(
                () -> new NotFoundException("Chat with this id is not found")
        );
        return chatUtilService.loadChat(chat, loadingUser, pageNumber);
    }

    public List<UUID> findAllChatIdsByUser(User user)
    {
        return participationRepository.findIdsByUser(user);
    }

    public boolean toggleChatMute(User togglingUser, UUID chatId)
    {
        ChatParticipation foundParticipation = participationRepository.
                findByChatIdAndUser(chatId, togglingUser).
                orElseThrow(() -> new BelongingException("You cannot mute or unmute a chat you are not participating in"));

        boolean muted = foundParticipation.isMuted();

        foundParticipation.setMuted(!muted);
        participationRepository.save(foundParticipation);

        //Return the new mute status of the chat
        return !muted;
    }
}
