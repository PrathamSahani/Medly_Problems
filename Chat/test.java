import java.util.*;

public class test {
    public static void main(String[] args) {
        AuthManager authManager = new AuthManager();

        // Test Case 1: Successful Registration
        String result1 = authManager.register("validUser", "valid@example.com", "Password@123");
        assert result1.equals("Success") : "Test case 1 failed: Expected 'Success', but got '" + result1 + "'.";
        System.out.println("Test case 1 passed: Successful registration.");

        // Test Case 2: Duplicate Username
        String result2 = authManager.register("validUser", "duplicate@example.com", "Password@123");
        assert result2.equals("Username already exists. Please choose a different username.") :
            "Test case 2 failed: Expected 'Username already exists.', but got '" + result2 + "'.";
        System.out.println("Test case 2 passed: Duplicate username.");
    }
}


        // Test case 1: Valid registration
        // try {

        //     String result = authManager.register("validUser", "valid@example.com", "Password@123");
        //     assert result.equals("Success") : "Expected success for valid registration.";
        //     System.out.println("Test case 1 passed: Valid registration.");
        // } catch (Exception e) {
        //     System.out.println("Test case 1 failed: Unexpected exception: " + e.getMessage());
        // }

        // Test case 2: Duplicate username
        // AuthManager authManager = new AuthManager();
//         // Test case 3: Invalid username
//         try {
//             String result = authManager.register("a", "user@example.com", "Password@123");
//             assert result.equals("Invalid username. It must be 3-15 characters long and contain only letters and numbers.") :
//                 "Incorrect error message for invalid username.";
//             System.out.println("Test case 3 passed: Invalid username.");
//         } catch (Exception e) {
//             System.out.println("Test case 3 failed: Unexpected exception: " + e.getMessage());
//         }

//         // Test case 4: Invalid email
//         try {
//             String result = authManager.register("user123", "invalid-email", "Password@123");
//             assert result.equals("Invalid email format.") : "Incorrect error message for invalid email.";
//             System.out.println("Test case 4 passed: Invalid email.");
//         } catch (Exception e) {
//             System.out.println("Test case 4 failed: Unexpected exception: " + e.getMessage());
//         }

//         // Test case 5: Invalid password
//         try {
//             String result = authManager.register("user123", "valid@example.com", "weakpass");
//             assert result.equals("Invalid password. It must be at least 8 characters long, include one uppercase letter, one lowercase letter, one digit, and one special character.") :
//                 "Incorrect error message for invalid password.";
//             System.out.println("Test case 5 passed: Invalid password.");
//         } catch (Exception e) {
//             System.out.println("Test case 5 failed: Unexpected exception: " + e.getMessage());
//         }

//         // Test case 6: Valid login
//         try {
//             authManager.register("loginUser", "login@example.com", "Password@123");
//             boolean loginResult = authManager.login("loginUser", "Password@123");
//             assert loginResult : "Login failed for valid credentials.";
//             System.out.println("Test case 6 passed: Valid login.");
//         } catch (Exception e) {
//             System.out.println("Test case 6 failed: Unexpected exception: " + e.getMessage());
//         }

//         // Test case 7: Invalid login (wrong password)
//         try {
//             boolean loginResult = authManager.login("loginUser", "WrongPassword@123");
//             assert !loginResult : "Expected login failure for invalid password.";
//             System.out.println("Test case 7 passed: Invalid login (wrong password).");
//         } catch (Exception e) {
//             System.out.println("Test case 7 failed: Unexpected exception: " + e.getMessage());
//         }

//         // Test case 8: Logout functionality
//         try {
//             authManager.logout();
//             assert authManager.getLoggedInUser() == null : "Logout failed. User still logged in.";
//             System.out.println("Test case 8 passed: Logout functionality.");
//         } catch (Exception e) {
//             System.out.println("Test case 8 failed: Unexpected exception: " + e.getMessage());
//         }

//         // Test case 9: Chat message sent and received
// try {
//     authManager.register("userA", "a@example.com", "Password@123");
//     authManager.register("userB", "b@example.com", "Password@123");

//     User userA = authManager.getUser("userA");
//     User userB = authManager.getUser("userB");

//     ChatManager chatManagerA = new ChatManager(userA);
//     ChatManager chatManagerB = new ChatManager(userB);

//     // Simulating chat
//     String[] messagesFromA = {"Hello, User B!", "How are you?", "See you later!"};
//     String[] messagesFromB = {"Hi, User A!", "I'm fine, thanks!", "Goodbye!"};

//     for (int i = 0; i < messagesFromA.length; i++) {
//         String messageFromA = userA.getUsername() + ": " + messagesFromA[i];
//         String messageFromB = userB.getUsername() + ": " + messagesFromB[i];

//         // Simulate sending messages
//         userA.addMessage("userB", messageFromA);
//         userB.addMessage("userA", messageFromA);

//         userB.addMessage("userA", messageFromB);
//         userA.addMessage("userB", messageFromB);
//     }

//     // Verify chat history
//     List<String> chatHistoryA = userA.getChats().get("userB");
//     List<String> chatHistoryB = userB.getChats().get("userA");

//     assert chatHistoryA.contains("userA: Hello, User B!") : "Message not found in userA chat history.";
//     assert chatHistoryA.contains("userB: Hi, User A!") : "Message not found in userA chat history.";
//     assert chatHistoryB.contains("userA: How are you?") : "Message not found in userB chat history.";
//     assert chatHistoryB.contains("userB: I'm fine, thanks!") : "Message not found in userB chat history.";
//     assert chatHistoryA.size() == 6 : "Chat history size mismatch for userA.";
//     assert chatHistoryB.size() == 6 : "Chat history size mismatch for userB.";

//     System.out.println("Test case 9 passed: Chat messages sent and received without human interaction.");
// } catch (Exception e) {
//     System.out.println("Test case 9 failed: Unexpected exception: " + e.getMessage());
// }


//         // Test case 10: Invalid input during menu
//         try {
//             String input = "invalid\n1\nuser123\nvalid@example.com\nPassword@123\n";
//             InputStream in = new ByteArrayInputStream(input.getBytes());
//             System.setIn(in);
//             authManager.register("user123", "valid@example.com", "Password@123");
//             System.out.println("Test case 10 passed: Handled invalid input during menu.");
//         } catch (Exception e) {
//             System.out.println("Test case 10 failed: Unexpected exception: " + e.getMessage());
//         }
//     }
// }

