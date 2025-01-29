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

class User {
    String username;
    String password;
    List<Note> notes;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.notes = new ArrayList<>();
    }
}

public class NotesApp {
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

    public static void register() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        if (username.length() < 3) {
            System.out.println("Username must be at least 3 characters long. Try again.");
            return;
        }
    
        System.out.print("Enter password: ");
        String password = scanner.nextLine();
        if (password.length() < 8) {
            System.out.println("Password must be at least 8 characters long. Try again.");
            return;
        }
    
        if (users.containsKey(username)) {
            System.out.println("Username already exists. Try again.");
        } else {
            users.put(username, new User(username, password));
            System.out.println("Registration successful.");
        }
    }
    public static void login() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        User user = users.get(username);
        if (user != null && user.password.equals(password)) {
            System.out.println("Login successful.");
            userMenu(user);
        } else {
            System.out.println("Invalid username or password.");
        }
    }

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
    public static void createNote(User user) {
        System.out.print("Enter title: ");
        String title = scanner.nextLine();
        if (title.isEmpty()) {
            System.out.println("Title cannot be empty.");
            return;
        }
    
        System.out.print("Enter description: ");
        String description = scanner.nextLine();
        if (description.isEmpty()) {
            System.out.println("Description cannot be empty.");
            return;
        }
    
        System.out.print("Enter priority (low, medium, high): ");
        String priority = scanner.nextLine().toLowerCase();
        if (!priority.equals("low") && !priority.equals("medium") && !priority.equals("high")) {
            System.out.println("Invalid priority. Defaulting to 'low'.");
            priority = "low";
        }
    
        Note note = new Note(title, description, priority);
    
        System.out.print("Do you want to set a password for this note? (yes/no): ");
        String passwordChoice = scanner.nextLine().toLowerCase();
        if (passwordChoice.equals("yes")) {
            System.out.print("Set password: ");
            note.password = scanner.nextLine();
            if (note.password.length() < 8) {
                System.out.println("Password must be at least 8 characters long.");
                return;
            }
            note.isPasswordProtected = true;
        }
    
        user.notes.add(note);
        System.out.println("Note created successfully.");
    }
    public static void viewAllNotes(User user) {
        if (user.notes.isEmpty()) {
            System.out.println("No notes available.");
            return;
        }
    
        System.out.println("All Notes:");
        for (int i = 0; i < user.notes.size(); i++) {
            Note note = user.notes.get(i);
            String displayTitle = note.isPasswordProtected ? "****" : note.title;
            System.out.println((i + 1) + ". " + displayTitle);
        }
    
        System.out.print("Enter the note number to view its details: ");
        int noteIndex = scanner.nextInt() - 1;
        scanner.nextLine(); // Consume newline
    
        if (noteIndex >= 0 && noteIndex < user.notes.size()) {
            Note note = user.notes.get(noteIndex);
            if (note.isPasswordProtected) {
                System.out.print("This note is password-protected. Enter the password: ");
                String enteredPassword = scanner.nextLine();
                if (!enteredPassword.equals(note.password)) {
                    System.out.println("Incorrect password. Cannot view the note.");
                    return;
                }
            }
    
            System.out.println("Title: " + note.title);
            System.out.println("Description: " + note.description);
            System.out.println("Priority: " + note.priority);
        } else {
            System.out.println("Invalid note number.");
        }
    }

    public static void editNote(User user) {
        if (user.notes.isEmpty()) {
            System.out.println("No notes to edit.");
            return;
        }
    
        displayNotes(user);
        System.out.print("Enter note number to edit: ");
        int noteIndex = scanner.nextInt() - 1;
        scanner.nextLine(); // Consume newline
    
        if (noteIndex >= 0 && noteIndex < user.notes.size()) {
            Note note = user.notes.get(noteIndex);
    
            if (note.isPasswordProtected) {
                System.out.print("This note is password-protected. Enter the password: ");
                String enteredPassword = scanner.nextLine();
                if (!enteredPassword.equals(note.password)) {
                    System.out.println("Incorrect password. Cannot edit the note.");
                    return;
                }
            }
    
            System.out.print("Enter new title: ");
            String newTitle = scanner.nextLine();
            if (newTitle.isEmpty()) {
                System.out.println("Title cannot be empty.");
                return;
            }
    
            System.out.print("Enter new description: ");
            String newDescription = scanner.nextLine();
            if (newDescription.isEmpty()) {
                System.out.println("Description cannot be empty.");
                return;
            }
    
            System.out.print("Enter new priority (low, medium, high): ");
            String newPriority = scanner.nextLine().toLowerCase();
            if (!newPriority.equals("low") && !newPriority.equals("medium") && !newPriority.equals("high")) {
                System.out.println("Invalid priority. Defaulting to 'low'.");
                newPriority = "low";
            }
    
            note.title = newTitle;
            note.description = newDescription;
            note.priority = newPriority;
    
            System.out.println("Note updated successfully.");
        } else {
            System.out.println("Invalid note number.");
        }
    }
    public static void deleteNote(User user) {
        if (user.notes.isEmpty()) {
            System.out.println("No notes to delete.");
            return;
        }

        displayNotes(user);
        System.out.print("Enter note number to delete: ");
        int noteIndex = scanner.nextInt() - 1;
        scanner.nextLine(); // Consume newline

        if (noteIndex >= 0 && noteIndex < user.notes.size()) {
            System.out.print("Are you sure you want to delete this note? (yes/no): ");
            String confirmation = scanner.nextLine().toLowerCase();
            if (confirmation.equals("yes")) {
                user.notes.remove(noteIndex);
                System.out.println("Note deleted successfully.");
            } else {
                System.out.println("Delete canceled.");
            }
        } else {
            System.out.println("Invalid note number.");
        }
    }
    public static void viewNotesByPriority(User user) {
        System.out.println("Enter priority to view (low, medium, high): ");
        String priority = scanner.nextLine().toLowerCase();

        boolean found = false;
        for (int i = 0; i < user.notes.size(); i++) {
            Note note = user.notes.get(i);
            if (note.priority.equals(priority)) {
                System.out.println("Note " + (i + 1) + ": " + note.title);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No notes found with priority " + priority + ".");
        }
    }

    public static void createGroup(User user) {
        if (users.size() <= 1) {
            System.out.println("No other users registered.");
            return;
        }
    
        System.out.println("Registered users:");
        List<String> usernames = new ArrayList<>(users.keySet());
        usernames.remove(user.username); // Exclude the logged-in user
    
        for (int i = 0; i < usernames.size(); i++) {
            System.out.println((i + 1) + ". " + usernames.get(i));
        }
    
        System.out.print("Enter the user number to share notes with: ");
        int userIndex = scanner.nextInt() - 1;
        scanner.nextLine(); // Consume newline
    
        if (userIndex >= 0 && userIndex < usernames.size()) {
            User targetUser = users.get(usernames.get(userIndex));
            displayNotes(user);
            System.out.print("Enter note number to share: ");
            int noteIndex = scanner.nextInt() - 1;
            scanner.nextLine(); // Consume newline
    
            if (noteIndex >= 0 && noteIndex < user.notes.size()) {
                Note originalNote = user.notes.get(noteIndex);
                Note sharedNote = new Note(originalNote.title, originalNote.description, originalNote.priority);
                sharedNote.isPasswordProtected = originalNote.isPasswordProtected;
                sharedNote.password = originalNote.password;
    
                targetUser.notes.add(sharedNote);
                System.out.println("Note shared successfully.");
            } else {
                System.out.println("Invalid note number.");
            }
        } else {
            System.out.println("Invalid user number.");
        }
    }

    public static void displayNotes(User user) {
        for (int i = 0; i < user.notes.size(); i++) {
            System.out.println((i + 1) + ". " + user.notes.get(i).title);
        }
    }
}