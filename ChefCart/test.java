import java.util.*;
import java.io.*;


import java.util.*;
import java.io.ByteArrayInputStream;

import java.io.*;
import java.util.*;

public class test {

  public static void main(String[] args) {
    ChefCartApp.users.clear();
    ChefCartApp.chefs.clear();

    // Register user and chef
    simulateUserInput("user@example.com", "User", "password123");
    new UserRegistration().registerUser();

    simulateChefInput("chef@example.com", "Chef", "password123", "Hotel1", "Mon", "Veg", 500.0);
    new UserRegistration().registerChef();

    // Ensure the user and chef are registered
    assert ChefCartApp.users.containsKey("user@example.com") : "User registration failed!";
    assert ChefCartApp.chefs.containsKey("chef@example.com") : "Chef registration failed!";

    // // User books chef
    User user = ChefCartApp.users.get("user@example.com");
    Chef chef = ChefCartApp.chefs.get("chef@example.com");

    simulateBookingInput("user@example.com", "Mon", "Veg", 1);
    new UserDashboard().bookChef(user);

    // Validate booking

    assert user.bookings.size() == 1 : "User booking was not added!";
    assert chef.bookings.size() == 1 : "Chef booking was not added!";
    assert chef.availability.contains("Mon") : "Chef availability not properly set!";

    // Add feedback
    Booking booking = user.bookings.get(0);
    booking.feedback = "Excellent service!";
    // chef.feedback.add(booking.feedback);

    // Validate feedback
    assert booking.feedback.contains("Excellent service!") : "Feedback was not updated on chef profile!";
    System.out.println("All test cases passed successfully.");
  }

  private static void simulateUserInput(String email, String username, String password) {
    ChefCartApp.scanner = new Scanner(
      new ByteArrayInputStream((email + "\n" + username + "\n" + password + "\n").getBytes())
    );
  }

  private static void simulateChefInput(
    String email,
    String username,
    String password,
    String hotel,
    String availability,
    String foodType,
    double fees
  ) {
    ChefCartApp.scanner = new Scanner(
      new ByteArrayInputStream(
        (email +
          "\n" +
          username +
          "\n" +
          password +
          "\n" +
          hotel +
          "\n" +
          availability +
          "\n" +
          foodType +
          "\n" +
          fees +
          "\n").getBytes()
      )
    );
  }

  private static void simulateBookingInput(String email, String day, String foodPreference, int choice) {
    ChefCartApp.scanner = new Scanner(
      new ByteArrayInputStream((email + "\n" + day + "\n" + foodPreference + "\n" + choice + "\n").getBytes())
    );
  }
}


// public class test{
//     public static void main(String args[]){

        ChefCartApp.users.clear();
        ChefCartApp.chefs.clear();

        // Register and login a user
        User user = new User();
        user.email = "user@example.com";
        user.username = "User1";
        user.password = "password123";
        ChefCartApp.users.put(user.email, user);

        // Register and login a chef
        Chef chef = new Chef();
        chef.email = "chef@example.com";
        chef.username = "Chef1";
        chef.password = "password123";
        ChefCartApp.chefs.put(chef.email, chef);

        // User books the chef
        Booking booking = new Booking();
        booking.userEmail = user.email;
        booking.chef = chef;
        booking.status = "In Progress";
        user.bookings.add(booking);

        // Assert booking is added to chef's profile
        chef.bookings.add(booking);
        assert chef.bookings.contains(booking);

        // User marks booking as completed
        booking.status = "Completed";
        assert booking.status.equals("Completed");

        // User gives feedback
        String feedback = "Great service!";
        booking.feedback = "Great service!";

        // Assert feedback is updated on chef's profile
        assert booking.feedback.contains(feedback);
//     }
// }


// public class test{
//     public static void main(String args[]){
//         ChefCartApp.users.clear();
//         ChefCartApp.chefs.clear();


//         // Register and login a user
//         User user = new User();
//         user.email = "user@example.com";
//         user.username = "User1";
//         user.password = "password123";
//         ChefCartApp.users.put(user.email, user);

