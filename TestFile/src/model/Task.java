package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Task.java — Data model for a single task.
 * Fields: taskID, title, description, status, isCompleted, deadline, dateCreated
 */
public class Task {

    public static final DateTimeFormatter DATE_FMT     = DateTimeFormatter.ofPattern("M/d/yyyy");
    public static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public enum Status { PENDING, COMPLETED, OVERDUE }

    private final String        taskID;
    private       String        title;
    private       String        description;
    private       Status        status;
    private       boolean       isCompleted;
    private       LocalDate     deadline;
    private final LocalDateTime dateCreated;

    public Task(String title, String description, LocalDate deadline) {
        this.taskID      = UUID.randomUUID().toString();
        this.title       = title;
        this.description = description;
        this.deadline    = deadline;
        this.isCompleted = false;
        this.status      = Status.PENDING;
        this.dateCreated = LocalDateTime.now();
    }

    public Task(String taskID, String title, String description,
                boolean isCompleted, LocalDate deadline, LocalDateTime dateCreated) {
        this.taskID      = taskID;
        this.title       = title;
        this.description = description;
        this.isCompleted = isCompleted;
        this.deadline    = deadline;
        this.dateCreated = dateCreated;
        this.status      = computeStatus();
    }

    private Status computeStatus() {
        if (isCompleted) return Status.COMPLETED;
        if (deadline != null && LocalDate.now().isAfter(deadline)) return Status.OVERDUE;
        return Status.PENDING;
    }

    public void refreshStatus()                        { this.status = computeStatus(); }
    public String        getTaskID()                   { return taskID; }
    public String        getTitle()                    { return title; }
    public String        getDescription()              { return description; }
    public Status        getStatus()                   { return status; }
    public boolean       isCompleted()                 { return isCompleted; }
    public LocalDate     getDeadline()                 { return deadline; }
    public LocalDateTime getDateCreated()              { return dateCreated; }
    public String        getDeadlineStr()              { return deadline != null ? deadline.format(DATE_FMT) : "No deadline"; }
    public String        getDateCreatedStr()           { return dateCreated.format(DATETIME_FMT); }
    public void          setTitle(String t)            { this.title = t; }
    public void          setDescription(String d)      { this.description = d; }
    public void          setDeadline(LocalDate d)      { this.deadline = d; refreshStatus(); }

    public void setCompleted(boolean completed) {
        this.isCompleted = completed;
        this.status      = computeStatus();
    }

    public void setStatus(Status status) {
        this.status = status;
        if (status == Status.COMPLETED) this.isCompleted = true;
    }

    @Override public String toString() { return "Task{id=" + taskID + ", title='" + title + "'}"; }
}
