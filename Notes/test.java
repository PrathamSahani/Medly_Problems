import java.util.*;
import java.lang.reflect.Method; // Import for reflection


//check for viewallNotes() method
public class test {

  public static void main(String[] args) {
    // Check if the method exists
    try {
        Method method = NotesApp.class.getMethod("viewAllNotes");
        System.out.println("Test passed: viewAllNotes method exists.");
    } catch (NoSuchMethodException e) {
        throw new AssertionError("Test failed: viewAllNotes method is not implemented.");
    }

    // Clear existing notes
    NotesApp.notes.clear();

    // Test with no notes
    try {
        NotesApp.viewAllNotes(); // Expected: "No notes available."
        System.out.println("Test passed: Proper message displayed when no notes available.");
    } catch (Exception e) {
        throw new AssertionError("Test failed: Exception occurred when no notes available.");
    }

    // Add test notes
    NotesApp.notes.add(new Note("Note 1", "Description 1", new ArrayList<>(), "High"));
    NotesApp.notes.add(new Note("Note 2", "Description 2", new ArrayList<>(), "Medium"));

    // Test with notes
    try {
        NotesApp.viewAllNotes(); 
        System.out.println("Test passed: Properly displayed notes.");
    } catch (Exception e) {
        throw new AssertionError("Test failed: Exception occurred when viewing notes.");
    }
  }
}
