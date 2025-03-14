import java.io.*;
import java.util.*;

public class test {
    public static void main(String args[]) {
        // Simulate user input using ByteArrayInputStream

        // User1 registration inputs
        String input = "user1\nuser1@example.com\n1234567890\npassword123\nuser1\npassword123\n2\nyes\nApartment 101\n1\n1\n0\n0\n5000\n100\n100\nyes\n5\nuser2\nuser2@example.com\n0987654321\npassword456\nuser2\npassword456\n3\n1\nyes\nsingle\nno\nyes\n1\nno\nyes\n5\n"; 
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        
        // Capture output
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PrintStream printStream = new PrintStream(outputStream);
        PrintStream originalOut = System.out;
        System.setOut(printStream);
        
        OyoApp.handleRegistration();
        assert OyoApp.users.size() == 1 : "User1 registration failed.";
        assert outputStream.toString().contains("Registration successful") : "Registration success message missing.";
        
        OyoApp.handleLogin();
        assert OyoApp.currentUser != null : "User1 login failed.";
        assert outputStream.toString().contains("Login successful") : "Login success message missing.";
        
        OyoApp.handleRegistration();
        assert OyoApp.users.size() == 2 : "User2 registration failed.";
        assert outputStream.toString().contains("Registration successful") : "User2 registration message missing.";
        
        OyoApp.handleLogin();
        assert OyoApp.currentUser != null : "User2 login failed.";
        assert outputStream.toString().contains("Login successful") : "User2 login message missing.";
        
        assert OyoApp.bookings.size() == 1 : "User2 room booking failed.";
        assert outputStream.toString().contains("Room booking(s) confirmed successfully.") : "Booking confirmation message missing.";
        
        // Assert user2's profile is deleted
        assert OyoApp.users.size() == 1 : "User2 profile not deleted.";
        assert outputStream.toString().contains("Profile deleted successfully.") : "Profile deletion message missing.";
        
        // Assert the room count is unchanged
        assert OyoApp.rooms.size() == 1 : "Room count should remain 1 after user2 profile deletion.";
        
        // Assert room is not booked by user2
        boolean roomBookedByUser2 = false;
        for (Booking booking : OyoApp.bookings) {
            if (booking.getUsername().equals("user2")) {
                roomBookedByUser2 = true;
                break;
            }
        }
        assert !roomBookedByUser2 : "Room should not be booked by user2 after profile deletion.";
        assert outputStream.toString().contains("Booking cancelled. Reverting any changes...") : "Booking cancellation message missing.";
        
        System.setOut(originalOut);
        System.out.println("Pass");
    }
}

public class test {
    public static void main(String[] args) {
        testRegisterLoginCreateRoomBookRoomCheckRating();
    }
    
    public static void testRegisterLoginCreateRoomBookRoomCheckRating() {
        // Capture output
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outputStream));
        
        // Simulate user input using ByteArrayInputStream
        String input = "testuser\nuser@example.com\n1234567890\npassword123\ntestuser\npassword123\n2\nyes\nApartment 101\n3\n1\n1\n1\n5000\n6000\n7000\nyes\n3\n1\nyes\nsingle\nno\nyes\n3\n1\nyes\n10\n3\n1\nyes\n4\n5\n"; // registration inputs
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        
        OyoApp.handleRegistration();
        
        String output = outputStream.toString();
        assert output.contains("Registration successful") : "Registration message missing.";
        assert OyoApp.users.size() == 1 : "User registration failed.";

        // Reset output stream
        outputStream.reset();
        
        // Login the user
        OyoApp.handleLogin();
        
        output = outputStream.toString();
        assert output.contains("Login successful") : "Login message missing.";
        assert OyoApp.currentUser != null : "Login failed.";
        
        // Check room creation
        assert OyoApp.rooms.size() == 1 : "Room creation failed.";
        output = outputStream.toString();
        assert output.contains("Room created successfully") : "Room creation message missing.";
        
        // Check room booking
        assert OyoApp.bookings.size() == 1 : "Room booking failed.";
        output = outputStream.toString();
        assert output.contains("Room booking(s) confirmed successfully") : "Booking confirmation message missing.";
        
        // Check rating option and update
        assert OyoApp.bookings.get(0).getRoomType().equals("single") : "Rating option not displayed.";
        output = outputStream.toString();
        assert output.contains("Enter your rating") : "Rating prompt missing.";
        assert OyoApp.rooms.get(0).getRating() == 4 : "Room rating not updated to 4.";
        
        // Restore original output stream
        System.setOut(originalOut);
        System.out.println("Pas");
    }
}


public class test {
    public static void main(String[] args) {
        // Test Case: Register, Login, Create Room, Book Room, Cancel Room, Check Room Count
        testRegisterLoginCreateRoomBookRoomCancelRoomCheckCount();
    }
    
