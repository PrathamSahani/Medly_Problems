import java.util.ArrayList;
import java.util.Scanner;

class Note {
    public String title;
    public String description;
    public ArrayList<String> tags;
    public String priority;

    public Note(String title, String description, ArrayList<String> tags, String priority) {
        this.title = title;
        this.description = description;
        this.tags = tags;
        this.priority = priority;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ArrayList<String> getTags() {
        return tags;
    }

    public void setTags(ArrayList<String> tags) {
        this.tags = tags;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    @Override
    public String toString() {
        return "Title: " + title + "\nPriority: " + priority + "\nTags: " + tags + "\nDescription:\n" + description;
    }
}

public class NotesApp {
    public static ArrayList<Note> notes = new ArrayList<>();
    public static Scanner scanner = new Scanner(System.in);

    // ANSI escape codes for terminal formatting
    public static final String BOLD = "\u001B[1m";
   // Write the ASNI same as the above-mentioned ANSI values for Bold, 
   // Write for Italic, Underline, Strike, Text Color, and Background Color.

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== Notes Application ===");
            System.out.println("1. Create Note");
            System.out.println("2. View All Notes");
            System.out.println("3. Open Note");
            System.out.println("4. Edit Note");
            System.out.println("5. Delete Note");
            System.out.println("6. Exit");
            System.out.print("Enter your choice: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1 -> createNote();
                case 2 -> viewAllNotes();
                case 3 -> processNoteAction("open");
                case 4 -> processNoteAction("edit");
                case 5 -> processNoteAction("delete");
                case 6 -> {
                    System.out.println("Exiting... Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice! Please try again.");
            }
        }
    }

    private static void processNoteAction(String action) {
        // Implement process note action logic here
    }

    public static void createNote() {
        // Implement create note logic here
    }

    public static void viewAllNotes() {
        // Implement view all notes logic here
    }

    public static void openNote(int index) {
        // Implement open note logic here
    }

    public static void editNote(int index) {
        // Implement edit note logic here
    }

    public static void deleteNote(int index) {
        // Implement delete note logic here
    }

    public static String applyFormattingInteractive(String text) {
        // Implement apply formatting interactive logic here
        return text;
    }

    private static String applyFormatting(int choice, String substring) {
        // Implement apply formatting logic here
        return substring;
    }

    private static String applyBold(String substring) {
        // Implement bold formatting logic here
        return substring;
    }

    private static String applyItalic(String substring) {
        // Implement italic formatting logic here
        return substring;
    }

    private static String applyUnderline(String substring) {
        // Implement underline formatting logic here
        return substring;
    }

    private static String applyStrikethrough(String substring) {
        // Implement strikethrough formatting logic here
        return substring;
    }

    private static String applyTextColor(String substring) {
        // Implement text color formatting logic here
        return substring;
    }

    private static String applyBackgroundColor(String substring) {
        // Implement background color formatting logic here
        return substring;
    }
}
