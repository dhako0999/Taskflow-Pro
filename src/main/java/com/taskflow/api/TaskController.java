package com.taskflow.api;

import com.taskflow.domain.Task;
import com.taskflow.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;


import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    @GetMapping
    public List<Task> listTasks() {
        return service.listAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Task create(@Valid @RequestBody CreateTaskRequest req) {
        return service.addTask(req.title, req.description, req.priority, req.dueDate);
    }
    
    @GetMapping("/{id}")
    public Task get(@PathVariable int id) {
        return service.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found: " + id)
                );
    }
    
    @PatchMapping("/{id}/complete")
    public Task complete(@PathVariable int id) {
    	try {
    		service.markDone(id);
    		return service.findById(id)
    				.orElseThrow(() ->
    				    	new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found" + id)
    				);
    		
    	} catch (IllegalStateException e) {
    		// blocked by dependencies
    		throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
    	}
    }
    
    @GetMapping("/ready")
    public List<Task> ready() {
    	return service.readyTasks();
    }
    
    @GetMapping("/overdue")
    public List<Task> overdue() {
    	return service.overdueTasks();
    }
    
    @PostMapping("/{id}/dependencies/{depId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addDependency(@PathVariable int id, @PathVariable int depId) {
    	try {
    		service.addDependency(id,  depId);
    	} catch (IllegalArgumentException e) {
    		throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
    	}
    }
    
    @GetMapping("/{id}/dependencies")
    public List<Integer> listDependencyIds(@PathVariable int id) {
        Task t = service.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found: " + id));
        return t.getDependsOnIds();
    }
}


