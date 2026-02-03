package com.taskflow.service;

import com.taskflow.domain.Priority;
import com.taskflow.domain.Task;
import com.taskflow.storage.TaskRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.Optional;

public class TaskService {
	
	private final TaskRepository repo;
	private final List<Task> tasks = new ArrayList<>();
	private int nextId = 1;
	
	public TaskService(TaskRepository repo) {
		this.repo = repo;
		
		//Load on startup
		List<Task> loaded = repo.load();
		tasks.addAll(loaded);
		
		//Ensure nextId continues after the max existing id
		nextId = tasks.stream().mapToInt(Task::getId).max().orElse(0) + 1;
	}
	
	private void persist() {
		repo.save(tasks);
	}
	
	public Task addTask(String title, String description, Priority priority, LocalDate dueDate) {
		if(title == null || title.isBlank()) {
			throw new IllegalArgumentException("Title cannot be empty.");
		}
		
		Task t = new Task(nextId++, title.trim(), description == null ? "" : description.trim(), priority == null ? Priority.MEDIUM : priority, dueDate);
		
		tasks.add(t);
		persist();
		return t;
	}
	
	public List<Task> listAll() {
		return tasks.stream().sorted(Comparator.comparing(Task::isCompleted)
				.thenComparing(Task::getPriority, Comparator.reverseOrder())
				.thenComparing(Task::getId))
				.toList();
	}
	
	
	public Optional<Task> findById(int id) {
		return tasks.stream().filter(t -> t.getId() == id).findFirst();
	}
	
	
	public boolean markDone(int id) {
		Optional<Task> opt = findById(id);
		if(opt.isEmpty()) return false;
		
		Task task = opt.get();
		
		boolean blocked = task.getDependsOnIds().stream().map(this::findById).anyMatch(depOpt -> depOpt.isPresent() && !depOpt.get().isCompleted());
		
		
		if(blocked) {
			throw new IllegalStateException("Task is blocked by incomplete dependencies: " + task.getDependsOnIds());
		}
		
		task.setCompleted(true);
		persist();
		return true;
	}
	
	public boolean delete(int id) {
		boolean removed = tasks.removeIf(t -> t.getId() == id);
		if(removed) persist();
		return removed;
		
	}
	
	public boolean addDependency(int taskId, int dependsOnId) {
		if(taskId == dependsOnId) {
			throw new IllegalArgumentException("A task cannot depend on itself.");
		}
		
		Task task = findById(taskId).orElseThrow(() -> new IllegalArgumentException("Task now found: " + taskId));
		Task dep = findById(dependsOnId).orElseThrow(() -> new IllegalArgumentException("Dependency task not found: " + dependsOnId));
		
		//Prevent duplicates
		if(task.getDependsOnIds().contains(dependsOnId)) {
			return false;
		}
		
		if(createsCycle(taskId, dependsOnId)) {
			throw new IllegalArgumentException("Dependency would create a cycle");
		}
		
		task.getDependsOnIds().add(dependsOnId);
		persist();
		return true;
		
	}
	
	
	public boolean isBlocked(int taskId) {
		Task task = findById(taskId).orElseThrow(() -> new IllegalArgumentException("Task not found: " + taskId));
		return task.getDependsOnIds().stream()
				.map(this::findById)
				.anyMatch(opt -> opt.isPresent() && !opt.get().isCompleted());
	}
	
	
	private boolean createsCycle(int taskId, int dependsOnId) {
		return reaches(dependsOnId, taskId);
	}
	
	
	private boolean reaches(int startId, int targetId) {
		return reaches(startId, targetId, new java.util.HashSet<>());
	}
	
	private boolean reaches(int currentId, int targetId, java.util.Set<Integer> visited) {
		if(currentId == targetId) return true;
		if(!visited.add(currentId)) return false;
		
		Task current = findById(currentId).orElse(null);
		if(current == null) return false;
		
		for(int next : current.getDependsOnIds()) {
			if(reaches(next, targetId, visited)) return true;
		}
		
		return false;
	}
	
	public boolean isOverdue(int taskId) {
		Task t = findById(taskId).orElseThrow(() -> new IllegalArgumentException("Task not found: " + taskId));
		if (t.isCompleted()) return false;
		if (t.getDueDate() == null) return false;
		return t.getDueDate().isBefore(java.time.LocalDate.now());
		
	}
	
	public List<Task> readyTasks() {
		List<Task> all = listAll();
		
		Set<Integer> completedIds = all.stream()
				.filter(Task::isCompleted)
				.map(Task::getId)
				.collect(Collectors.toSet());
		
		return all.stream()
				.filter(t -> !t.isCompleted())
				.filter(t -> !isBlocked(t, completedIds))
				.toList();
	}
	
	public List<Task> overdueTasks() {
		LocalDate today = LocalDate.now();
		return listAll().stream()
				.filter(t -> !t.isCompleted())
				.filter(t -> t.getDueDate() != null)
				.filter(t -> t.getDueDate().isBefore(today))
				.toList();
	}
	
	private boolean isBlocked(Task task, Set<Integer> completedIds) {
		for(Integer depId : task.getDependsOnIds()) {
			if(!completedIds.contains(depId)) {
				return true;
			}
		}
		
		return false;
	}
	
	public List<Integer> getDependencyIds(int taskId)  {
		return findById(taskId)
				.map(t -> new ArrayList<>(t.getDependsOnIds()))
				.orElseThrow(() -> new IllegalArgumentException("Task not found: " + taskId));
	}

}


