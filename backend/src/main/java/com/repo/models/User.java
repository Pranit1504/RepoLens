package com.repo.models;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
	
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private UUID userId;
	@Column(unique=true,nullable=false)
	private String email;
	@Column(nullable=false)
	private String name;
	private String githubUserName;
	@Column(updatable = false)
    private LocalDateTime createdAt;

}
	
