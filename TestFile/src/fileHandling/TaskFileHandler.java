package fileHandling;

import model.Task;

import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * TaskFileHandler.java — reads/writes tasks to tasks.txt
 *
 * Format per block (blank line between blocks):
 *   ID:<uuid>
 *   TITLE:<title>
 *   COMPLETED:<true|false>
 *   DEADLINE:<M/d/yyyy> or none
 *   CREATED:<yyyy-MM-dd HH:mm:ss>
 *   DESC:
 *   <description lines>
 *   END_DESC
 */
public class TaskFileHandler {

    private static final String FILE_PATH = "tasks.txt";

    public void saveAll(List<Task> tasks) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_PATH))) {
            for (Task task : tasks) {
                pw.println("ID:"        + task.getTaskID());
                pw.println("TITLE:"     + task.getTitle());
                pw.println("COMPLETED:" + task.isCompleted());
                pw.println("DEADLINE:"  + (task.getDeadline() != null ? task.getDeadline().format(Task.DATE_FMT) : "none"));
                pw.println("CREATED:"   + task.getDateCreatedStr());
                pw.println("DESC:");
                for (String line : task.getDescription().split("\n", -1)) pw.println(line);
                pw.println("END_DESC");
                pw.println();
            }
        } catch (IOException e) {
            System.err.println("[TaskFileHandler] Save failed: " + e.getMessage());
        }
    }

    public List<Task> loadAll() {
        List<Task>    tasks = new ArrayList<>();
        File          file  = new File(FILE_PATH);
        if (!file.exists()) return tasks;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String        line;
            String        id = null, title = "";
            boolean       completed = false;
            LocalDate     deadline  = null;
            LocalDateTime created   = LocalDateTime.now();
            StringBuilder desc      = new StringBuilder();
            boolean       readingDesc = false;

            while ((line = br.readLine()) != null) {
                if (readingDesc) {
                    if (line.equals("END_DESC")) {
                        readingDesc = false;
                        if (desc.length() > 0 && desc.charAt(desc.length()-1) == '\n')
                            desc.deleteCharAt(desc.length()-1);
                    } else { desc.append(line).append("\n"); }
                    continue;
                }
                if      (line.startsWith("ID:"))        id        = line.substring(3).trim();
                else if (line.startsWith("TITLE:"))     title     = line.substring(6).trim();
                else if (line.startsWith("COMPLETED:")) completed = Boolean.parseBoolean(line.substring(10).trim());
                else if (line.startsWith("DEADLINE:"))  { String dl = line.substring(9).trim(); deadline = dl.equals("none") ? null : LocalDate.parse(dl, Task.DATE_FMT); }
                else if (line.startsWith("CREATED:"))   created   = LocalDateTime.parse(line.substring(8).trim(), Task.DATETIME_FMT);
                else if (line.equals("DESC:"))          { readingDesc = true; desc = new StringBuilder(); }
                else if (line.isBlank() && id != null)  { tasks.add(new Task(id, title, desc.toString(), completed, deadline, created)); id = null; title = ""; completed = false; deadline = null; desc = new StringBuilder(); }
            }
            if (id != null) tasks.add(new Task(id, title, desc.toString(), completed, deadline, created));
        } catch (IOException e) {
            System.err.println("[TaskFileHandler] Load failed: " + e.getMessage());
        }
        return tasks;
    }
}
