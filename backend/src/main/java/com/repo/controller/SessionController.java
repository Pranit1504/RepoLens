package com.repo.controller;
import com.repo.service.SessionServiceImpl;

import lombok.RequiredArgsConstructor;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.repo.dto.CreateSessionRequest;
import com.repo.dto.SessionDto;

@RestController
@RequiredArgsConstructor
public class SessionController {

    private final SessionServiceImpl sessionServiceImpl;
	
    @PostMapping("/sessions")
	public ResponseEntity<SessionDto> createSession(@RequestBody CreateSessionRequest request){
		return ResponseEntity
				.status(201)
				.body(sessionServiceImpl.createSession(request));
	}
    
    public ResponseEntity<SessionDto> getSessionById(@PathVariable UUID id){
    	return ResponseEntity.ok(sessionServiceImpl.getSessionById(id));
    }

}
