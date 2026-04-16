package manager;

import fileHandling.TaskFileHandler;
import model.Task;

import java.util.*;

public class TaskManager extends Task {

    private static TaskFileHandler taskFileHandler = new TaskFileHandler();
    private static HashMap<String, Task> tasks = new HashMap<>();

    public TaskManager() {
        tasks = taskFileHandler.loadTasks();
    }

    //add a new task
    public void addTask(Task task){
        tasks.put(task.getTitle(), task);
        taskFileHandler.saveTasksToFile(tasks);
        System.out.println("Task Successfully Saved to File");
    }

    //delete task
    public void deleteTask(String title){
        if(tasks.containsKey(title)){
            tasks.remove(title);
            System.out.println("Task Successfully deleted");
        } else {
            System.out.println("Task with title '" + title + "' not found.");
        }
    }

    //search task
    public boolean searchTask(String title){
        if(tasks.containsKey(title)){
            System.out.println("Task Title: " + tasks.get(title).getTitle());
            return true;
            //viewTask(title);
        } else {
            System.out.println("Task with title '" + title + "' not found.");
            return false;
        }
    }

    //update/modify task
    public  void updateTask(String title, Task updatedTask){
        tasks.replace(title,tasks.get(title), updatedTask);
        taskFileHandler.saveTasksToFile(tasks);
        System.out.println("Task Successfully updated");
    }

    public void getCompletedTasks(){
        for(Task task: tasks.values()){
            if (tasks.get(task.getTitle()).markAsCompleted()){
                System.out.println("Task Title: " + tasks.get(task.getTitle()).getTitle());
            }else{
                System.out.println("No completed tasks found.");
            }
        }
    }

    public void displayAllTaskDetails(){
        tasks = taskFileHandler.loadTasks();
        for(Task task : tasks.values()){
           //String isCompleted = (!tasks.get(task.getTitle()).markAsCompleted()) ? "Task Incomplete" : "Task Completed";
            System.out.println("==================================================================");
            System.out.println("Task Title: " + tasks.get(task.getTitle()).getTitle());
            System.out.println("Task Description: " + tasks.get(task.getTitle()).getDescription());
            System.out.println("Task Created: " + tasks.get(task.getTitle()).getDateCreated());
            System.out.println("Task Deadline: " + tasks.get(task.getTitle()).getDeadline());
            System.out.println("Task Status: " + tasks.get(task.getTitle()).getStatus());
            System.out.println(tasks.get(task.getTitle()).markAsCompleted() + " ");
            System.out.println("==================================================================");
        }
    }

    public void saveTasksToFile(){
        taskFileHandler.saveTasksToFile(tasks);
        System.out.println("Task Successfully Saved to File");
    }

    public void loadTasksFromFile(){
        tasks = taskFileHandler.loadTasks();
        System.out.println("Task Successfully Loaded from File");
    }
}
