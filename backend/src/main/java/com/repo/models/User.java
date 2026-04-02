package com.repo.models;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
	
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private int userId;
	@Column(unique=true,nullable=false)
	private String email;
	@Column(nullable=false)
	private String name;
	private String githubUserName;
	
	  public String getEmail() { return email; }
	    public void setEmail(String email) { this.email = email; }

	    public String getName() { return name; }
	    public void setName(String name) { this.name = name; }

	    public String getGithubUserName() { return githubUserName; }
	    public void setGithubUserName(String githubUserName) { this.githubUserName = githubUserName; }
	    
	    @Override
	    public String toString() {
	        return "{" +
	                "userId=" + userId +
	                ", email='" + email + '\'' +
	                ", name='" + name + '\'' +
	                ", githubUserName='" + githubUserName + '\'' +
	                '}';
	    }
	

}
