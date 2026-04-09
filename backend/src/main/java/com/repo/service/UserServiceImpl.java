package com.repo.service;

import com.repo.exception.*;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.repo.dto.CreateUserRequest;
import com.repo.dto.UserDto;
import com.repo.exception.ResourceNotFoundException;
import com.repo.models.User;
import com.repo.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl {

    private final UserRepository userRepository;

    // ─── CREATE ───────────────────────────────────────────

    @Transactional
    public UserDto createUser(CreateUserRequest request) {

        // Validate email not already taken
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException(
                "Email already registered: " + request.getEmail());
        }

        User user = User.builder()
            .email(request.getEmail())
            .name(request.getName())
            .githubUserName(request.getGithubUsername())
            .build();

        User saved = userRepository.save(user);
        log.info("Created user: {}", saved.getUserId());
        return toDTO(saved);
    }

    // ─── RETRIEVE ONE ─────────────────────────────────────

    public UserDto getUserById(UUID id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "User not found with id: " + id));
        return toDTO(user);
    }

    public UserDto getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException(
                "User not found with email: " + email));
        return toDTO(user);
    }

    // ─── RETRIEVE ALL ─────────────────────────────────────

    public List<UserDto> getAllUsers() {
        return userRepository.findAll()
            .stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    // ─── UPDATE ───────────────────────────────────────────

    @Transactional
    public UserDto updateUser(UUID id, CreateUserRequest request) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "User not found with id: " + id));

        // Only update fields that are provided
        if (request.getName() != null && !request.getName().isBlank()) {
            user.setName(request.getName());
        }
        if (request.getGithubUsername() != null) {
            user.setGithubUserName(request.getGithubUsername());
        }
        // Email update intentionally excluded —
        // changing email needs extra validation (re-verify etc.)

        User updated = userRepository.save(user);
        log.info("Updated user: {}", updated.getUserId());
        return toDTO(updated);
    }

    // ─── DELETE ───────────────────────────────────────────

    @Transactional
    public void deleteUser(UUID id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                "User not found with id: " + id);
        }
        userRepository.deleteById(id);
        log.info("Deleted user: {}", id);
    }

    // ─── MAPPER ───────────────────────────────────────────

    private UserDto toDTO(User user) {
        return UserDto.builder()
            .userId(user.getUserId())
            .email(user.getEmail())
            .name(user.getName())
            .githubUserName(user.getGithubUserName())
            .createdAt(user.getCreatedAt())
            .build();
    }
}