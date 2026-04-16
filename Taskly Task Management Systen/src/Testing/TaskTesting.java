package Testing;

import manager.TaskManager;
import model.Task;

import java.util.Scanner;

public class TaskTesting {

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
            System.out.println("8. Load tasks from file");
            System.out.println("9. Exit");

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

                    String status;
                    if(deadline != null && !deadline.isEmpty()){
                        status = "Pending";
                    } else {
                        status = "Pending";
                        deadline = "No deadline";
                    }

                    String dateCreated = java.time.LocalDate.now().toString();

                    Task newTask = new Task(title, description, dateCreated, deadline, status, false);
                    taskManager.addTask(newTask);
                    break;
                case 2:
                    scan.nextLine(); // Consume newline
                    System.out.print("Enter task title to delete: ");
                    String deleteTitle = scan.nextLine();

                    taskManager.deleteTask(deleteTitle);
                    break;
                case 3:
                    scan.nextLine(); // Consume newline
                    System.out.print("Enter task title to search: ");
                    String searchTitle = scan.nextLine();

                    taskManager.searchTask(searchTitle);

                    scan.nextLine(); // Consume newline
                    break;
                case 4:
                    //scan.nextLine(); // Consume newline
                    System.out.print("Enter task title to search: ");
                    String updateTitle = scan.nextLine();
                    scan.nextLine(); // Consume newline

                    boolean isFound = taskManager.searchTask(updateTitle);

                    if(isFound){
                        System.out.print("Update Task Title: ");
                        String newTitle = scan.nextLine();

                        System.out.print("Update task description: ");
                        String newDescription = scan.nextLine();
                        scan.nextLine(); // Consume newline

                        System.out.print("Update task deadline (optional, press Enter to skip): ");
                        String newDeadline = scan.nextLine();

                        System.out.print("Update Task Status: ");
                        String newStatus = scan.nextLine();

                        System.out.print("Mark the task (1. complete | 2. incomplete): ");
                        int isComplete = scan.nextInt();
                        scan.nextLine(); // Consume newline

                        boolean mark = false;
                        if(isComplete == 1){
                            mark = true;
                        }else{
                            mark = false;
                        }

                        dateCreated = java.time.LocalDate.now().toString();

                        Task updatedTask = new Task(newTitle, newDescription, dateCreated,
                                newDeadline, newStatus, mark);

                        taskManager.updateTask(updateTitle, updatedTask);
                        scan.nextLine(); // Consume newline

                    }else{
                        System.out.println("Task with title '" + updateTitle + "' not found.");
                    }
                    break;
                case 5:
                    taskManager.displayAllTaskDetails();
                    break;
                case 6:
                    taskManager.getCompletedTasks();
                    break;
                case 7:
                    taskManager.saveTasksToFile();
                    break;
                case 8:
                    taskManager.loadTasksFromFile();
                    break;
                case 9:
                    System.out.println("Exiting...");
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }

        }
    }
}
