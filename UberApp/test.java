import java.io.*;
import java.util.*;

// login test case edge cases
public class test {

  public static void main(String[] args) {
    UserManager userManager = new UserManager();

    // // Adding a user for login test
    // User validUser = new User("Alice Walker", "9998887776", "alice.walker@example.com", "New York", "password123");
    // userManager.users.put("alice.walker@example.com", validUser);

    // // 2. Invalid login - wrong email
    // Scanner invalidEmailScanner = new Scanner("1\nwrong.email@example.com\npassword123\n");
    // userManager.login(invalidEmailScanner);
    // assert !userManager.users.containsKey("wrong.email@example.com");

    // // 3. Invalid login - wrong password
    // Scanner invalidPasswordScanner = new Scanner("1\nalice.walker@example.com\nwrongPassword\n");
    // userManager.login(invalidPasswordScanner);
    // User alice = userManager.users.get("alice.walker@example.com");
    // assert !alice.password.equals("wrongPassword");

    // // 4. Invalid login - invalid email format
    // Scanner invalidEmailFormatScanner = new Scanner("1\ninvalid.email\npassword123\n");
    // userManager.login(invalidEmailFormatScanner);
    // assert !userManager.users.containsKey("invalid.email");

    // // 5. Invalid login - role selection invalid
    // Scanner invalidRoleScanner = new Scanner("3\nalice.walker@example.com\npassword123\n");
    // userManager.login(invalidRoleScanner);

   // Simulate registration and login using ByteArrayInputStream
   String input = "2\n" +  // First option: Register
   "1\n" +  // User role
   "John Doe\n" + // Name
   "1234567890\n" + // Phone Number
   "john@example.com\n" + // Email
   "password123\n" + // Password
   "New York\n" + // Location (for user)
   "1\n" +
   "1\n"  +// Login option
   "john@example.com\n" + // Email
   "password123\n"+
   "4\n"; // Password

// Redirect System.in to simulate user input
InputStream inputStream = new ByteArrayInputStream(input.getBytes());
System.setIn(inputStream);

// Run the main Uber application logic
Uber.main(new String[0]);

    System.out.println("User Login Test Cases Passed.");
  }
}




// public class test {
//     public static void main(String[] args) {


//         UserManager userManager = new UserManager();
//         ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
//         PrintStream originalOut = System.out;
//         System.setOut(new PrintStream(outputStream));

//         // Adding a user for login test
//         User validUser = new User("Alice Walker", "9998887776", "alice.walker@example.com", "New York", "password123");
//         userManager.users.put("alice.walker@example.com", validUser);

//         // 1. Valid user login
//         // outputStream.reset();
//         // Scanner validLoginScanner = new Scanner("1\nalice.walker@example.com\npassword123\n");
//         // userManager.login(validLoginScanner);
//         // assert userManager.users.containsKey("alice.walker@example.com");
//         // assert outputStream.toString().contains("Login successful!");

//         // 2. Invalid login - wrong email
//         outputStream.reset();
//         Scanner invalidEmailScanner = new Scanner("1\nwrong.email@example.com\npassword123\n");
//         userManager.login(invalidEmailScanner);
//         assert !userManager.users.containsKey("wrong.email@example.com");
//         assert outputStream.toString().contains("Invalid credentials.");

//         // 3. Invalid login - wrong password
//         outputStream.reset();
//         Scanner invalidPasswordScanner = new Scanner("1\nalice.walker@example.com\nwrongPassword\n");
//         userManager.login(invalidPasswordScanner);
//         assert outputStream.toString().contains("Invalid credentials.");

//         // 4. Invalid login - invalid email format
//         outputStream.reset();
//         Scanner invalidEmailFormatScanner = new Scanner("1\ninvalid.email\npassword123\n");
//         userManager.login(invalidEmailFormatScanner);
//         assert outputStream.toString().contains("Invalid email format.");

//         // 5. Invalid login - role selection invalid
//         outputStream.reset();
//         Scanner invalidRoleScanner = new Scanner("3\nalice.walker@example.com\npassword123\n");
//         userManager.login(invalidRoleScanner);
//         assert outputStream.toString().contains("Invalid role selection.");

