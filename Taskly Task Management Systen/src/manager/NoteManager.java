package manager;

import fileHandling.NoteFileHandler;
import model.Note;

import java.util.*;

public class NoteManager extends Note{

    private static NoteFileHandler noteFileHandler = new NoteFileHandler();
    private static HashMap<String, Note> notes = new HashMap<>();

    public NoteManager(){
        notes = noteFileHandler.loadTasks();
    }

    //add note
    public void addTask(Note note){
        notes.put(note.getTitle(), note);
        noteFileHandler.saveTasksToFile(notes);
        System.out.println("Note Successfully Saved to File");
    }

    //delete note
    public void deleteNote(String title){
        if(notes.containsKey(title)){
            notes.remove(title);
            noteFileHandler.saveTasksToFile(notes);
            System.out.println("Note Successfully deleted");
        } else {
            System.out.println("Note with title '" + title + "' not found.");
        }
    }

    //Search note
    public boolean searchNote(String title){
        if(notes.containsKey(title)){
            System.out.println("Note Title: " + notes.get(title).getTitle());
            return true;
        } else {
            System.out.println("Note with title '" + title + "' not found.");
            return false;
        }
    }

    //update note
    public void updateNote(String title, Note note){
        notes.replace(title, notes.get(title), note);
        noteFileHandler.saveTasksToFile(notes);
        System.out.println("Note Successfully updated");
    }

    public void saveNotesToFile(){
        noteFileHandler.saveTasksToFile(notes);
        System.out.println("Note Successfully Saved to File");
    }


    public void displayAllNoteDetails(){
        notes = noteFileHandler.loadTasks();
        for(Note note : notes.values()){
            System.out.println("==================================================================");
            System.out.println("Note Title: " + notes.get(note.getTitle()).getTitle());
            System.out.println("Note Content: " + notes.get(note.getTitle()).getContent());
            System.out.println("Date Created: " + notes.get(note.getTitle()).getDateCreated());
            System.out.println("Date Modified: " + notes.get(note.getTitle()).getDateModified());
            System.out.println("==================================================================");
        }
    }

    public void viewAllNotes(){}


}