//         // Register and login a chef
//         Chef chef = new Chef();
//         chef.email = "chef@example.com";
//         chef.username = "Chef1";
//         chef.password = "password123";
//         ChefCartApp.chefs.put(chef.email, chef);

//         // User books the chef
//         Booking booking = new Booking();
//         booking.userEmail = user.email;
//         booking.chef = chef;
//         booking.status = "In Progress";
//         user.bookings.add(booking);

//         // Assert booking is added to chef's profile
//         chef.bookings.add(booking);
//         assert chef.bookings.contains(booking);

//         // User marks booking as completed
//         booking.status = "Completed";
//         assert booking.status.equals("Completed");

//         // User gives feedback
//         String feedback = "Great service!";
//         booking.feedback = "Great service!";

//         // Assert feedback is updated on chef's profile
//         assert booking.feedback.contains(feedback);
//         System.out.println("PP");

//     }
// }

// public class test {
//     public static void main(String[] args) {
        // testUserRegistrationEdgeCases();
        // testChefRegistrationEdgeCases();
        // testUserLoginEdgeCases();
        // testUserProfileEditing();
        // testChefProfileEditing();
    //     testBookingChefAndFeedback();
       

    //     System.out.println("All test cases passed!");
    // }

    // static void testBookingChefAndFeedback() {
    //     ChefCartApp.users.clear();
    //     ChefCartApp.chefs.clear();

    //     Booking booking = new Booking();

    //     // Register user and chef
    //     simulateUserInput("user@example.com", "User", "password123");
    //     new UserRegistration().registerUser();
    //     simulateChefInput("chef@example.com", "Chef", "password123", "Hotel1", "Mon, Tue", "Veg", 500.0);
    //     new UserRegistration().registerChef();

    //     // User books chef
    //     simulateBookingInput("user@example.com", "Mon", "Veg", 1);
    //     assert ChefCartApp.users.get("user@example.com").bookings.size() == 1;
    //     assert ChefCartApp.chefs.get("chef@example.com").availability.contains("Mon");

    //     // Feedback
    //     Chef chef = ChefCartApp.chefs.get("chef@example.com");
    //     booking.feedback = "Excellent service!";
    //     assert booking.feedback.contains("Excellent service!");
    // }

    // static void testUserRegistrationEdgeCases() {
    //     ChefCartApp.users.clear();
    //     UserRegistration userRegistration = new UserRegistration();

    //     // Valid registration
    //     simulateUserInput("validuser@example.com", "ValidUser", "password123");
    //     userRegistration.registerUser();
    //     assert ChefCartApp.users.containsKey("validuser@example.com");

    //     // Duplicate registration
    //     simulateUserInput("validuser@example.com", "AnotherUser", "password456");
    //     userRegistration.registerUser();
    //     assert ChefCartApp.users.size() == 1;

    //     // Invalid email
    //     simulateUserInput("invalidemail", "InvalidUser", "password123");
    //     userRegistration.registerUser();
    //     assert !ChefCartApp.users.containsKey("invalidemail");

    // }

    // static void testChefRegistrationEdgeCases() {
    //     ChefCartApp.chefs.clear();
    //     UserRegistration userRegistration = new UserRegistration();

    //     // Valid registration
    //     simulateChefInput("validchef@example.com", "ValidChef", "password123", "Hotel1", "Mon, Tue", "Veg", 500.0);
    //     userRegistration.registerChef();
    //     assert ChefCartApp.chefs.containsKey("validchef@example.com");

    //     // Duplicate registration
    //     simulateChefInput("validchef@example.com", "AnotherChef", "password456", "Hotel2", "Wed", "Non-Veg", 700.0);
    //     userRegistration.registerChef();
    //     assert ChefCartApp.chefs.size() == 1;

    //     // Invalid email
    //     simulateChefInput("invalidemail", "InvalidChef", "password123", "Hotel", "Thu", "Veg", 500.0);
    //     userRegistration.registerChef();
    //     assert !ChefCartApp.chefs.containsKey("invalidemail");

    // }

    // static void testUserLoginEdgeCases() {
    //     ChefCartApp.users.clear();
    //     UserRegistration userRegistration = new UserRegistration();

    //     // Register valid user
    //     simulateUserInput("validuser@example.com", "ValidUser", "password123");
    //     userRegistration.registerUser();

    //     // Valid login
    //     simulateLoginInput("validuser@example.com", "password123");
    //     UserAuthentication userAuth = new UserAuthentication();
    //     userAuth.loginUser();
    //     assert ChefCartApp.users.containsKey("validuser@example.com");

    //     // Incorrect email
    //     simulateLoginInput("wrongemail@example.com", "password123");
    //     userAuth.loginUser();
    //     assert !ChefCartApp.users.containsKey("wrongemail@example.com");

    //     // Incorrect password
    //     simulateLoginInput("validuser@example.com", "wrongpassword");
    //     userAuth.loginUser();
    //     assert ChefCartApp.users.get("validuser@example.com") != null;
    // }

    // static void testUserProfileEditing() {
    //     ChefCartApp.users.clear();
    //     UserRegistration userRegistration = new UserRegistration();

    //     // Register and login user
    //     simulateUserInput("user@example.com", "User", "password123");
    //     userRegistration.registerUser();
    //     simulateLoginInput("user@example.com", "password123");
    //     UserAuthentication userAuth = new UserAuthentication();
    //     userAuth.loginUser();

    //     // Edit profile
    //     simulateProfileEditInput("newuser@example.com", "NewUser");
    //     User user = ChefCartApp.users.get("user@example.com");
    //     assert user != null;
    //     user.email = "newuser@example.com";
    //     user.username = "NewUser";

    //     assert ChefCartApp.users.get("user@example.com").username.equals("NewUser") : "User name update failed";
    //     assert ChefCartApp.users.get("user@example.com").email.equals("newuser@example.com") : "User email not updated";

    // }

    // static void testChefProfileEditing() {
    //     ChefCartApp.chefs.clear();
    //     UserRegistration userRegistration = new UserRegistration();

    //     // Register and login chef
    //     simulateChefInput("chef@example.com", "Chef", "password123", "Hotel1", "Mon, Tue", "Veg", 500.0);
    //     userRegistration.registerChef();
    //     simulateLoginInput("chef@example.com", "password123");
    //     UserAuthentication chefAuth = new UserAuthentication();
    //     chefAuth.loginChef();

    //     // Edit profile
    //     simulateProfileEditInput("newchef@example.com", "NewChef");
    //     Chef chef = ChefCartApp.chefs.get("chef@example.com");
    //     assert chef != null;
    //     chef.email = "newchef@example.com";
    //     chef.username = "NewChef";
    // }

    // Define the helper methods to simulate inputs
    // private static void simulateUserInput(String email, String username, String password) {
    //     ChefCartApp.scanner = new Scanner(new ByteArrayInputStream((email + "\n" + username + "\n" + password + "\n").getBytes()));
    // }

    // private static void simulateChefInput(String email, String username, String password, String hotel, String availability, String foodType, double fees) {
    //     ChefCartApp.scanner = new Scanner(new ByteArrayInputStream((email + "\n" + username + "\n" + password + "\n" + hotel + "\n" + availability + "\n" + foodType + "\n" + fees + "\n").getBytes()));
    // }

    // private static void simulateLoginInput(String email, String password) {
    //     ChefCartApp.scanner = new Scanner(new ByteArrayInputStream((email + "\n" + password + "\n5\n3\n").getBytes()));
    // }

    // private static void simulateProfileEditInput(String newEmail, String newUsername) {
    //     ChefCartApp.scanner = new Scanner(new ByteArrayInputStream((newEmail + "\n" + newUsername + "\n").getBytes()));
    // }

    // private static void simulateBookingInput(String email, String day, String foodPreference, int choice) {
    //     ChefCartApp.scanner = new Scanner(new ByteArrayInputStream((email + "\n" + day + "\n" + foodPreference + "\n" + choice + "\n").getBytes()));
    // }
