package model;

public class Note {
    private int noteId;
    private String title;
    private String content;
    private String dateCreated;
    private String dateModified;

    public Note() {}

    public Note(String title, String content, String dateCreated, String dateModified) {
        this.title = title;
        this.content = content;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
    }

    public String getTitle() {return title;}
    public void setTitle(String title) {this.title = title;}

    public String getContent() {return content;}
    public void setContent(String content) {this.content = content;}

    public String getDateCreated() {return dateCreated;}
    public void setDateCreated(String dateCreated) {this.dateCreated = dateCreated;}

    public void setDateModified(String dateModified) {this.dateModified = dateModified;}
    public String getDateModified() {return dateModified;}

    public int getNoteId() {return noteId;}
    public void setNoteId(int noteId) {this.noteId = noteId;}

    public void displayNote(){

    }
}