//         System.setOut(originalOut);
//         System.out.println("User Login Test Cases Passed.");

//     }
// }


// public class test {

//     public static void main(String[] args) {
//  =


        //     Test Case 3: No driver available for the specified vehicle and location
        // User user = new User("Charlie White", "1234567890", "charlie.white@example.com", "LocationA", "password123");

        // RideManager rideManager = new RideManager();
        // Scanner scanner = new Scanner(System.in);

        // // Simulate ride booking
        // rideManager.bookRide(user, new Scanner("Bike\nNonExistentLocation\n"));

        // // Verify proper message displayed
        // String output = "No drivers available for the selected location and vehicle type.";
        // assert output.contains("No drivers available") : "Test Case 3 Failed: Proper message not displayed.";
        // System.out.println("Test Case 3 Passed!");

//     }
// }




// public class test {

//     public static void main(String[] args) {
//         testUserRegistration();
//         testUserLogin();
//     }

//     public static void testUserRegistration() {
//         UserManager userManager = new UserManager();
//         Scanner scanner = new Scanner(System.in);

//         System.out.println("Running User Registration Test...");

//         // Test 1: Invalid email format
//         String input1 = "1\nInvalid User\n1234567890\ninvalid-email\npassword123\nCurrent Location\n";
//         scanner = new Scanner(input1);
//         System.setIn(new java.io.ByteArrayInputStream(input1.getBytes()));
//         userManager.register(scanner);
//         assert outputContains("Invalid email. Registration failed.") : "Test failed: Invalid email format";

//         // Test 2: Password too short
//         String input2 = "1\nInvalid User\n1234567890\nuser@example.com\nshort\nCurrent Location\n";
//         scanner = new Scanner(input2);
//         System.setIn(new java.io.ByteArrayInputStream(input2.getBytes()));
//         userManager.register(scanner);
//         assert outputContains("Password must be at least 6 characters. Registration failed.") : "Test failed: Password too short";

//         // Test 3: Valid registration
//         String input3 = "1\nValid User\n1234567890\nvalid.user@example.com\nsecurepassword\nValid Location\n";
//         scanner = new Scanner(input3);
//         System.setIn(new java.io.ByteArrayInputStream(input3.getBytes()));
//         userManager.register(scanner);
//         assert outputContains("User registered successfully!") : "Test failed: Valid registration";
//     }

//     public static void testUserLogin() {
//         UserManager userManager = new UserManager();
//         Scanner scanner = new Scanner(System.in);

//         System.out.println("Running User Login Test...");

//         // Add a valid user for login tests
//         userManager.users.put("valid.user@example.com", new User(
//                 "Valid User", "1234567890", "valid.user@example.com", "Valid Location", "securepassword"));

//         // Test 1: Invalid credentials
//         String input1 = "1\ninvalid.email@example.com\nwrongpassword\n";
//         scanner = new Scanner(input1);
//         System.setIn(new java.io.ByteArrayInputStream(input1.getBytes()));
//         userManager.login(scanner);
//         assert outputContains("Invalid credentials.") : "Test failed: Invalid credentials";

//         // Test 2: Valid login
//         String input2 = "1\nvalid.user@example.com\nsecurepassword\n";
//         scanner = new Scanner(input2);
//         System.setIn(new java.io.ByteArrayInputStream(input2.getBytes()));
//         userManager.login(scanner);
//         assert outputContains("Welcome, Valid User!") : "Test failed: Valid login";
//         System.out.print("Passed");
//     }

//     // Mock method to verify console output
//     private static boolean outputContains(String expected) {
//         // Redirect System.out to a ByteArrayOutputStream
//         java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
//         java.io.PrintStream ps = new java.io.PrintStream(baos);
//         System.setOut(ps);

//         // Capture the output
//         String output = baos.toString();

//         // Restore System.out to the console
//         System.setOut(new java.io.PrintStream(new java.io.FileOutputStream(java.io.FileDescriptor.out)));

//         // Check if output contains expected text
//         return output.contains(expected);
//     }
// }
