package com.taskflow.storage;


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskflow.domain.Task;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;


public class JsonTaskRepository implements TaskRepository{
	
	private final Path filePath;
	private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();
	
	public JsonTaskRepository(Path filePath) {
		this.filePath = filePath;
	}
	
	@Override
	public List<Task> load() {
		if(!Files.exists(filePath)) {
			return new ArrayList<>();
		}
		
		try {
			return mapper.readValue(filePath.toFile(), new TypeReference<List<Task>>() {});
		} catch (IOException e) {
			
			try {
				Path backup = filePath.resolveSibling("tasks.corrupt." + System.currentTimeMillis() + ".json");
				Files.move(filePath,  backup,  java.nio.file.StandardCopyOption.REPLACE_EXISTING);
				System.out.println("Warning: tasks.json was corrupted. Backed up to: " + backup);
				
			} catch (IOException ignored) {}
			return new ArrayList<>();
				
			
		}
	}
	
	@Override
	public void save(List<Task> tasks) {
		try {
			Files.createDirectories(filePath.getParent());
			
			Path tmp = filePath.resolveSibling(filePath.getFileName().toString() + ".tmp");
			mapper.writerWithDefaultPrettyPrinter().writeValue(tmp.toFile(), tasks);
			
			// Atomic-ish replace (on most filesystems this is safe)
			Files.move(tmp,  filePath,
					java.nio.file.StandardCopyOption.REPLACE_EXISTING,
					java.nio.file.StandardCopyOption.ATOMIC_MOVE);
			
			
		} catch (IOException e) {
			throw new RuntimeException("Failed to save tasks to " + filePath + ": " + e.getMessage(), e);
		}
	}

}