    public static void testRegisterLoginCreateRoomBookRoomCancelRoomCheckCount() {
        // Simulating user input with ByteArrayInputStream
        String input = "2\nuser1\nuser1@example.com\n1234567890\npassword123\n1\nuser1\npassword123\n2\nyes\nNew York\n3\n1\n1\n1\n1000.0\n1500.0\n2000.0\nyes\n3\n1\nyes\nsingle\nno\nyes\n4\n1\nyes\n5\n3\n";
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
        OyoApp.scanner = new java.util.Scanner(in);
        
        // Capture console output
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));

        // Register user
        OyoApp.main(null);
        String output = out.toString();

        // Verify expected outputs
        assert output.contains("Registration successful.");
        assert output.contains("Login successful.");
        assert output.contains("Room created successfully");
        assert output.contains("Single bed room booked successfully.");
        assert output.contains("Room booking(s) confirmed successfully.");
        assert output.contains("Booking cancelled. Reverting any changes...");
        
        // Login
        assert OyoApp.currentUser != null;

        // Create room
        int initialRoomCount = OyoApp.rooms.size();
        assert OyoApp.rooms.size() == initialRoomCount + 1;

        // Book room
        int initialBookingCount = OyoApp.bookings.size();
        assert OyoApp.bookings.size() == initialBookingCount + 1;

        // Cancel booking
        assert OyoApp.bookings.size() == initialBookingCount;
        Room room = OyoApp.rooms.get(0); // Room booked and then canceled
        assert room.getAvailableSingle() == 1; // Since we booked a single bed and then canceled it

        System.out.println("Test case passed successfully!");
    }
}



public class test {
    public static void main(String[] args) {
        testRegisterLoginCreateRoomBookRoomCheckCountReduced();
    }

    public static void testRegisterLoginCreateRoomBookRoomCheckCountReduced() {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outputStream));

        // Test case 1: Register user
        String registrationInput = "john\njohn@example.com\n1234567890\npassword123\njohn\npassword123\n2\nyes\nRoom1\n3\n1\n1\n1\n1000\n1500\n2000\nyes\n3\n1\nyes\nsingle\nno\nyes\n5\n";
        System.setIn(new ByteArrayInputStream(registrationInput.getBytes()));
        OyoApp.handleRegistration();
        String output = outputStream.toString();
        assert output.contains("Registration successful");
        assert OyoApp.getUserByUsername("john") != null;

        // Test case 2: Login user
        outputStream.reset();
        String loginInput = "john\npassword123\n";
        System.setIn(new ByteArrayInputStream(loginInput.getBytes()));
        OyoApp.handleLogin();
        output = outputStream.toString();
        assert output.contains("Login successful");
        assert OyoApp.currentUser != null;

        // Test case 3: Create Room
        assert OyoApp.rooms.size() == 1;
        Room createdRoom = OyoApp.rooms.get(0);
        assert createdRoom.getLocation().equals("Room1");
        assert createdRoom.getTotalRooms() == 3;
        output = outputStream.toString();
        assert output.contains("Room created successfully");

        // Test case 4: Verify room count reduction after booking
        assert createdRoom.getAvailableSingle() == 0;
        output = outputStream.toString();
        assert output.contains("Single bed room booked successfully");

        // Test case 5: Verify booking
        assert OyoApp.bookings.size() == 1;
        Booking booking = OyoApp.bookings.get(0);
        assert booking.getUsername().equals("john");
        assert booking.getRoomId() == createdRoom.getId();
        assert booking.getRoomType().equals("single");
        output = outputStream.toString();
        assert output.contains("Room booking(s) confirmed successfully");
        System.out.print("pass");
    }
}


public class test {
    
    public static void main(String[] args) {
        // Simulate user input for registration
        testRegisterLoginCreateTotalRoomCountEqualSingleDoubleTripleSum();
    }

    public static void testRegisterLoginCreateTotalRoomCountEqualSingleDoubleTripleSum() {
        String registrationInput = "john\njohn@example.com\n1234567890\npassword123\njohn\npassword123\n2\nyes\nRoom123\n3\n1\n1\n0\n1\n1\n1\n1000\n1500\n2000\nyes\n5\n";
        System.setIn(new ByteArrayInputStream(registrationInput.getBytes()));

        // Capture output
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outputStream));

        OyoApp.handleRegistration();
        
        String output = outputStream.toString();
        
        // Assert correct messages are displayed
        assert output.contains("Registration successful!") : "Registration message not found";
        assert output.contains("Login successful!") : "Login message not found";
        assert output.contains("Room created successfully") : "Room creation message not found";
        
        // Assert that the user is registered
        assert OyoApp.users.size() == 1 : "User registration failed";
        assert OyoApp.getUserByUsername("john") != null : "User retrieval failed";

        OyoApp.handleLogin();
        
        // Assert that the user is logged in
        assert OyoApp.currentUser != null : "User login failed";
        assert OyoApp.currentUser.getUsername().equals("john") : "Logged in user mismatch";

        // Assert that the room is created successfully
        assert OyoApp.rooms.size() == 1 : "Room creation failed";
        
        Room createdRoom = OyoApp.rooms.get(0);
        
        // Assert that the total number of rooms equals the sum of single, double, and triple rooms
        assert createdRoom.totalRooms == (createdRoom.availableSingle + createdRoom.availableDouble + createdRoom.availableTriple) : "Room count mismatch";
        
        System.out.println("Test passed!");
    }
}





