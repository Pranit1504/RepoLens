package com.repo.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SessionDto {
	    private UUID sessionId;
	    private UUID userId;
	    private String userName;
	    private String repoName;
	    private String repoUrl;
	    private LocalDateTime createdAt;

}
