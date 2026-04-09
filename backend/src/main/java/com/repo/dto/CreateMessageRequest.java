package com.repo.dto;

import java.util.UUID;

import lombok.Data;

@Data
public class CreateMessageRequest {
	 private UUID sessionId;
	 private String role;    // "user" or "assistant"
	 private String content;
}


