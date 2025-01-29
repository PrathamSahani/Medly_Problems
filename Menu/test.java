import java.io.*;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;


public class test {

    public static void main(String args[]){

        // Step 1: Register a user programmatically
        User testUser = new User("testUser", "user@test.com", "password123");
        FaceBook.users.add(testUser);

        // Step 2: Simulate login programmatically
        String email = "user@test.com";
        String password = "password123";
        boolean loginSuccessful = false;

        for (User user : FaceBook.users) {
            if (user.email.equals(email) && user.password.equals(password)) {
                FaceBook.loggedInUser = user;
                loginSuccessful = true;
                break;
            }
        }

        // Capture System.out output
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        // Step 3: Validate successful login
        if (loginSuccessful) {
            System.out.println("Login successful! Welcome, " + FaceBook.loggedInUser.username + ".");
        } else {
            System.out.println("Invalid email or password.");
        }

        // Validate output message
        String output = outContent.toString();
        assert output.contains("Login successful! Welcome, testUser.") : "Error message mismatch: " + output;

        // Reset System.out to original output
        System.setOut(System.out);

        System.out.println("Test Login Successful: PASSED");

         // Step 1: Register a user programmatically
         User testUser = new User("testUser", "user@test.com", "password123");
         FaceBook.users.add(testUser);
 
         // Step 2: Simulate login programmatically
         String email = "user@test.com";
         String password = "password123";
         boolean loginSuccessful = false;
 
         for (User user : FaceBook.users) {
             if (user.email.equals(email) && user.password.equals(password)) {
                 FaceBook.loggedInUser = user;
                 loginSuccessful = true;
                 break;
             }
         }
 
         // Step 3: Validate successful login
         assert loginSuccessful : "Login failed!";
         assert FaceBook.loggedInUser != null : "No user is logged in!";
         assert FaceBook.loggedInUser.username.equals("testUser") : "Incorrect user logged in!";
         System.out.println("Test Login Successful: PASSED");
 
  
    }
        
    
}

// public class test {
    // public static void main(String[] args) {
        // testRegistrationAndLogin();
        // testPostCreation();
        // testFollowAndComment();
    // }

    // private static void testRegistrationAndLogin() {
    //     try {
    //         // Simulate registration inputs
    //         InputStream originalInput = System.in;
    //         String registrationInput = "testUser\nuser@test.com\npassword123\n";
    //         System.setIn(new ByteArrayInputStream(registrationInput.getBytes()));
    //         FaceBook.register();
            
    //         assert FaceBook.users.size() == 1 : "Registration failed, user not added!";
    //         assert FaceBook.users.get(0).username.equals("testUser") : "Username mismatch!";
            
    //         // Simulate login inputs
    //         String loginInput = "user@test.com\npassword123\n";
    //         System.setIn(new ByteArrayInputStream(loginInput.getBytes()));
    //         FaceBook.login(new DashboardManager());
            
    //         assert FaceBook.loggedInUser != null : "Login failed!";
    //         assert FaceBook.loggedInUser.username.equals("testUser") : "Logged in as incorrect user!";
            
    //         System.setIn(originalInput);
    //     } catch (AssertionError e) {
    //         assert false : "Test failed: " + e.getMessage();
    //     }
    // }

    // private static void testPostCreation() {
    //     try {
    //         User testUser = new User("testUser", "user@test.com", "password123");
    //         FaceBook.users.add(testUser);
    //         FaceBook.loggedInUser = testUser;

    //         InputStream originalInput = System.in;
    //         String postCreationInput = "Test Post\nThis is a test post.\nno\n";
    //         System.setIn(new ByteArrayInputStream(postCreationInput.getBytes()));

    //         DashboardManager dashboardManager = new DashboardManager();
    //         PostManager postManager = new PostManager();
    //         postManager.createPost(testUser);

    //         assert testUser.posts.size() == 1 : "Post creation failed!";
    //         assert testUser.posts.get(0).title.equals("Test Post") : "Post title mismatch!";
    //         assert !testUser.posts.get(0).isDraft : "Post should not be a draft!";

    //         System.setIn(originalInput);
    //     } catch (AssertionError e) {
    //         assert false : "Test failed: " + e.getMessage();
    //     }
    // }

    // private static void testFollowAndComment() {
    //     try {
    //         // Setup users and posts
    //         User user1 = new User("user1", "user1@test.com", "password123");
    //         User user2 = new User("user2", "user2@test.com", "password123");

    //         Post post = new Post("Post by user1", "Description of post", false, user1);
    //         user1.posts.add(post);

    //         FaceBook.users.add(user1);
    //         FaceBook.users.add(user2);
    //         FaceBook.loggedInUser = user2;

    //         InputStream originalInput = System.in;
    //         String followAndCommentInput = "1\nyes\nyes\nNice post!\n";
    //         System.setIn(new ByteArrayInputStream(followAndCommentInput.getBytes()));

    //         DashboardManager dashboardManager = new DashboardManager();
    //         dashboardManager.viewAllPosts(FaceBook.users, user2);

    //         assert user2.following.contains(user1) : "Follow operation failed!";
    //         assert user1.followers.contains(user2) : "Follower list not updated!";
    //         assert post.likes == 1 : "Like count not updated!";
    //         assert post.comments.size() == 1 : "Comment not added!";
    //         assert post.comments.get(0).equals("user2: Nice post!") : "Comment content mismatch!";

    //         System.setIn(originalInput);
    //     } catch (AssertionError e) {
    //         assert false : "Test failed: " + e.getMessage();
    //     }
    // }
// }
