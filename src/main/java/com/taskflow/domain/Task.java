package com.taskflow.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Task {
	
	private int id;
	private String title;
	private String description;
	private Priority priority = Priority.MEDIUM;
	private LocalDate dueDate;
	private boolean completed = false;
	
	private List<Integer> dependsOnIds = new ArrayList<>();
	
	public Task() {
		
	}
	
	public Task(int id, String title, String description, Priority priority, LocalDate dueDate) {
		this.id = id;
		this.title = title;
		this.description = description;
		this.priority = priority == null ? Priority.MEDIUM : priority;
		this.dueDate = dueDate;
	}
	
	public int getId() {
		return id;
	}
	
	public String getTitle() {
		return title;
	}
	
	public String getDescription() {
		return description;
	}
	
	public Priority getPriority() {
		return priority;
	}
	
	public LocalDate getDueDate() {
		return dueDate;
	}
	
	public boolean isCompleted() {
		return completed;
	}
	
	public List<Integer> getDependsOnIds() {
		return dependsOnIds;
	}
	
	public void setCompleted(boolean completed) {
		this.completed = completed;
	}
	
	public boolean hasDependencies() {
		return dependsOnIds != null && !dependsOnIds.isEmpty();
	}
	
	
	@Override
	public String toString() {
		String status = completed ? "DONE" : "OPEN";
		String due = dueDate == null ? "-" : dueDate.toString();
		return "#" + id + " [" + status + "] (" + priority + ") due=" + due + " - " + title;
	}

}
