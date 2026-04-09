package com.repo.models;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="sessions")
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Session {
	
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private UUID sessionId;
	@ManyToOne
	private User userId;
	@Column(nullable = false)
	private String repoName;
	private String repoUrl;
	private LocalDateTime createdAt;
	

}
