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

public class NotesAp {
    public static ArrayList<Note> notes = new ArrayList<>();
    public static Scanner scanner = new Scanner(System.in);

    // ANSI escape codes for terminal formatting
    public static final String BOLD = "\u001B[1m";
    public static final String ITALIC = "\u001B[3m";
    public static final String UNDERLINE = "\u001B[4m";
    public static final String STRIKETHROUGH = "\u001B[9m";
    public static final String RESET = "\u001B[0m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String MAGENTA = "\u001B[35m";
    public static final String CYAN = "\u001B[36m";
    public static final String WHITE = "\u001B[37m";
    public static final String BG_RED = "\u001B[41m";
    public static final String BG_GREEN = "\u001B[42m";
    public static final String BG_YELLOW = "\u001B[43m";
    public static final String BG_BLUE = "\u001B[44m";
    public static final String BG_MAGENTA = "\u001B[45m";
    public static final String BG_CYAN = "\u001B[46m";
    public static final String BG_WHITE = "\u001B[47m";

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
                    scanner.close(); // Closing the scanner resource
                    return;
                }
                default -> System.out.println("Invalid choice! Please try again.");
            }
        }
    }

    private static void processNoteAction(String action) {
        if (notes.isEmpty()) {
            System.out.println("No notes available.");
            return;
        }

        System.out.printf("Enter note number to %s: ", action);
        int noteNumber = scanner.nextInt();
        scanner.nextLine(); // Consume newline

        // Validate the note number within bounds
        if (noteNumber < 1 || noteNumber > notes.size()) {
            System.out.println("Invalid note number! Please try again.");
            return;
        }

        switch (action) {
            case "open" -> openNote(noteNumber - 1);
            case "edit" -> editNote(noteNumber - 1);
            case "delete" -> deleteNote(noteNumber - 1);
        }
    }

    public static void createNote() {
        System.out.print("Enter Title: ");
        String title = scanner.nextLine().trim();
        if (title.isEmpty()) {
            System.out.println("Title cannot be empty.");
            return;
        }

        System.out.print("Enter Description: ");
        String description = scanner.nextLine();

        System.out.print("Enter tags (comma-separated): ");
        ArrayList<String> tags = new ArrayList<>();
        for (String tag : scanner.nextLine().split(",")) {
            if (!tag.trim().isEmpty()) tags.add(tag.trim());
        }

        System.out.print("Enter priority (High, Medium, Low): ");
        String priority = scanner.nextLine();
        if (!priority.equalsIgnoreCase("High") && !priority.equalsIgnoreCase("Medium") && !priority.equalsIgnoreCase("Low")) {
            System.out.println("Invalid priority! Defaulting to Low.");
            priority = "Low";
        }

        description = applyFormattingInteractive(description);

        notes.add(new Note(title, description, tags, priority));
        System.out.println("Note created successfully!");
    }

    public static void viewAllNotes() {
        if (notes.isEmpty()) {
            System.out.println("No notes available.");
            return;
        }
        System.out.println("\nAll Notes:");
        for (int i = 0; i < notes.size(); i++) {
            System.out.println((i + 1) + ". " + notes.get(i).getTitle());
        }
    }

    public static void openNote(int index) {
        // Validate the index before accessing
        if (index < 0 || index >= notes.size()) {
            System.out.println("Invalid note index!");
            return;
        }
        System.out.println("\n" + notes.get(index));
    }

    public static void editNote(int index) {
        // Validate the index before accessing
        if (index < 0 || index >= notes.size()) {
            System.out.println("Invalid note index!");
            return;
        }
        Note note = notes.get(index);

        System.out.println("Editing Note: " + note.getTitle());
        System.out.print("Enter new Title (leave blank to keep current): ");
        String newTitle = scanner.nextLine().trim();
        if (!newTitle.isBlank()) {
            note.setTitle(newTitle);
        }

        System.out.print("Enter new Description (leave blank to keep current): ");
        String newDescription = scanner.nextLine().trim();
        if (!newDescription.isBlank()) {
            newDescription = applyFormattingInteractive(newDescription);
            note.setDescription(newDescription);
        }

        System.out.println("Note updated successfully!");
    }

    public static void deleteNote(int index) {
        // Validate the index before accessing
        if (index < 0 || index >= notes.size()) {
            System.out.println("Invalid note index!");
            return;
        }
        notes.remove(index);
        System.out.println("Note deleted successfully!");
    }

    public static String applyFormattingInteractive(String text) {
        StringBuilder formattedText = new StringBuilder(text);
        while (true) {
            System.out.println("\nFormatting Options:");
            System.out.println("1. Bold a section");
            System.out.println("2. Italicize a section");
            System.out.println("3. Underline a section");
            System.out.println("4. Strike-through a section");
            System.out.println("5. Change Text Color");
            System.out.println("6. Change Background Color");
            System.out.println("7. Done");
            System.out.print("Enter your choice: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline
    
            if (choice == 7) {
                break;
            }
    
            System.out.print("Do you want to apply formatting to all text? (yes/no): ");
            String applyToAll = scanner.nextLine().trim().toLowerCase();
    
            int start = 0, end = formattedText.length(); // Default for all text
            if (applyToAll.equals("no")) {
                System.out.print("Enter the start index (0-based): ");
                start = scanner.nextInt();
                System.out.print("Enter the end index (exclusive): ");
                end = scanner.nextInt();
                scanner.nextLine(); // Consume newline
    
                if (start < 0 || end > formattedText.length() || start >= end) {
                    System.out.println("Invalid indices. Try again.");
                    continue;
                }
            }
    
            String substring = formattedText.substring(start, end);
            String formattedSubstring = applyFormatting(choice, substring);
            formattedText.replace(start, end, formattedSubstring);
        }
        return formattedText.toString();
    }
    
    private static String applyFormatting(int choice, String substring) {
        switch (choice) {
            case 1:
                return applyBold(substring);
            case 2:
                return applyItalic(substring);
            case 3:
                return applyUnderline(substring);
            case 4:
                return applyStrikethrough(substring);
            case 5:
                return applyTextColor(substring);
            case 6:
                return applyBackgroundColor(substring);
            default:
                System.out.println("Invalid choice! Please try again.");
                return substring;
        }
    }
    
    private static String applyBold(String substring) {
        return BOLD + substring + RESET;
    }
    
    private static String applyItalic(String substring) {
        return ITALIC + substring + RESET;
    }
    
    private static String applyUnderline(String substring) {
        return UNDERLINE + substring + RESET;
    }
    
    private static String applyStrikethrough(String substring) {
        return STRIKETHROUGH + substring + RESET;
    }
    
    private static String applyTextColor(String substring) {
        System.out.print("Enter text color (Red, Green, Yellow, Blue, Magenta, Cyan, White): ");
        String color = scanner.nextLine().trim().toLowerCase();
        switch (color) {
            case "red":
                return RED + substring + RESET;
            case "green":
                return GREEN + substring + RESET;
            case "yellow":
                return YELLOW + substring + RESET;
            case "blue":
                return BLUE + substring + RESET;
            case "magenta":
                return MAGENTA + substring + RESET;
            case "cyan":
                return CYAN + substring + RESET;
            case "white":
                return WHITE + substring + RESET;
            default:
                System.out.println("Invalid color! Defaulting to white.");
                return WHITE + substring + RESET;
        }
    }
    
    private static String applyBackgroundColor(String substring) {
        System.out.print("Enter background color (Red, Green, Yellow, Blue, Magenta, Cyan, White): ");
        String color = scanner.nextLine().trim().toLowerCase();
        switch (color) {
            case "red":
                return BG_RED + substring + RESET;
            case "green":
                return BG_GREEN + substring + RESET;
            case "yellow":
                return BG_YELLOW + substring + RESET;
            case "blue":
                return BG_BLUE + substring + RESET;
            case "magenta":
                return BG_MAGENTA + substring + RESET;
            case "cyan":
                return BG_CYAN + substring + RESET;
            case "white":
                return BG_WHITE + substring + RESET;
            default:
                System.out.println("Invalid color! Defaulting to white.");
                return BG_WHITE + substring + RESET;
        }
    }
}
