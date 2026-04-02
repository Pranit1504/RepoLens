package com.repo.models;

import jakarta.persistence.*;

@Entity
@Table(name="messages")
public class Message {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private int messageId;
	@ManyToOne
	private Session sessionId;
	@Column(nullable=false)
	private String content;
	
	

}
