package com.repo.dto;

import lombok.Data;

@Data
public class CreateUserRequest {
	 private String email;
	 private String name;
	 private String githubUsername;

}
