package com.repo.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.repo.models.Message;

@Repository
public interface MessageRepository extends JpaRepository<Message, UUID> {

    // All messages in a session — ordered oldest first
    // (important for conversation history)
    List<Message> findBySessionIdOrderByCreatedAtAsc(UUID sessionId);

    // Last N messages in a session — for RAG context window
    List<Message> findTop10BySessionIdOrderByCreatedAtDesc(UUID sessionId);

    // Count messages in a session
    long countBySessionId(UUID sessionId);

    // Delete all messages in a session
    void deleteBySessionId(UUID sessionId);
}
