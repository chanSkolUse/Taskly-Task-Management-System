package manager;

import model.Note;

import java.util.*;

public class NotesManager extends Note{
    HashMap<String, Note> notes = new HashMap<>();

    public NotesManager(String title, String content) {
        super(title, content);
    }

    public void addTask(Note note){
        notes.put(note.getTitle(), note);
    }

    public void deleteNote(String title){
        if(notes.containsKey(title)){
            notes.remove(title);
            System.out.println("Task Successfully deleted");
        } else {
            System.out.println("Task with title '" + title + "' not found.");
        }
    }

    public boolean searchNote(int noteId, String title){
        if(notes.containsKey(title)){
            System.out.println("Task Title: " + notes.get(title).getTitle());
            return true;
            //viewTask(title);
        } else {
            System.out.println("Task with title '" + title + "' not found.");
            return false;
        }
    }

    public void updateNote(String title, String content){
        Note note = new Note(title, content);
        notes.replace(title, );
        System.out.println("Task Successfully updated");
    }

    public void viewAllNotes(){

    }

    public static void main(String[] args){
        Scanner scan = new Scanner(System.in);

    }
}

