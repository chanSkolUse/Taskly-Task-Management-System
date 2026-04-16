package fileHandling;

import model.Note;
import model.Task;

import java.io.*;
import java.util.HashMap;


public class NoteFileHandler {
    private static final String NOTE_FILE = "notes.txt";

    public void saveTasksToFile(HashMap<String, Note> notes) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(NOTE_FILE))) {
            for (Note note : notes.values()) {
                writer.write(
                        note.getTitle() + "," +
                                note.getContent() + "," +
                                note.getDateCreated() + "," +
                                note.getDateModified()
                );
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    public HashMap<String, Note> loadTasks() {
        HashMap<String, Note> notes = new HashMap<>();

        File file = new File(NOTE_FILE);
        if (!file.exists()) {
            return notes; // return empty if no file yet
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(NOTE_FILE))) {

            String line;

            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");

                if (data.length == 4) {
                    String title = data[0];
                    String content = data[1];
                    String dateCreated = data[2];
                    String dateModified = data[3];

                    Note note = new Note(title, content, dateCreated, dateModified);
                    notes.put(title, note);
                }
            }

        } catch (IOException e) {
            System.out.println("Error loading tasks: " + e.getMessage());
        }
        return notes;
    }

}

