package manager;

import model.Task;

import java.util.HashMap;
import java.util.*;


public class TaskManager extends Task {

    private static HashMap<String, Task> tasks = new HashMap<>();

    //add a new task
    public void addTask(Task task){
        tasks.put(task.getTitle(), task);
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
    public static void updateTask(String title, String newTitle, String newDescription, String newDeadline, String newStatus, boolean isCompleted){
        Task updatedTask = new Task(newDescription, newTitle, newDeadline, newStatus, isCompleted);
        tasks.replace(title, updatedTask);
        System.out.println("Task Successfully updated");
    }

    public static void getCompletedTasks(){
        for(Task task: tasks.values()){
            if (tasks.get(task.getTitle()).markAsCompleted()){
                System.out.println("Task Title: " + tasks.get(task.getTitle()).getTitle());
            }
        }
    }

    public void displayAllTaskDetails(){

        for(Task task : tasks.values()){
            String isCompleted = (tasks.get(task.getTitle()).markAsCompleted()) ? "Task Completed" : "Task Incomplete";
            System.out.println("==================================================================");
            System.out.println("Task Title: " + tasks.get(task.getTitle()).getTitle());
            System.out.println("Task Description: " + tasks.get(task.getTitle()).getDescription());
            System.out.println("Task Created: " + tasks.get(task.getTitle()).getDateCreated());
            System.out.println("Task Deadline: " + tasks.get(task.getTitle()).getDeadline());
            System.out.println("Task Status: " + tasks.get(task.getTitle()).getStatus());
            System.out.println(isCompleted + " ");
            System.out.println("==================================================================");
        }
    }



    public static void main(String[] args) {
        TaskManager taskManager = new TaskManager();
        Scanner scan = new Scanner(System.in);

        while(true){
            System.out.println("1. Add Task");
            System.out.println("2. Delete Task");
            System.out.println("3. Search Task");
            System.out.println("4. Update Task");
            System.out.println("5. View All Tasks");
            System.out.println("6. Get Completed Tasks");
            System.out.println("7. save tasks to file");
            System.out.println("8. Exit");

            System.out.print("Enter your choice: ");
            int choice = scan.nextInt();
            scan.nextLine(); // Consume newline

            switch(choice){
                case 1:
                    System.out.print("Enter task title: ");
                    String title = scan.nextLine();

                    System.out.print("Enter task description: ");
                    String description = scan.nextLine();

                    System.out.print("Enter task deadline (optional, press Enter to skip): ");
                    String deadline = scan.nextLine();

                    String status = "";
                    if(deadline != null && !deadline.isEmpty()){
                        status = "Pending";
                        deadline = deadline;
                    } else {
                        status = "Pending";
                        deadline = "No deadline";
                    }

                    Task newTask = new Task(description, title, deadline, status, false);
                    taskManager.addTask(newTask);
                    break;
                case 2:
                    System.out.print("Enter task title to delete: ");
                    String deleteTitle = scan.nextLine();

                    taskManager.deleteTask(deleteTitle);
                    break;
                case 3:
                    System.out.print("Enter task title to search: ");
                    String searchTitle = scan.nextLine();

                    taskManager.searchTask(searchTitle);

                    break;
                case 4:
                    System.out.print("Enter task title to search: ");
                    String updateTitle = scan.nextLine();
                    scan.nextLine();

                    boolean isFound = taskManager.searchTask(updateTitle);

                    if(isFound){
                        System.out.print("Enter task title to update: ");
                        String newTitle = scan.nextLine();

                        System.out.print("Enter task description to update: ");
                        String newDescription = scan.nextLine();

                        System.out.print("Enter task deadline to update (optional, press Enter to skip): ");
                        String newDeadline = scan.nextLine();
                        scan.nextLine();

                        System.out.print("Enter task status to update: ");
                        String newStatus = scan.nextLine();

                        System.out.print("Mark the task (true - complete | false - incomplete): ");
                        String mark = scan.nextLine();

                        updateTask(updateTitle, newTitle, newDescription, newDeadline, newStatus, Boolean.parseBoolean(mark));
                    }else{
                        System.out.println("Task with title '" + updateTitle + "' not found.");
                    }
                    break;
                case 5:
                    taskManager.displayAllTaskDetails();
                    break;
                case 6:
                    getCompletedTasks();
                    break;
                case 7:

                    break;
                case 8:
                    System.out.println("Exiting...");
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }

        }
    }
}
