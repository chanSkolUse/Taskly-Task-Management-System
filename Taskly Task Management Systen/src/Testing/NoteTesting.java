package Testing;

import manager.NoteManager;
import model.Note;

import java.util.*;

public class NoteTesting {

    public static void main(String[] args){
        NoteManager noteManager = new NoteManager();
        Scanner scan = new Scanner(System.in);

        boolean exit = false;
        while(!exit){
            System.out.println("1. Add Note");
            System.out.println("2. Delete Note");
            System.out.println("3. Search Note");
            System.out.println("4. Update Note");
            System.out.println("5. View All Notes");
            System.out.println("6. Save Notes to File");
            System.out.println("7. Exit");

            System.out.print("Enter your choice: ");
            int choice = scan.nextInt();
            scan.nextLine(); // Consume newline

            String dateCreated;
            switch(choice){
                case 1:
                    System.out.print("Enter note title: ");
                    String title = scan.nextLine();

                    System.out.print("Enter note content: ");
                    String content = scan.nextLine();
                    scan.nextLine(); // Consume newline

                    dateCreated = java.time.LocalDate.now().toString();
                    String dateModified = java.time.LocalDate.now().toString();

                    Note newNote = new Note(title, content, dateCreated, dateModified);
                    noteManager.addTask(newNote);
                    break;
                case 2:
                    System.out.print("Enter note title to delete: ");
                    String titleToDelete = scan.nextLine();

                    noteManager.deleteNote(titleToDelete);
                    break;
                case 3:
                    System.out.print("Enter note title to search: ");
                    String titleToSearch = scan.nextLine();

                    noteManager.searchNote(titleToSearch);
                    break;
                case 4:
                    System.out.print("Enter task title to Update: ");
                    String searchTitle = scan.nextLine();
                    scan.nextLine();

                    boolean isNoteFound = noteManager.searchNote(searchTitle);

                    if(isNoteFound){
                        System.out.print("Enter a new note title: ");
                        String newTitle = scan.nextLine();

                        System.out.print("Enter a new content: ");
                        String newContent = scan.nextLine();
                        scan.nextLine(); // Consume newline

                        System.out.println("Enter date modified (optional, press Enter to skip): ");
                        String newDateModified = scan.nextLine();
                        if(newDateModified == null || newDateModified.isEmpty()){
                            newDateModified = java.time.LocalDate.now().toString();
                        }

                        dateCreated = java.time.LocalDate.now().toString();

                        Note note = new Note(newTitle, newContent, dateCreated, newDateModified);
                        noteManager.updateNote(searchTitle, note);
                    }else{
                        System.out.println("Note with title '" + searchTitle + "' not found. Cannot update.");
                        break;
                    }
                    break;
                case 5:
                    noteManager.displayAllNoteDetails();
                    break;
                case 6:
                    noteManager.saveNotesToFile();
                    break;
                case 7:
                    exit = true;
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }

    }
}
