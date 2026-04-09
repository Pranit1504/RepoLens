 package com.repo.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
 public class MessageDto {
     private UUID id;
     private UUID sessionId;
     private String repoName;
     private String role;
     private String content;
     private LocalDateTime createdAt;
 }
