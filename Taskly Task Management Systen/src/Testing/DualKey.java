package Testing;

import java.util.*;

import java.util.HashMap;
import java.util.Map;

public class DualKey {
    // Two maps pointing to the same Data objects
    private Map<String, User> nameMap = new HashMap<>();
    private Map<Integer, User> idMap = new HashMap<>();

    // Internal Data Object
    class User {
        String name;
        int id;
        String role;

        User(String name, int id, String role) {
            this.name = name;
            this.id = id;
            this.role = role;
        }
    }

    // Add to both maps
    public void addUser(String name, int id, String role) {
        User user = new User(name, id, role);
        nameMap.put(name, user);
        idMap.put(id, user);
    }

    // Lookup by Name
    public boolean getByName(String name) {

        if(name.equals(nameMap.get(name))){

            return true;
        }else{
            return false;
        }
    }



    // Lookup by ID
    public User getById(int id) {
        return idMap.get(id);
    }

    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);
        DualKey registry = new DualKey();

        registry.addUser("Alice", 101, "Developer");
        registry.addUser("Andrew E", 102, "Gwapo");


        System.out.print("Enter name to search:");
        String nameInput = scan.nextLine();

        if(!registry.getByName(nameInput)){
        }else{
            System.out.println("Person Not Found");
        }


        System.out.println("Enter ID to search:");
        int idInput = scan.nextInt();
        // Now you can use either!
//        if(idInput == ){
            System.out.println("Find by ID: " + registry.getById(101).role);
//        }
    }
}
