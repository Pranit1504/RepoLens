package com.repo.service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.repo.dto.CreateSessionRequest;
import com.repo.dto.SessionDto;
import com.repo.exception.ResourceNotFoundException;
import com.repo.models.Session;
import com.repo.models.User;
import com.repo.repository.SessionRepository;
import com.repo.repository.UserRepository;

import lombok.Builder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;



@Service
@RequiredArgsConstructor
@Slf4j
public class SessionServiceImpl {

    private final SessionRepository sessionRepository;
    private final UserRepository userRepository;

    // ─── CREATE ───────────────────────────────────────────

    @Transactional
    public SessionDto createSession(CreateSessionRequest request) {

        // Verify user exists
        User user = userRepository.findById(request.getUserId())
            .orElseThrow(() -> new ResourceNotFoundException(
                "User not found with id: " + request.getUserId()));

        Session session = Session.builder()
            .userId(user)
            .repoName(request.getRepoName())
            .repoUrl(request.getRepoUrl())
            .build();

        Session saved = sessionRepository.save(session);
        log.info("Created session: {} for user: {}", saved.getSessionId(), user.getUserId());
        return toDTO(saved);
    }

    // ─── RETRIEVE ONE ─────────────────────────────────────

    public SessionDto getSessionById(UUID id) {
        Session session = sessionRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Session not found with id: " + id));
        return toDTO(session);
    }

    // ─── RETRIEVE ALL ─────────────────────────────────────

    public List<SessionDto> getAllSessions() {
        return sessionRepository.findAll()
            .stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    // ─── RETRIEVE BY USER ─────────────────────────────────

    public List<SessionDto> getSessionsByUser(UUID userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException(
                "User not found with id: " + userId);
        }
        return sessionRepository.findByUserId(userId)
            .stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    // ─── UPDATE ───────────────────────────────────────────

    @Transactional
    public SessionDto updateSession(UUID id, CreateSessionRequest request) {
        Session session = sessionRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Session not found with id: " + id));

        if (request.getRepoName() != null && !request.getRepoName().isBlank()) {
            session.setRepoName(request.getRepoName());
        }
        if (request.getRepoUrl() != null) {
            session.setRepoUrl(request.getRepoUrl());
        }

        Session updated = sessionRepository.save(session);
        log.info("Updated session: {}", updated.getSessionId());
        return toDTO(updated);
    }

    // ─── DELETE ───────────────────────────────────────────

    @Transactional
    public void deleteSession(UUID id) {
        if (!sessionRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                "Session not found with id: " + id);
        }
        sessionRepository.deleteById(id);
        log.info("Deleted session: {}", id);
    }

    // ─── MAPPER ───────────────────────────────────────────

    private SessionDto toDTO(Session session) {
        return SessionDto.builder()
            .sessionId(session.getSessionId())
            .userId(session.getUserId().getUserId())
            .userName(session.getUserId().getName())
            .repoName(session.getRepoName())
            .repoUrl(session.getRepoUrl())
            .createdAt(session.getCreatedAt())
            .build();
    }

}
