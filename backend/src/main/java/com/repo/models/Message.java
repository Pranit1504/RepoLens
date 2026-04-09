package com.repo.models;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="messages")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Message {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private UUID messageId;
	@ManyToOne
	private Session sessionId;
	@Column(nullable=false)
	private String role;
	@Column(nullable=false)
	private String content;
	@Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now();}
	
    }

