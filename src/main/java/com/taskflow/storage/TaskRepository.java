package com.taskflow.storage;

import com.taskflow.domain.Task;

import java.util.List;

public interface TaskRepository {
	
	List<Task> load();
	void save(List<Task> tasks);

}
