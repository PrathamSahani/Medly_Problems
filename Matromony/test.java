import java.util.*;
import java.io.*;

public class test{
    public static void main(String args[]){
        UserManager userManager = new UserManager();
        ChatManager chatManager = new ChatManager();

        User user1 = new User("Alice", "alice@example.com", "Female", 25, "CityA", "123456789012", "password1", "ReligionA", "Graduate", "Engineer");
        User user2 = new User("Bob", "bob@example.com", "Male", 28, "CityB", "123456789013", "password2", "ReligionB", "Postgraduate", "Doctor");
        userManager.registerUser(user1);
        userManager.registerUser(user2);

        // Test Case 1: Start Chat
        chatManager.startChat(user1.getEmail(), user2.getEmail());
        Chat chat = chatManager.getChat(user1.getEmail(), user2.getEmail());
        assert chat != null : "Test Case 1 Failed: Chat should be initialized successfully.";
        assert chat.matchEmail.equals("bob@example.com") : "Test Case 1 Failed: Chat match email mismatch.";

        // Test Case 2: Send and Receive Messages
        chat.addUserMessage("Hello, Bob!");
        chat.addMatchMessage("Hello, Alice!");

        assert chat.userMessages.size() == 1 : "Test Case 2 Failed: User message count mismatch.";
        assert chat.matchMessages.size() == 1 : "Test Case 2 Failed: Match message count mismatch.";
        assert chat.userMessages.get(0).equals("Hello, Bob!") : "Test Case 2 Failed: User message content mismatch.";
        assert chat.matchMessages.get(0).equals("Hello, Alice!") : "Test Case 2 Failed: Match message content mismatch.";

        System.out.println("Chat Functionality Tests Passed.");


    }
}