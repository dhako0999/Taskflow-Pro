package com.taskflow.api;


import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Map;


@RestControllerAdvice
public class ApiExceptionHandler {
	
	@ExceptionHandler(ResponseStatusException.class)
	@ResponseStatus
	public Map<String, Object> handleResponseStatus(ResponseStatusException e) {
		return Map.of(
				"timestamp", Instant.now().toString(),
				"status", 400,
				"error", e.getMessage()
		);
	}
	
	@ExceptionHandler(Exception.class)
	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	public Map<String, Object> handleGeneric(Exception e) {
		return Map.of(
				"timestamp", Instant.now().toString(),
				"status", 500,
				"error", "Internal server error"
		);
	}

}
