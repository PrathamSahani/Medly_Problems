import java.util.*;

class Note {
    String title;
    String description;
    String priority;
    String password;
    boolean isPasswordProtected;

    public Note(String title, String description, String priority) {
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.isPasswordProtected = false;
        this.password = "";
    }
}

// Create User class with String username, String password and List<Note> notes

class NotesApp {
    public static Scanner scanner = new Scanner(System.in);
    public static Map<String, User> users = new HashMap<>();

    public static void main(String[] args) {
        while (true) {
            System.out.println("1. Login\n2. Registration\n3. Exit");
            System.out.print("Choose an Option: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1 -> login();
                case 2 -> register();
                case 3 -> {
                    System.out.println("Exiting...");
                    return;
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    // Create Method for register() with username >=3 and password >=8 condition 

    // Create Method for login() to validate registration() crediantials
   

    public static void userMenu(User user) {
        while (true) {
            System.out.println("1. Create Note\n2. Edit Note\n3. Delete Note\n4. View Notes by Priority\n5. View All Notes\n6. Create Groups\n7. Logout");
            System.out.print("Choose an Option: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline
    
            switch (choice) {
                case 1 -> createNote(user);
                case 2 -> editNote(user);
                case 3 -> deleteNote(user);
                case 4 -> viewNotesByPriority(user);
                case 5 -> viewAllNotes(user); // New option for viewing all notes
                case 6 -> createGroup(user);
                case 7 -> {
                    System.out.println("Logged out.");
                    return;
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }


    //  Create Method for createNote(User use ) 
    

    // Create Method for viewAllNotes(User user)
   
    // Create Method for editNote(User user)

   // Create Method for deleteNote(User user)

   // Create Method for viewNotesByPriority(User user)

    // Create Method for createGroup(User user)

    public static void displayNotes(User user) {
        for (int i = 0; i < user.notes.size(); i++) {
            System.out.println((i + 1) + ". " + user.notes.get(i).title);
        }
    }
}