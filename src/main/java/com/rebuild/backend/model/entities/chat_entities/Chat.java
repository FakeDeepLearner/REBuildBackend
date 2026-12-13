package com.rebuild.backend.model.entities.chat_entities;

import com.rebuild.backend.model.entities.user_entities.User;
import com.rebuild.backend.model.entities.util_entitites.Auditable;
import com.rebuild.backend.utils.UserPair;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "chats")
@Data
@NoArgsConstructor
@RequiredArgsConstructor
public class Chat extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "low_user_id")
    private UUID lowUserId;

    @Column(name = "high_user_id")
    private UUID highUserId;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "associatedChat", fetch = FetchType.LAZY,
    orphanRemoval = true)
    @OrderBy(value = "createdAt DESC")
    private List<Message> messages = new ArrayList<>();

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "associatedChat", fetch = FetchType.LAZY,
    orphanRemoval = true)
    private List<ChatParticipation> participations = new ArrayList<>();

    @Column(name = "last_message")
    private String lastMessage = null;

    public Chat(User sender, User recipient, String initialMessageContent)
    {
        UserPair userPair = new UserPair(sender, recipient);
        this.lowUserId = userPair.lowId();
        this.highUserId = userPair.highId();

        ChatParticipation senderParticipation = new ChatParticipation(sender, this,
                true);
        senderParticipation.setParticipatingUser(sender);
        sender.addChatParticipation(senderParticipation);
        senderParticipation.setLastMessage(initialMessageContent);

        ChatParticipation recipientParticipation = new ChatParticipation(recipient, this,
                true);
        recipientParticipation.setParticipatingUser(sender);
        recipient.addChatParticipation(recipientParticipation);
        recipientParticipation.setUnreadMessagesCount(1);
        recipientParticipation.setLastMessage(initialMessageContent);

        this.setParticipations(new ArrayList<>(List.of(senderParticipation, recipientParticipation)));
    }
}