// public class test {
//     public static void main(String[] args) {
//         // Prepare input for registration
//         testDeleteProfile();
    
//     }

//         public static void testDeleteProfile() {
//         String input = "john_doe\njohn@example.com\n1234567890\npassword123\njohn_doe\npassword123\nno\nyes\n3\n";
//         InputStream in = new ByteArrayInputStream(input.getBytes());
//         System.setIn(in);
        
//         // Simulate user registration
//         OyoApp.main(new String[]{}); // Start OyoApp to call registration
        
//         // Verify that the user is registered correctly
//         assert OyoApp.users.size() == 1 : "User not registered correctly";
//         User registeredUser = OyoApp.users.get(0);
//         assert registeredUser.getUsername().equals("john_doe") : "Incorrect username";
//         assert registeredUser.getEmail().equals("john@example.com") : "Incorrect email";
        
//         // Simulate user login
//         OyoApp.main(new String[]{}); // Start OyoApp to call login
        
//         // Verify that the user is logged in
//         assert OyoApp.currentUser != null : "User not logged in";
//         assert OyoApp.currentUser.getUsername().equals("john_doe") : "Logged in user is incorrect";
        
//         // Simulate viewing and deleting the profile
//         OyoApp.main(new String[]{}); // Start OyoApp to simulate user menu and profile deletion
        
//         // Verify that the profile is deleted
//         assert OyoApp.users.isEmpty() : "User profile not deleted correctly";
//         assert OyoApp.currentUser == null : "Current user not logged out after deletion";
        
//         System.out.println("Test passed!");
//     }
// }


// public class test {
//     public static void main(String[] args) {
//         // Registering a new user
//         testEditProfile();
//     }

//         public static void testEditProfile() {

//         String registrationInput = "john_doe\njohn.doe@example.com\n9876543210\npassword123\njohn_doe\npassword123\nyes\nnew.email@example.com\n1234567890\nnewpassword123\n5\n";
//         InputStream registrationStream = new ByteArrayInputStream(registrationInput.getBytes());
//         System.setIn(registrationStream);
//         OyoApp.handleRegistration(); // Register user
//         assert OyoApp.users.size() == 1 : "User registration failed";
//         System.out.println("User registered successfully!");

//         OyoApp.handleLogin(); // Log in
//         assert OyoApp.currentUser != null : "Login failed";
//         System.out.println("Login successful!");

//         // Verifying the profile is updated
//         assert OyoApp.currentUser.getEmail().equals("new.email@example.com") : "Email not updated";
//         assert OyoApp.currentUser.getPhone().equals("1234567890") : "Phone number not updated";
//         assert OyoApp.currentUser.getPassword().equals("newpassword123") : "Password not updated";
//         System.out.println("Profile updated successfully!");

//         // Test passed
//         System.out.println("Test passed!");
//     }
// }


// public class test {
//     public static void main(String[] args) {
//         // Test Case for Registration, Login (Wrong Email, Wrong Password, Valid Credentials)
//         testLoginAllEdgeCases();
//     }
//         public static void testLoginAllEdgeCases() {

//         // Register a new user
//         String registrationInput = "john_doe\njohn.doe@example.com\n9876543210\npassword123\nwrong_email@example.com\npassword123\njohn_doe\nwrongpassword\njohn_doe\npassword123\n5\n3\n";
//         InputStream registrationStream = new ByteArrayInputStream(registrationInput.getBytes());
//         System.setIn(registrationStream);
//         OyoApp.handleRegistration();
        
//         OyoApp.handleLogin();

//         OyoApp.handleLogin();
        
//         OyoApp.handleLogin();

//         // Check if user exists in the list after registration
//         User user = OyoApp.getUserByUsername("john_doe");
//         assert user != null : "User should be registered";
        
//         System.out.println("Test passed!");
//     }
// }


// public class test {
//     public static void main(String[] args) {

//         testRegisterAllEdgeCase();

//     }
//         public static void testRegisterAllEdgeCase() {

//         String input = "john_doe\njohn@example.com\n1234567890\npassword123\njohn_doe\njane_doe\ninvalid_email\njane@example.com\n12345\n1112223333\npass\nsecurePass123\n3\n3\n";
//         InputStream in = new ByteArrayInputStream(input.getBytes());
//         System.setIn(in);
//         OyoApp.handleRegistration();
//         assert OyoApp.users.size() == 1 : "User not registered correctly";
//         assert OyoApp.users.get(0).getUsername().equals("john_doe") : "Username not correctly saved";

//         OyoApp.handleRegistration();         
//         OyoApp.handleRegistration();

//         assert OyoApp.users.size() == 2 : "Second user not registered correctly";
//         assert OyoApp.users.get(1).getUsername().equals("jane_doe") : "Second user's username not correctly saved";

//         System.out.println("All tests passed!");
//     }
// }
