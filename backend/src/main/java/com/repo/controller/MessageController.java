package com.repo.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.repo.dto.CreateMessageRequest;
import com.repo.dto.MessageDto;
import com.repo.service.MessageService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class MessageController {

    private final MessageService messageService;

    // POST /api/messages
    @PostMapping
    public ResponseEntity<MessageDto> createMessage(
            @RequestBody CreateMessageRequest request) {
        return ResponseEntity
            .status(201)
            .body(messageService.createMessage(request));
    }

    // GET /api/messages/{id}
    @GetMapping("/{id}")
    public ResponseEntity<MessageDto> getMessageById(@PathVariable UUID id) {
        return ResponseEntity.ok(messageService.getMessageById(id));
    }

    // GET /api/messages/session/{sessionId} — full conversation history
    @GetMapping("/session/{sessionId}")
    public ResponseEntity<List<MessageDto>> getMessagesBySession(
            @PathVariable UUID sessionId) {
        return ResponseEntity.ok(
            messageService.getMessagesBySession(sessionId));
    }

    // GET /api/messages/session/{sessionId}/recent — last 10 messages
    @GetMapping("/session/{sessionId}/recent")
    public ResponseEntity<List<MessageDto>> getRecentMessages(
            @PathVariable UUID sessionId) {
        return ResponseEntity.ok(
            messageService.getRecentMessages(sessionId));
    }

    // PUT /api/messages/{id}
    @PutMapping("/{id}")
    public ResponseEntity<MessageDto> updateMessage(
            @PathVariable UUID id,
            @RequestBody CreateMessageRequest request) {
        return ResponseEntity.ok(
            messageService.updateMessage(id, request));
    }

    // DELETE /api/messages/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMessage(@PathVariable UUID id) {
        messageService.deleteMessage(id);
        return ResponseEntity.ok().build();
    }

    // DELETE /api/messages/session/{sessionId} — clear chat history
    @DeleteMapping("/session/{sessionId}")
    public ResponseEntity<?> deleteAllInSession(
            @PathVariable UUID sessionId) {
        messageService.deleteAllMessagesInSession(sessionId);
        return ResponseEntity.ok().build();
    }
}
