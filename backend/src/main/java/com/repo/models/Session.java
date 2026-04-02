package com.repo.models;

import jakarta.persistence.*;

@Entity
@Table(name="sessions")
public class Session {
	
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private int sessionId;
	@ManyToOne
	private User userId;
	@Column(nullable = false)
	private String repoName;
	private String repoUrl;
	

}
