package com.repo.exception;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;

public class GlobalExceptionHandler {
	 @ExceptionHandler(ResourceNotFoundException.class)
	    public ResponseEntity<?> handleNotFound(ResourceNotFoundException ex) {
	        return ResponseEntity.status(404).body(Map.of(
	            "status", 404,
	            "message", ex.getMessage(),
	            "timestamp", LocalDateTime.now().toString()
	        ));
	    }

	    @ExceptionHandler(Exception.class)
	    public ResponseEntity<?> handleGeneral(Exception ex) {
	        return ResponseEntity.status(500).body(Map.of(
	            "status", 500,
	            "message", "Something went wrong",
	            "timestamp", LocalDateTime.now().toString()
	        ));
	    }

}
