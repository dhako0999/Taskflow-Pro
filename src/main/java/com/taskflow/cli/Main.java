package com.taskflow.cli;

import com.taskflow.domain.Priority;
import com.taskflow.domain.Task;
import com.taskflow.service.TaskService;
import com.taskflow.storage.JsonTaskRepository;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
import java.nio.file.Path;




public class Main {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		Path dataFile = Path.of("data", "tasks.json");
		TaskService taskService = new TaskService(new JsonTaskRepository(dataFile));
	
		Scanner sc = new Scanner(System.in);
		
		System.out.println("Taskflow Pro (Java)");
		System.out.println("Type 'help' for commands");
		
		while(true) {
			System.out.println("> ");
			String line = sc.nextLine().trim();
			if(line.isEmpty()) continue;
			
			String[] parts = line.split("\\s+");
			String cmd = parts[0].toLowerCase();
			
			try {
				switch(cmd) {
				case "help" -> printHelp();
				case "add" -> handleAdd(sc, taskService);
				case "list" -> handleList(taskService);
				case "view" -> handleView(parts, taskService);
				case "done" -> handleDone(parts, taskService);
				case "delete" -> handleDelete(parts, taskService);
				case "dep-add" -> handleDepAdd(parts, taskService);
				case "quit", "exit" -> {
					System.out.println("Goodbye");
					return;
				}
				case "dep-list" -> handleDepList(parts, taskService);
				case "ready" -> handleReady(taskService);
				case "overdue" -> handleOverdue(taskService);
				case "export" -> handleExport(parts, taskService);
				default -> System.out.println("Unknown command. Type 'help'.");
				}
			} catch (Exception e) {
				System.out.println("Error: " + e.getMessage());
			}
			
		}

	}
	
	private static void printHelp() {
		
		System.out.println("\nCommands:\n\n");
		
		printCmd("add", "Add a new task (guided prompts given)");
		printCmd("list", "List all tasks");
		printCmd("view <id>", "View the details of a specified task");
		printCmd("done <id>", "Mark a task as completed");
		printCmd("delete <id>", "Delete a task");
		printCmd("dep-list <id>", "View the list of dependencies for a specific task");
		printCmd("dep-add <taskId> <dependsOnId>", "Add a dependency between tasks");
		printCmd("ready", "Show tasks that are unblocked and incomplete - they are ready to be completed right now");
		printCmd("overdue", "Show the list of all overdue tasks.");
		printCmd("export <file.csv>", "Export all tasks to a .csv file");
		printCmd("help", "Show the list of commands available");
		printCmd("exit", "Close the app");
		printCmd("quit", "Close the app");
		
		System.out.println();
		
	}
	
	private static void printCmd(String cmd, String desc) {
		System.out.printf("%-30s %s%n", cmd, desc);
	}
	
	private static void handleAdd(Scanner scanner, TaskService service) {
		System.out.println("Title: ");
		String title = scanner.nextLine();
		
		System.out.println("Description (optional): ");
		String desc = scanner.nextLine();
		
		
		Priority priority = readPriority(scanner);
		
		LocalDate due = readDueDate(scanner);
		
		Task newTask = service.addTask(title, desc, priority, due);
		System.out.println("Added: " + newTask);
	}
	
	private static Priority readPriority(Scanner scanner) {
		while(true) {
			System.out.println("Priority [LOW|MEDIUM|HIGH] (default MEDIUM): ");
			String p = scanner.nextLine().trim();
			
			if(p.isEmpty()) return Priority.MEDIUM;
			
			try {
				return Priority.valueOf(p.toUpperCase());
			} catch (IllegalArgumentException ex) {
				System.out.println("Invalid priority. Try LOW, MEDIUM, or HIGH");
			}
		}
	}
	
	private static LocalDate readDueDate(Scanner scanner) {
		while(true) {
			System.out.println("Due date YYYY-MM-DD (optional): ");
			String d = scanner.nextLine().trim();
			
			if(d.isEmpty()) return null;
			
			try {
				return LocalDate.parse(d);
			} catch (DateTimeParseException ex) {
				System.out.println("Invalid date. Example: 2026-02-15");
			}
		}
	}
	
	private static void handleList(TaskService service) {
		var tasks = service.listAll();
		
		if(tasks.isEmpty()) {
			System.out.println("(no tasks yet)");
			return;
		}
		
		
		for (var t : tasks) {
			StringBuilder tag = new StringBuilder();
			
			if(!t.isCompleted() && t.getDueDate() != null && t.getDueDate().isBefore(java.time.LocalDate.now())) {
				tag.append(" [OVERDUE] ");
			}
			
			if(!t.isCompleted() && !t.getDependsOnIds().isEmpty()) {
				tag.append(service.isBlocked(t.getId()) ? " [BLOCKED] " : " [READY] ");
			}
			
			System.out.println(" " + t + (tag.isEmpty() ? "" : tag));
		}
		
	
	}
	
	
	private static void handleView(String[] parts, TaskService service) {
		Integer id = parseId(parts);
		
		if(id == null) return;
		
		
		service.findById(id).ifPresentOrElse(
				t -> {
					System.out.println(t);
					System.out.println("Description: " + t.getDescription());
					System.out.println("Depends on: " + t.getDependsOnIds());
				},
				() -> System.out.println("Task not found: " + id)
				
		);
		
	}
	
	private static void handleDone(String[] parts, TaskService service) {
		Integer id = parseId(parts);
		
		if(id == null) return;
		
		boolean ok = service.markDone(id);
		System.out.println(ok ? "Marked done: " + id : "Task not found: " + id);
	}
	
	private static void handleDelete(String[] parts, TaskService service) {
		Integer id = parseId(parts);
		
		if(id == null) return;
		
		boolean ok = service.delete(id);
		System.out.println(ok ? "Deleted: " + id : "Task not found: " + id);
	}
	
	private static Integer parseId(String[] parts) {
		if(parts.length < 2) {
			System.out.println("Missing id. Example: view 3");
			return null;
		}
		
		try {
			return Integer.parseInt(parts[1]);
		
		} catch (NumberFormatException e) {
			System.out.println("Invalid id: " + parts[1]);
			return null;
		}
	}
	
	private static void handleDepAdd(String[] parts, TaskService service) {
		if(parts.length < 3) {
			System.out.println("Usage: dep-add <taskId> <dependsOnId>");
			return;
		}
		
		try {
			int taskId = Integer.parseInt(parts[1]);
			int depId = Integer.parseInt(parts[2]);
			
			boolean added = service.addDependency(taskId, depId);
			System.out.println(added ? "Dependency added." : "Dependency already exists.");
		} catch (NumberFormatException e) {
			System.out.println("Invalid id(s). Example: dep-add 2 1");
		}
	}
	
	private static void handleDepList(String[] parts, TaskService service) {
		Integer id = parseId(parts);
		if(id == null) return;
		
		
		service.findById(id).ifPresentOrElse(
				t -> {
					if(t.getDependsOnIds().isEmpty()) {
						System.out.println("Task " + id + " has no dependencies.");
						return;
					}
					
					System.out.println("Task " + id + " depends on:");
					for (int depId : t.getDependsOnIds()) {
						var depOpt = service.findById(depId);
						if(depOpt.isEmpty()) {
							System.out.println(" - #" + depId + " [MISSING]");
							continue;
						}
						
						var dep = depOpt.get();
						String status = dep.isCompleted() ? "DONE" : "OPEN";
						System.out.println("  - #" + dep.getId() + " [" + status + "] " + dep.getTitle());
					}
				},
				
				() -> System.out.println("Task not found: " + id)
		);
	}
	
	private static void handleReady(TaskService service) {
		var tasks = service.listAll();
		boolean any = false;
		
		for (var t : tasks) {
			if(t.isCompleted()) continue;
			
			boolean blocked = !t.getDependsOnIds().isEmpty() && service.isBlocked(t.getId());
			
			if(!blocked) {
				System.out.println(" " + t + " [READY]");
				any = true;
			}
		}
		
		if (!any) {
			System.out.println("(no ready tasks)");
		}
		
	}
	
	private static void handleOverdue(TaskService service) {
		var tasks = service.listAll();
		
		boolean any = false;
		
		for (var t : tasks) {
			if (t.isCompleted()) continue;
			if (t.getDueDate() == null) continue;
			
			if (t.getDueDate().isBefore(java.time.LocalDate.now())) {
				System.out.println(" " + t + " [OVERDUE]");
				any = true;
			}
		}
		
		if(!any) {
			System.out.println("(no overdue tasks)");
		}
	}
	
	
	private static void handleExport(String[] parts, TaskService service) {
		String fileName = (parts.length >= 2) ? parts[1] : "tasks.csv";
		
		if(!fileName.toLowerCase().endsWith(".csv")) {
			System.out.println("Please use a .csv filename (example: expost tasks.csv");
			return;
		}
		
		
		var tasks = service.listAll();
		if(tasks.isEmpty()) {
			System.out.println("(no tasks to export)");
			return;
		}
		
		try {
			java.nio.file.Path out = java.nio.file.Path.of(fileName);
			
			try (java.io.BufferedWriter w = java.nio.file.Files.newBufferedWriter(out)) {
				w.write("id,title,description,priority,due_date,completed,depends_on_ids");
				w.newLine();
				
				for (var t : tasks) {
					w.write(csv(t.getId()));
					w.write(",");
					w.write(csv(t.getTitle()));
					w.write(",");
					w.write(csv(t.getDescription()));
					w.write(",");
					w.write(csv(t.getPriority().name()));
					w.write(",");
					w.write(csv(t.getDueDate() == null ? "" : t.getDueDate().toString()));
					w.write(",");
					w.write(csv(Boolean.toString(t.isCompleted())));
					w.write(",");
					w.write(csv(String.join(";",  t.getDependsOnIds().stream().map(String::valueOf).toList())));
					w.newLine();
				}
			}
			
			System.out.println("Exported " + tasks.size() + " task(s) to " + out.toAbsolutePath());
			
			
		} catch (Exception e) {
			System.out.println("Error exporting CSV: " + e.getMessage());
		}
		
	}
	
	private static String csv(Object value) {
		String s = value == null ? "" : value.toString();
		boolean needsQuotes = s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r");
		if (s.contains("\"")) s = s.replace("\"", "\"\"");
		return needsQuotes ? "\"" + s + "\"" : s;
	}

}
