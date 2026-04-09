package com.repo.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserDto {
	private UUID userId;
	private String email;
	private String name;
	private String githubUserName;
	private LocalDateTime createdAt;

}
