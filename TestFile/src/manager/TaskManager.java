package manager;

import fileHandling.TaskFileHandler;
import model.Task;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * TaskManager.java
 * -----------------
 * Business logic for tasks. Uses LinkedHashMap<String, Task> (taskID → Task)
 * as the primary data structure for O(1) lookup while preserving insertion order.
 */
public class TaskManager {

    private static TaskManager instance;

    // ── HashMap: taskID → Task (preserves insertion order) ────────────────────
    private final LinkedHashMap<String, Task> taskMap = new LinkedHashMap<>();
    private final TaskFileHandler fileHandler;

    private TaskManager() {
        fileHandler = new TaskFileHandler();
        loadFromFile();
    }

    public static TaskManager getInstance() {
        if (instance == null) instance = new TaskManager();
        return instance;
    }

    // ── File I/O ──────────────────────────────────────────────────────────────

    private void loadFromFile() {
        taskMap.clear();
        for (Task t : fileHandler.loadAll()) {
            t.refreshStatus();
            taskMap.put(t.getTaskID(), t);
        }
    }

    private void persist() {
        fileHandler.saveAll(new ArrayList<>(taskMap.values()));
    }

    // ── CRUD ──────────────────────────────────────────────────────────────────

    /** Create a new task, store in map, persist. */
    public Task addTask(String title, String description, LocalDate deadline) {
        Task task = new Task(title, description, deadline);
        taskMap.put(task.getTaskID(), task);
        persist();
        return task;
    }

    /** Update task fields, then persist. */
    public void updateTask(Task task, String newTitle, String newDesc, LocalDate newDeadline) {
        task.setTitle(newTitle);
        task.setDescription(newDesc);
        task.setDeadline(newDeadline);
        persist();
    }

    /** Toggle completed state, then persist. */
    public void setCompleted(Task task, boolean completed) {
        task.setCompleted(completed);
        persist();
    }

    /** Delete by object reference. */
    public void deleteTask(Task task) {
        taskMap.remove(task.getTaskID());
        persist();
    }

    /** Delete by taskID. */
    public void deleteTaskById(String taskID) {
        taskMap.remove(taskID);
        persist();
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    /** All tasks in insertion order (unmodifiable). */
    public List<Task> getAllTasks() {
        return Collections.unmodifiableList(new ArrayList<>(taskMap.values()));
    }

    /** Tasks whose deadline == today. */
    public List<Task> getTasksDueToday() {
        LocalDate today = LocalDate.now();
        return taskMap.values().stream()
            .filter(t -> today.equals(t.getDeadline()))
            .collect(Collectors.toList());
    }

    /** Tasks filtered by status. */
    public List<Task> getByStatus(Task.Status status) {
        return taskMap.values().stream()
            .filter(t -> t.getStatus() == status)
            .collect(Collectors.toList());
    }

    /** Case-insensitive search on title + description. */
    public List<Task> search(String query) {
        if (query == null || query.isBlank()) return getAllTasks();
        String q = query.toLowerCase();
        return taskMap.values().stream()
            .filter(t -> t.getTitle().toLowerCase().contains(q)
                      || t.getDescription().toLowerCase().contains(q))
            .collect(Collectors.toList());
    }

    /** O(1) lookup by ID. */
    public Task findById(String taskID) {
        return taskMap.get(taskID);
    }
}
