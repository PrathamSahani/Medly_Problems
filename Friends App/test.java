import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.*;

public class test {

    
    public static void main(String args[]) {
        // Setup

         UserManager userManager = new UserManager();
         FriendRequestManager friendRequestManager = new FriendRequestManager();
         ChatManager chatManager = new ChatManager();
         
         userManager.users.clear();

         // Register users: user1 and user3 (user3 is not in user1's friends list)
         userManager.registerUser("user1", "email1@test.com", "male", 25, "password");
         userManager.registerUser("user3", "email3@test.com", "female", 22, "password");
     
         User user1 = userManager.users.get("user1");
         User user3 = userManager.users.get("user3");
     
         // No need for any input simulation here, directly test the behavior
         try {
             chatManager.startChat(user1, user3);  // user3 is not in user1's friend list
             assert false : "Chat started with non-friend";  // Should not get here
         } catch (AssertionError e) {
             assert e.getMessage().contains("not in your friend list") : "Incorrect error message for invalid chat";
         }
    }
}



        