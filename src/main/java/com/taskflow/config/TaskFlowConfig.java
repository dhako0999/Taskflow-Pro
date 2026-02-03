package com.taskflow.config;

import com.taskflow.service.TaskService;
import com.taskflow.storage.JsonTaskRepository;
import com.taskflow.storage.TaskRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Path;


@Configuration
public class TaskFlowConfig {
	
	@Bean
	public TaskRepository taskRepository() {
		return new JsonTaskRepository(Path.of("data", "tasks.json"));
	}
	
	@Bean
	public TaskService taskService(TaskRepository repository) {
		return new TaskService(repository);
	}
	
	

}
