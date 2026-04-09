package com.repo.dto;

import java.util.UUID;

import lombok.Data;

@Data
public class CreateSessionRequest {
	 private UUID userId;
	 private String repoName;
	 private String repoUrl;

}
