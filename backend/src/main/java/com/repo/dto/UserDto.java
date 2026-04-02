package com.repo.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserDto {
	private int userId;
	private String email;
	private String name;
	private String githubUserName;

}
