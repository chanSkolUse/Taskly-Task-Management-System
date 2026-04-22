package fileHandling;

import model.Note;

import java.awt.Color;
import java.io.*;
import java.time.LocalDateTime;
import java.util.*;

/**
 * NoteFileHandler.java — reads/writes notes to notes.txt
 *
 * Format per block (blank line between blocks):
 *   ID:<uuid>
 *   TITLE:<title>
 *   COLOR:<#RRGGBB>
 *   CREATED:<yyyy-MM-dd HH:mm:ss>
 *   MODIFIED:<yyyy-MM-dd HH:mm:ss>
 *   CONTENT:
 *   <content lines>
 *   END_CONTENT
 */
public class NoteFileHandler {

    private static final String FILE_PATH = "notes.txt";

    public void saveAll(List<Note> notes) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_PATH))) {
            for (Note note : notes) {
                pw.println("ID:"       + note.getNoteID());
                pw.println("TITLE:"    + note.getTitle());
                pw.println("COLOR:"    + Note.colorToHex(note.getColor()));
                pw.println("CREATED:"  + note.getDateCreatedStr());
                pw.println("MODIFIED:" + note.getDateModifiedStr());
                pw.println("CONTENT:");
                for (String line : note.getContent().split("\n", -1)) pw.println(line);
                pw.println("END_CONTENT");
                pw.println();
            }
        } catch (IOException e) {
            System.err.println("[NoteFileHandler] Save failed: " + e.getMessage());
        }
    }

    public List<Note> loadAll() {
        List<Note>    notes = new ArrayList<>();
        File          file  = new File(FILE_PATH);
        if (!file.exists()) return notes;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String        line;
            String        id = null, title = "";
            Color         color    = new Color(0xB0B0B0);
            LocalDateTime created  = LocalDateTime.now(), modified = LocalDateTime.now();
            StringBuilder content  = new StringBuilder();
            boolean       readingContent = false;

            while ((line = br.readLine()) != null) {
                if (readingContent) {
                    if (line.equals("END_CONTENT")) {
                        readingContent = false;
                        if (content.length() > 0 && content.charAt(content.length()-1) == '\n')
                            content.deleteCharAt(content.length()-1);
                    } else { content.append(line).append("\n"); }
                    continue;
                }
                if      (line.startsWith("ID:"))       id       = line.substring(3).trim();
                else if (line.startsWith("TITLE:"))    title    = line.substring(6).trim();
                else if (line.startsWith("COLOR:"))    color    = Note.hexToColor(line.substring(6).trim());
                else if (line.startsWith("CREATED:"))  created  = LocalDateTime.parse(line.substring(8).trim(), Note.FMT);
                else if (line.startsWith("MODIFIED:")) modified = LocalDateTime.parse(line.substring(9).trim(), Note.FMT);
                else if (line.equals("CONTENT:"))      { readingContent = true; content = new StringBuilder(); }
                else if (line.isBlank() && id != null) { notes.add(new Note(id, title, content.toString(), color, created, modified)); id = null; title = ""; color = new Color(0xB0B0B0); }
            }
            if (id != null) notes.add(new Note(id, title, content.toString(), color, created, modified));
        } catch (IOException e) {
            System.err.println("[NoteFileHandler] Load failed: " + e.getMessage());
        }
        return notes;
    }
}
