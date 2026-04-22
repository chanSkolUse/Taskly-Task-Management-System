package model;

import java.awt.Color;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Note.java — Data model for a single note.
 * Fields: noteID, title, content, color, dateCreated, dateModified
 */
public class Note {

    public static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String        noteID;
    private       String        title;
    private       String        content;
    private       Color         color;
    private final LocalDateTime dateCreated;
    private       LocalDateTime dateModified;

    public Note(String title, String content, Color color) {
        this.noteID       = UUID.randomUUID().toString();
        this.title        = title;
        this.content      = content;
        this.color        = color;
        this.dateCreated  = LocalDateTime.now();
        this.dateModified = LocalDateTime.now();
    }

    public Note(String noteID, String title, String content, Color color,
                LocalDateTime dateCreated, LocalDateTime dateModified) {
        this.noteID       = noteID;
        this.title        = title;
        this.content      = content;
        this.color        = color;
        this.dateCreated  = dateCreated;
        this.dateModified = dateModified;
    }

    public String        getNoteID()       { return noteID; }
    public String        getTitle()        { return title; }
    public String        getContent()      { return content; }
    public Color         getColor()        { return color; }
    public LocalDateTime getDateCreated()  { return dateCreated; }
    public LocalDateTime getDateModified() { return dateModified; }
    public String        getDateCreatedStr()  { return dateCreated.format(FMT); }
    public String        getDateModifiedStr() { return dateModified.format(FMT); }

    public void setTitle(String title)    { this.title = title; this.dateModified = LocalDateTime.now(); }
    public void setContent(String c)      { this.content = c;   this.dateModified = LocalDateTime.now(); }
    public void setColor(Color c)         { this.color = c;     this.dateModified = LocalDateTime.now(); }

    public static String colorToHex(Color c) {
        return String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());
    }

    public static Color hexToColor(String hex) {
        try { return Color.decode(hex); }
        catch (NumberFormatException e) { return new Color(0xB0B0B0); }
    }
}
