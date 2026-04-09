package com.repo.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.repo.models.Session;

@Repository
public interface SessionRepository extends JpaRepository<Session, UUID>{
	    List<Session> findByUserId(UUID userId);

	    List<Session> findByRepoName(String repoName);

	    boolean existsByUserIdAndRepoName(UUID userId, String repoName);

}
