package fileHandling;

import model.Task;

import java.io.*;
import java.util.HashMap;

public class TaskFileHandler {

    private static final String TASK_FILE = "tasks.txt";

    public void saveTasksToFile(HashMap<String, Task> tasks) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(TASK_FILE))) {
            for (Task task : tasks.values()) {
                writer.write(
                        task.getTitle() + "," +
                                task.getDescription() + "," +
                                task.getDateCreated() + "," +
                                task.getDeadline() + "," +
                                task.getStatus() + "," +
                                task.markAsCompleted()
                );
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    public HashMap<String, Task> loadTasks() {
        HashMap<String, Task> tasks = new HashMap<>();

        File file = new File(TASK_FILE);
        if (!file.exists()) {
            return tasks; // return empty if no file yet
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(TASK_FILE))) {

            String line;

            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");

                if (data.length == 6) {
                    String title = data[0];
                    String description = data[1];
                    String dateCreated = data[2];
                    String deadline = data[3];
                    String status = data[4];
                    boolean isCompleted = Boolean.parseBoolean(data[5]);

                    Task task = new Task(title, description, dateCreated, deadline, status, isCompleted);
                    tasks.put(title, task);
                }
            }

        } catch (IOException e) {
            System.out.println("Error loading tasks: " + e.getMessage());
        }
        return tasks;
    }
}