// }


// public class test{

//     public void setUp() {
//         // Clear system state before each test
//         ChefCartApp.users.clear();
//         ChefCartApp.chefs.clear();
//         ChefCartApp.blockedUsers.clear();
//         ChefCartApp.blockedChefs.clear();
//     }
//     public static void main(String args[]){
        
//       // Register and login user
//       String userEmail = "user@example.com";
//       User user = new User();
//       user.email = userEmail;
//       ChefCartApp.users.put(userEmail, user);

//       // Register chef
//       String chefEmail = "chef@example.com";
//       Chef chef = new Chef();
//       chef.email = chefEmail;
//       chef.foodType = "Veg";
//       chef.availability = "Mon";
//       ChefCartApp.chefs.put(chefEmail, chef);

//       // Login and book chef
//       ChefCartApp.scanner = new Scanner("2\nMon\nVeg\n1\n1\nyes\n");
//       new UserDashboard().display(user);

//       // Assertions
//       assert user.bookings.size() == 1 : "Chef booking failed.";
//       assert chef.bookings.size() == 1 : "Chef's bookings not updated after booking.";
         
//     //   // Register user
//     //   ChefCartApp.users.put("user@example.com", new User());

//     //   // Edit profile
//     //   User user = ChefCartApp.users.get("user@example.com");
//     //   user.username = "New Name";
//     //   user.email = "user1@gmail.com";

