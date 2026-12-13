package com.rebuild.backend.controllers.forum_controllers;

import com.rebuild.backend.model.entities.user_entities.User;
import com.rebuild.backend.model.responses.forum_responses.DisplayChatResponse;
import com.rebuild.backend.model.responses.forum_responses.LoadChatResponse;
import com.rebuild.backend.service.chat_services.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/chats")
@ResponseStatus(HttpStatus.OK)
public class ChatsController {

    private final ChatService chatService;

    @Autowired
    public ChatsController(ChatService chatService) {
        this.chatService = chatService;
    }


    @GetMapping("/private_chats")
    public List<DisplayChatResponse> showPrivateChats(@AuthenticationPrincipal User displayingUser) {
        return chatService.displayAllChats(displayingUser);
    }

    @GetMapping("/load/private/{chat_id}")
    @ResponseStatus(HttpStatus.OK)
    public LoadChatResponse loadPrivateChat(@PathVariable UUID chat_id,
                                            @AuthenticationPrincipal User authenticatedUser,
                                            @RequestParam(name = "page", defaultValue = "0") int pageNumber)
    {
        return chatService.loadChat(chat_id, authenticatedUser, pageNumber);
    }

    @GetMapping("/get_all_ids")
    @ResponseStatus(HttpStatus.OK)
    public List<UUID> gatherChatIds(@AuthenticationPrincipal User user)
    {
        return chatService.findAllChatIdsByUser(user);
    }

    @PostMapping("/toggle_chat_mute/{chat_id}")
    @ResponseStatus(HttpStatus.OK)
    public boolean toggleChatMute(@AuthenticationPrincipal User user, @PathVariable UUID chat_id)
    {
        return chatService.toggleChatMute(user, chat_id);
    }


}
