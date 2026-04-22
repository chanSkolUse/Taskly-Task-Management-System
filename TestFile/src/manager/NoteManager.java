package manager;

import fileHandling.NoteFileHandler;
import model.Note;

import java.awt.Color;
import java.util.*;
import java.util.stream.Collectors;

/**
 * NoteManager.java
 * -----------------
 * Business logic for notes. Uses LinkedHashMap<String, Note> (noteID → Note)
 * as the primary data structure for O(1) lookup while preserving insertion order.
 */
public class NoteManager {

    private static NoteManager instance;

    // ── HashMap: noteID → Note (preserves insertion order) ────────────────────
    private final LinkedHashMap<String, Note> noteMap = new LinkedHashMap<>();
    private final NoteFileHandler fileHandler;

    private NoteManager() {
        fileHandler = new NoteFileHandler();
        loadFromFile();
    }

    public static NoteManager getInstance() {
        if (instance == null) instance = new NoteManager();
        return instance;
    }

    // ── File I/O ──────────────────────────────────────────────────────────────

    private void loadFromFile() {
        noteMap.clear();
        for (Note n : fileHandler.loadAll()) noteMap.put(n.getNoteID(), n);
    }

    private void persist() {
        fileHandler.saveAll(new ArrayList<>(noteMap.values()));
    }

    // ── CRUD ──────────────────────────────────────────────────────────────────

    /** Create a new note, store in map, persist. */
    public Note addNote(String title, String content, Color color) {
        Note note = new Note(title, content, color);
        noteMap.put(note.getNoteID(), note);
        persist();
        return note;
    }

    /** Update note fields (setters auto-update dateModified), then persist. */
    public void updateNote(Note note, String newTitle, String newContent, Color newColor) {
        note.setTitle(newTitle);
        note.setContent(newContent);
        note.setColor(newColor);
        persist();
    }

    /** Delete by object reference. */
    public void deleteNote(Note note) {
        noteMap.remove(note.getNoteID());
        persist();
    }

    /** Delete by noteID. */
    public void deleteNoteById(String noteID) {
        noteMap.remove(noteID);
        persist();
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    /** All notes in insertion order (unmodifiable). */
    public List<Note> getAllNotes() {
        return Collections.unmodifiableList(new ArrayList<>(noteMap.values()));
    }

    /** Case-insensitive search on title + content. */
    public List<Note> search(String query) {
        if (query == null || query.isBlank()) return getAllNotes();
        String q = query.toLowerCase();
        return noteMap.values().stream()
            .filter(n -> n.getTitle().toLowerCase().contains(q)
                      || n.getContent().toLowerCase().contains(q))
            .collect(Collectors.toList());
    }

    /** O(1) lookup by ID. */
    public Note findById(String noteID) {
        return noteMap.get(noteID);
    }
}
