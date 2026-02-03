package com.taskflow.api;

import com.taskflow.domain.Priority;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public class CreateTaskRequest {
	
	@NotBlank
	public String title;
	
	public String description;
	
	public Priority priority;
	public LocalDate dueDate;

}