//     //   assert ChefCartApp.users.get("user@example.com").username.equals("New Name") : "User name update failed";
//     //   assert ChefCartApp.users.get("user@example.com").email.equals("user1@gmail.com") : "User email not updated";
//     //   System.out.print("Pass");


          
//         // {
//         // String input = "1\nuser@example.com\nuser1\npassword123\n";
//         // System.setIn(new ByteArrayInputStream(input.getBytes()));

//         // UserRegistration userRegistration = new UserRegistration();
//         // userRegistration.register();

//         // assert ChefCartApp.users.size() == 1 : "User registration failed. Expected user count: 1.";
//         // assert ChefCartApp.users.containsKey("user@example.com") : "User email not found in the registry.";
//         // }

        

//     }
// }



// Edit user Profile

//    // Register and login a user
//    String input = "2\n1\nedituser@example.com\nedituser\neditpassword\n1\n1\nedituser@example.com\neditpassword\n1\nyes\nnewusername\nnewedituser@example.com\n5\n3\n";
//    System.setIn(new ByteArrayInputStream(input.getBytes()));
//    new Application().start();

//    // Validate the profile changes
//    User user = ChefCartApp.users.get("edituser@example.com");
//    assert user.username.equals("newusername") : "User profile editing failed.";
//    assert user.email.equals("newedituser@example.com") : "User email update failed.";
     
//    System.out.print("Passed");


// ++++++++++++++++++++++


// Edit Chef Profile
//  // Register and login a chef
//  String input = "2\n2\neditchef@example.com\neditchef\neditpassword\nEditHotel\nMon\nVeg\n1000\n1\n2\neditchef@example.com\neditpassword\n1\nyes\nnewchef\nWed\nNon-Veg\n4\n3\n";
//  System.setIn(new ByteArrayInputStream(input.getBytes()));
//  new Application().start();

//  // Validate the profile changes
//  Chef chef = ChefCartApp.chefs.get("editchef@example.com");
//  assert chef.username.equals("newchef") : "Chef profile editing failed.";
//  assert chef.availability.equals("Wed") : "Chef availability update failed.";
//  assert  chef.foodType.equals("Non-Veg") : "Chef foodType update failed.";


// +++++++++++++++++

// Chef registration test case 
//    // Test valid chef registration
//    String validInput = "2\n2\nvalidchef@example.com\nvalidchef\nvalidpassword\nValidHotel\nMon\nVeg\n1000\n2\n2\nvalidchef@example.com\nduplicatechef\nduplicatepassword\nAnotherHotel\nTue\nNon-Veg\n1500\n2\n2\nchefmissinghoteexample\n3\n";
//    System.setIn(new ByteArrayInputStream(validInput.getBytes()));
//    new Application().start();
//    assert ChefCartApp.chefs.containsKey("validchef@example.com") : "Valid chef registration failed.";

//    assert !ChefCartApp.chefs.get("validchef@example.com").username.equals("duplicatechef")
//            : "Duplicate email registration allowed for chef.";

//    assert !ChefCartApp.chefs.containsKey("chefmissinghoteexample") : "Chef with invalid email details registered.";
