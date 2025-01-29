import java.io.*;
import java.util.*;

// Notes delete successfully
public class test {

  public static void main(String[] args) {
    // Redirect system output to capture the console output
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    System.setOut(new PrintStream(outputStream));

    // Simulate the input sequence
    String input =
      "2\nuser1\npassword123\n1\nuser1\npassword123\n1\nTest Note\nThis is a test note.\nhigh\nno\n3\n1\nyes\n7\n3\n";
    ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
    System.setIn(in);

    // Run the NotesApp
    NotesApp.main(new String[0]);

    // Capture the output
    String output = outputStream.toString();

    // Assert if the "Note deleted successfully." message is present
    assert output.contains(
      "Note deleted successfully."
    ) : "Note deletion was not successful, expected success message.";
  }
}





// public class test{
//     public static void main(String args[]){
//         String simulatedInput = "2\ntestuser\npassword123\n2\ntestuser\nanotherpass123\n3\n";
//         InputStream input = new ByteArrayInputStream(simulatedInput.getBytes());
//         System.setIn(input);

//         NotesApp.main(new String[]{});

//         // Assert
//         boolean userExists = NotesApp.users.containsKey("testuser");
//         assert userExists : "User should exist after first registration.";

//         // Check for duplicate username handling
//         boolean secondUserExists = NotesApp.users.containsKey("testuser") && NotesApp.users.get("testuser").password.equals("anotherpass123");
//         assert !secondUserExists : "Duplicate username should not be registered.";

//     }
// }



// public class test {
//     // public static void testRegistrationDuplicateUsername() {
//     //     try {
//     //         // Setup: Prepare input stream for registration inputs
//     //         String simulatedInput = "2\ntestuser\npassword123\n2\ntestuser\nanotherpass123\n3\n";
//     //         InputStream input = new ByteArrayInputStream(simulatedInput.getBytes());
//     //         System.setIn(input);

//     //         NotesApp.main(new String[]{});

//     //         // Assert
//     //         boolean userExists = NotesApp.users.containsKey("testuser");
//     //         assert userExists : "User should exist after first registration.";

//     //         // Check for duplicate username handling
//     //         boolean secondUserExists = NotesApp.users.containsKey("testuser") && NotesApp.users.get("testuser").password.equals("anotherpass123");
//     //         assert !secondUserExists : "Duplicate username should not be registered.";

//     //     } catch (AssertionError e) {
//     //         System.err.println("Assertion failed in testRegistrationDuplicateUsername: " + e.getMessage());
//     //         throw e;
//     //     } 
//     // }

//     public static void testSharedNoteWithAnotherUser() {
//         try {
//             // Setup: Prepare input stream for creating and sharing a note
//             String simulatedInput = "2\nuser1\npassword123\n2\nuser2\npassword456\n1\nuser1\npassword123\n1\nTest Note\nThis is a test note.\nhigh\nno\n6\n1\n1\n7\n1\nuser2\npassword456\n5\n1\n7\n3\n";
//             InputStream input = new ByteArrayInputStream(simulatedInput.getBytes());
//             System.setIn(input);

//             NotesApp.main(new String[]{});

//             // Assert
//             User user1 = NotesApp.users.get("user1");
//             User user2 = NotesApp.users.get("user2");

//             assert user1 != null : "User1 should exist.";
//             assert user2 != null : "User2 should exist.";

//             assert !user1.notes.isEmpty() : "User1 should have created a note.";
//             assert !user2.notes.isEmpty() : "User2 should have received a shared note.";

//             Note sharedNote = user2.notes.get(0);
//             assert "Test Note".equals(sharedNote.title) : "Shared note title should match.";
//             assert "This is a test note.".equals(sharedNote.description) : "Shared note description should match.";
//             assert "high".equals(sharedNote.priority) : "Shared note priority should match.";

//         } catch (AssertionError e) {
//             System.err.println("Assertion failed in testSharedNoteWithAnotherUser: " + e.getMessage());
//             throw e;
//         } finally {
//             // Restore System.in
//             System.setIn(System.in);
//         }
//     }

//     public static void main(String[] args) {

//             // testRegistrationDuplicateUsername();
//             // System.out.println("testRegistrationDuplicateUsername passed.");

//             testSharedNoteWithAnotherUser();
//             System.out.println("testSharedNoteWithAnotherUser passed.");
        
//     }
// }


// public class test {
//     public static void main(String[] args) {
       // Set up the input for registration
//        String input = "testuser\npassword123\n" +
//        "testuser\npassword123\n";
// ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
// System.setIn(in);

// NotesApp.users.put("testuser", new User("testuser", "password123")); // Add existing user

// try {
// NotesApp.register(); // First registration (should succeed)
// NotesApp.register(); // Second registration (should fail)
// assert false : "Expected an error for duplicate username";
// } catch (AssertionError e) {
// assert e.getMessage().equals("Username already exists. Try again.")
//     : "Expected error message for duplicate username";
// }

// Check that only one user is registered
// assert NotesApp.users.size() == 1 : "Duplicate username should not register twice.";
//     }
// }


// public class test {
//     public static void main(String[] args) {
//         // Simulate input for testing
//         String simulatedInput = """
//             2
//             user1
//             password123
//             2
//             user1
//             password123
//             3
//         """;
//         InputStream originalIn = System.in; // Preserve original System.in
//         System.setIn(new ByteArrayInputStream(simulatedInput.getBytes())); // Set simulated input

//         try {
//             NotesApp.main(new String[0]);
//         } catch (AssertionError e) {
//             if (e.getMessage() != null && e.getMessage().contains("Username already exists. Try again.")) {
//                 System.out.println("Test passed: Duplicate username correctly handled.");
//             } else {
//                 System.out.println("Test failed: Unexpected assertion error.");
//                 e.printStackTrace();
//             }
//         } 
//     }
// }
