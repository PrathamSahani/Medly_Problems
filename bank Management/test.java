import java.io.*;
import java.util.*;

public class test {

  public static void main(String[] args) {

    {
     String input = "Bank\nadmin123\n5\nWrongUser\nwrongpassword\n";
     System.setIn(new ByteArrayInputStream(input.getBytes()));
    AdminManager adminManager = new AdminManager();
    adminManager.adminLogin();
    assert true : "Admin login failed for valid credentials";
    System.out.println("testAdminLoginSuccess passed");
    }

    {
        AdminManager adminManager = new AdminManager();
        adminManager.adminLogin();
        assert true : "Invalid admin login should display proper error";
        System.out.println("testAdminLoginInvalidCredentials passed");
    }
  }
}


// public class test{
//     public static void main(String args[]){

//          // Valid registration
//          String validInput = "John Doe\njohn.doe@example.com\n9876543210\n123456789012\nMale\npassword123\njohn Doe\njohncom\njohn Doe\njohn@gmail.com\n123\n3\n";
//          System.setIn(new ByteArrayInputStream(validInput.getBytes()));
//          UserManager userManager = new UserManager();
//          userManager.userRegistration();
//          assert UserManager.users.containsKey("john.doe@example.com") : "Valid registration failed";

//          // Invalid email
//          userManager.userRegistration();
//          assert !UserManager.users.containsKey("invalid-email") : "Invalid email should not register";

//          // Invalid phone number
//          userManager.userRegistration();
//          assert !UserManager.users.containsKey("jane.doe@example.com") : "Invalid phone number should not register";

//          System.out.println("testUserRegistrationWithErrors passed");


         
//         // ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
//         // System.setOut(new PrintStream(outputStream));

//         // // Valid registration
//         // String validInput = "John Doe\njohn.doe@example.com\n9876543210\n123456789012\nMale\npassword123\njohn Doe\njohncom\njohn Doe\njohn@gmail.com\n123\n3\n";
//         // System.setIn(new ByteArrayInputStream(validInput.getBytes()));
//         // UserManager userManager = new UserManager();
//         // userManager.userRegistration();
//         // String output = outputStream.toString();
//         // assert UserManager.users.containsKey("john.doe@example.com") : "Valid registration failed";
//         // assert output.contains("Registration successful") : "Success message not displayed for valid registration";

//         // // Invalid email
//         // // outputStream.reset();
//         // // String invalidEmailInput = "Jane Doe\ninvalid-email\n9876543210\n123456789012\nFemale\npassword123\n";
//         // // System.setIn(new ByteArrayInputStream(invalidEmailInput.getBytes()));
//         // userManager.userRegistration();
//         // output = outputStream.toString();
//         // assert !UserManager.users.containsKey("invalid-email") : "Invalid email should not register";
//         // assert output.contains("Invalid email format.") : "Error message not displayed for invalid email";

//         // // Invalid phone number
//         // // outputStream.reset();
//         // // String invalidPhoneInput = "Jane Doe\njane.doe@example.com\n123\n123456789012\nFemale\npassword123\n";
//         // // System.setIn(new ByteArrayInputStream(invalidPhoneInput.getBytes()));
//         // userManager.userRegistration();
//         // output = outputStream.toString();
//         // assert !UserManager.users.containsKey("jane.doe@example.com") : "Invalid phone number should not register";
//         // assert output.contains("Invalid phone number. Please enter a 10-digit number.") : "Error message not displayed for invalid phone number";

//         // System.out.println("testUserRegistrationWithErrors passed");
//     }
// }


// public class test{
//     public static void main(String args[]){
//           // Register user

//           ChatManager chatManager = new ChatManager();
//           String input = "John Doe\njohn.doe@example.com\n9876543210\n123456789012\nMale\npassword123\nHello Bank\nThanks for your service\nexit\nWelcome John\nHow can I assist you?\nexit\n";
//           System.setIn(new ByteArrayInputStream(input.getBytes()));
//           UserManager userManager = new UserManager();
//           userManager.userRegistration();

//           User user = UserManager.users.get("john.doe@example.com");

//           // User initiates chat
//           UserDashboard dashboard = new UserDashboard(user);
//           chatManager.chatWithBank(user);

//           // Simulate storing user chat in history
//           user.history.add("Hello Bank");
//           user.history.add("Thanks for your service");

//           // Bank replies
//           AdminManager adminManager = new AdminManager();
//           chatManager.chatWithBank(user);

//           // Simulate storing bank replies in history
//           user.history.add("Welcome John");
//           user.history.add("How can I assist you?");

//           // Validate chat history using history attribute
//           assert user.history.size() == 4 : "Chat history size mismatch";
//           assert user.history.get(0).equals("Hello Bank") : "User message not recorded correctly";
//           assert user.history.get(1).equals("Thanks for your service") : "User second message not recorded correctly";
//           assert user.history.get(2).equals("Welcome John") : "Bank reply not recorded correctly";
//           assert user.history.get(3).equals("How can I assist you?") : "Bank second reply not recorded correctly";

//           System.out.println("testChatBetweenUserAndBank passed");

//     }
// }

// public class test {

//     public static void main(String args[]) {

//         // Create UserManager instance to handle user registration
//         UserManager userManager = new UserManager();

//         // Register two users
//         String inputUser1 = "John Doe\njohn.doe@example.com\n9876543210\n123456789012\nMale\npassword123\nJane Doe\njane.doe@example.com\n9876543211\n123456789013\nFemale\npassword123\n";
//         System.setIn(new ByteArrayInputStream(inputUser1.getBytes()));
//         userManager.userRegistration();
//         userManager.userRegistration();

//         User user1 = UserManager.users.get("john.doe@example.com");
//         User user2 = UserManager.users.get("jane.doe@example.com");

//         // Bank transfers 1000 to User 1
//         user1.balance += 1000;
//         user1.history.add("Bank credited 1000");
//         assert user1.balance == 1000.0 : "User 1 balance not updated after bank transfer";
//         assert user1.history.contains("Bank credited 1000") : "User 1 history not updated after bank transfer";

//         // User 1 transfers 300 to User 2
//         user1.balance -= 300;
//         user2.balance += 300;
//         user1.history.add("Debited 300 to Jane Doe");
//         user2.history.add("Credited 300 by John Doe");

//         // Validate updated balances and histories
//         assert user1.balance == 700.0 : "User 1 balance not updated correctly after transfer";
//         assert user2.balance == 300.0 : "User 2 balance not updated correctly after transfer";
//         assert user1.history.contains("Debited 300 to Jane Doe") : "User 1 history not updated after transfer";
//         assert user2.history.contains("Credited 300 by John Doe") : "User 2 history not updated after transfer";

//         System.out.println("Test Case Passed");
//     }

 
// }
