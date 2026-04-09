package com.repo.service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.repo.dto.CreateMessageRequest;
import com.repo.dto.MessageDto;
import com.repo.exception.ResourceNotFoundException;
import com.repo.models.Message;
import com.repo.models.Session;
import com.repo.repository.MessageRepository;
import com.repo.repository.SessionRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageService {

    private final MessageRepository messageRepository;
    private final SessionRepository sessionRepository;

    // ─── CREATE ───────────────────────────────────────────

    @Transactional
    public MessageDto createMessage(CreateMessageRequest request) {

        // Validate role
        if (!request.getRole().equals("user")
                && !request.getRole().equals("assistant")) {
            throw new RuntimeException(
                "Role must be 'user' or 'assistant'");
        }

        Session session = sessionRepository.findById(request.getSessionId())
            .orElseThrow(() -> new ResourceNotFoundException(
                "Session not found with id: " + request.getSessionId()));

        Message message = Message.builder()
            .sessionId(session)
            .role(request.getRole())
            .content(request.getContent())
            .build();

        Message saved = messageRepository.save(message);
        log.info("Created message: {} in session: {}",
            saved.getMessageId(), session.getSessionId());
        return toDTO(saved);
    }

    // ─── RETRIEVE ONE ─────────────────────────────────────

    public MessageDto getMessageById(UUID id) {
        Message message = messageRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Message not found with id: " + id));
        return toDTO(message);
    }

    // ─── RETRIEVE BY SESSION ──────────────────────────────

    public List<MessageDto> getMessagesBySession(UUID sessionId) {
        if (!sessionRepository.existsById(sessionId)) {
            throw new ResourceNotFoundException(
                "Session not found with id: " + sessionId);
        }
        return messageRepository
            .findBySessionIdOrderByCreatedAtAsc(sessionId)
            .stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    // Get last 10 messages — used by RAG pipeline in Step 3
    public List<MessageDto> getRecentMessages(UUID sessionId) {
        return messageRepository
            .findTop10BySessionIdOrderByCreatedAtDesc(sessionId)
            .stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    // ─── UPDATE ───────────────────────────────────────────
    // Note: in real chat apps messages are immutable —
    // you don't edit sent messages. But we include it for completeness.

    @Transactional
    public MessageDto updateMessage(UUID id, CreateMessageRequest request) {
        Message message = messageRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Message not found with id: " + id));

        if (request.getContent() != null && !request.getContent().isBlank()) {
            message.setContent(request.getContent());
        }

        Message updated = messageRepository.save(message);
        log.info("Updated message: {}", updated.getMessageId());
        return toDTO(updated);
    }

    // ─── DELETE ONE ───────────────────────────────────────

    @Transactional
    public void deleteMessage(UUID id) {
        if (!messageRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                "Message not found with id: " + id);
        }
        messageRepository.deleteById(id);
        log.info("Deleted message: {}", id);
    }

    // ─── DELETE ALL IN SESSION ────────────────────────────

    @Transactional
    public void deleteAllMessagesInSession(UUID sessionId) {
        if (!sessionRepository.existsById(sessionId)) {
            throw new ResourceNotFoundException(
                "Session not found with id: " + sessionId);
        }
        messageRepository.deleteBySessionId(sessionId);
        log.info("Deleted all messages in session: {}", sessionId);
    }

    // ─── MAPPER ───────────────────────────────────────────

    private MessageDto toDTO(Message message) {
        return MessageDto.builder()
            .id(message.getMessageId())
            .sessionId(message.getSessionId().getSessionId())
            .repoName(message.getSessionId().getRepoName())
            .role(message.getRole())
            .content(message.getContent())
            .createdAt(message.getCreatedAt())
            .build();
    }
}