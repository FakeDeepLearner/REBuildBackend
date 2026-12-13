package com.rebuild.backend.repository.chat_repositories;

import com.rebuild.backend.model.entities.chat_entities.Chat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ChatRepository extends JpaRepository<Chat, UUID> {

    Optional<Chat> findByLowUserIdAndHighUserId(UUID lowUserId, UUID highUserId);
}
