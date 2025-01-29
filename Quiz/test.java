import java.util.*;
import java.util.concurrent.*;
import java.io.*;

import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import java.io.*;
import java.util.*;

import java.util.Scanner;

// valid/invalid registration check
public class test {

    public static void main(String[] args) {
        try {
            // Clear existing users
            QuizApp.users.clear();

            // Valid registration
            QuizApp.scanner = new Scanner("validUser\nvalidEmail@example.com\npassword1234\npassword1234\n");
            try {
                QuizApp.registerUser();
                assert QuizApp.users.containsKey("validEmail@example.com") 
                    : "Test failed: User not added to registry.";
                System.out.println("Test passed: Valid user registration successful.");
                assert true : "Valid registration test case passed.";
            } catch (Exception e) {
                System.out.println("Test failed: Valid registration threw exception: " + e.getMessage());
                assert false : "Valid registration test case failed.";
            }

            // Invalid registration (invalid email format)
            QuizApp.scanner = new Scanner("invalidUser\ninvalidEmail\npassword1234\npassword1234\n");
            try {
                QuizApp.registerUser();
                System.out.println("Test failed: Invalid email registration not rejected.");
                assert false : "Invalid email format test case failed.";
            } catch (IllegalArgumentException e) {
                System.out.println("Test passed: Invalid email registration rejected.");
                assert true : "Invalid email format test case passed.";
            }

            // Invalid registration (short password)
            QuizApp.scanner = new Scanner("shortUser\nshort@example.com\nshort\nshort\n");
            try {
                QuizApp.registerUser();
                System.out.println("Test failed: Short password registration not rejected.");
                assert false : "Short password test case failed.";
            } catch (IllegalArgumentException e) {
                System.out.println("Test passed: Short password registration rejected.");
                assert true : "Short password test case passed.";
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}










// public class test{
//     public static void main(String args[]){
//         QuizApp.users.clear();
//     QuizApp.questions.clear();

//     // Register and login
//     QuizApp.scanner = new Scanner("duplicateQuizUser\nduplicateQuiz@example.com\npassword123\npassword123\n");
//     QuizApp.registerUser();
//     QuizApp.scanner = new Scanner("duplicateQuiz@example.com\npassword123\n");
//     QuizApp.loginUser();

//     // Add a question
//     QuizApp.scanner = new Scanner("Question 1\nOption 1\nOption 2\nOption 3\nOption 4\n1\n");
//     QuizApp.createQuiz();

//     // Attempt to add the same question again
//     QuizApp.scanner = new Scanner("Question 1\nOption 1\nOption 2\nOption 3\nOption 4\n1\n");
//     try {
//         QuizApp.createQuiz();
//         throw new AssertionError("Duplicate question not rejected");
//     } catch (IllegalArgumentException e) {
//         System.out.println("Test passed: Duplicate question rejected.");
//     }

//     }
// }



// // Duplicate/empty option handling
// public class test {

//     public static void main(String[] args) {
//         QuizApp.users.clear();
//         QuizApp.questions.clear();

//         // Register and login
//         QuizApp.scanner = new Scanner("quizUser\nquizUser@example.com\npassword123\npassword123\n");
//         QuizApp.registerUser();
//         QuizApp.scanner = new Scanner("quizUser@example.com\npassword123\n");
//         QuizApp.loginUser();

//         // Valid question
//         QuizApp.scanner = new Scanner("Question 1\nOption 1\nOption 2\nOption 3\nOption 4\n1\n");
//         QuizApp.createQuiz();
//         assert QuizApp.questions.size() == 1 : "Valid question addition failed";

//         // Duplicate options
//         QuizApp.scanner = new Scanner("Question 2\nOption 1\nOption 1\nOption 3\nOption 4\n1\n");
//         try {
//             QuizApp.createQuiz();
//             throw new AssertionError("Duplicate options not rejected");
//         } catch (IllegalArgumentException e) {
//             System.out.println("Test passed: Duplicate options rejected.");
//         }

//         // Empty option
//         QuizApp.scanner = new Scanner("Question 3\n\nOption 2\nOption 3\nOption 4\n2\n");
//         try {
//             QuizApp.createQuiz();
//             throw new AssertionError("Empty options not rejected");
//         } catch (IllegalArgumentException e) {
//             System.out.println("Test passed: Empty options rejected.");
//         }
//     }
// }



// public class test{
//     public static void main(String args[]){
//          // Duplicate registration
//          try{
//          QuizApp.scanner = new Scanner("user1\nuser1@example.com\npassword1234\n");
//          QuizApp.registerUser();
//          System.out.println("Test passed: First registration successful.");

//          QuizApp.scanner = new Scanner("user1Duplicate\nuser1@example.com\npassword1234\n");
//          try {
//              QuizApp.registerUser();
//              System.out.println("Test failed: Duplicate email registration not rejected.");
//          } catch (IllegalArgumentException e) {
//              System.out.println("Test passed: Duplicate email registration rejected.");
//          }
//      } catch (Exception e) {
//          e.printStackTrace();
//      }
//     }
//     }






// public class test {
//     public static void main(String[] args) {
//         try {
//             // Clear existing users
//             QuizApp.users.clear();

//             // Valid registration
//             QuizApp.scanner = new Scanner("validUser\nvalidEmail@example.com\npassword1234\n");
//             QuizApp.registerUser();
//             assert QuizApp.users.containsKey("validEmail@example.com") : "Test failed: User not added to registry.";
//             System.out.println("Test passed: Valid user registration successful.");

//             // Invalid registration (invalid email format)
//             QuizApp.scanner = new Scanner("invalidUser\ninvalidEmail\npassword1234\n");
//             try {
//                 QuizApp.registerUser();
//                 System.out.println("Test failed: Invalid email registration not rejected.");
//             } catch (IllegalArgumentException e) {
//                 System.out.println("Test passed: Invalid email registration rejected.");
//             }

//             // Invalid registration (short password)
//             QuizApp.scanner = new Scanner("shortUser\nshort@example.com\nshort\n");
//             try {
//                 QuizApp.registerUser();
//                 System.out.println("Test failed: Short password registration not rejected.");
//             } catch (IllegalArgumentException e) {
//                 System.out.println("Test passed: Short password registration rejected.");
//             }
//         } catch (Exception e) {
//             e.printStackTrace();
//         }
//     }
// }




// class test {
//     public static void main(String[] args) {
//         try {
//             // Clear existing users
//             QuizApp.users.clear();

//             // Valid registration
//             QuizApp.scanner = new Scanner("validUser\nvalidEmail@example.com\npassword1234\n");
//             try {
//                 QuizApp.registerUser();
//                 assert QuizApp.users.containsKey("validEmail@example.com") : "Valid user registration failed";
//                 System.out.println("Test passed: Valid user registration successful.");
//             } catch (ValueError e) {
//                 System.out.println("Test failed: " + e.getMessage());
//             }

//             // Invalid registration (invalid email format)
//             QuizApp.scanner = new Scanner("invalidUser\ninvalidEmail\npassword1234\n");
//             try {
//                 QuizApp.registerUser();
//                 System.out.println("Test failed: Invalid email registration not rejected.");
//             } catch (ValueError e) {
//                 System.out.println("Test passed: Caught ValueError for invalid email: " + e.getMessage());
//             }

//             // Invalid registration (short password)
//             QuizApp.scanner = new Scanner("shortUser\nshort@example.com\nshort\n");
//             try {
//                 QuizApp.registerUser();
//                 System.out.println("Test failed: Short password registration not rejected.");
//             } catch (ValueError e) {
//                 System.out.println("Test passed: Caught ValueError for short password: " + e.getMessage());
//             }
//         } catch (Exception e) {
//             e.printStackTrace();
//         }
//     }
// }


// // input mismatch 

// public class test{
//     public static void main(String args[]){
//      // Simulate input for the menu: non-integer followed by valid integer for exit
//         ByteArrayInputStream simulatedInput = new ByteArrayInputStream("abc\n6\n".getBytes());
//         System.setIn(simulatedInput);

//         // Capture the output to verify behavior
//         ByteArrayOutputStream outputCapture = new ByteArrayOutputStream();
//         System.setOut(new PrintStream(outputCapture));

//         try {
//             QuizApp.main(null); // Run the application
//         } catch (NumberFormatException e) {
//             throw new AssertionError("The application threw InputMismatchException on invalid input.", e);
//         } catch (Exception e) {
//             throw new AssertionError("The application crashed on invalid input.", e);
//         }

//         String output = outputCapture.toString();
//         assert output.contains("Invalid input. Please enter a valid integer.") :
//                 "Expected invalid input message not found.";

//         // Indicate test case passed
//         System.out.println("Test Case Passed.");
//     }
// }

// public class test {
// //verify thread safety in playquiz scoring 
//     public static void main(String args[]) {
//         QuizApp.questions.clear();
//         QuizApp.questions.add(new Question("What is 2+2?", "3", "4", "5", "6", 2));
//         QuizApp.questions.add(new Question("What is 3+3?", "5", "6", "7", "8", 2));

//         Thread t1 = new Thread(() -> {
//             synchronized (QuizApp.loggedInUserLock) {
//                 QuizApp.loggedInUser = new User("User1", "user1@example.com", "password1");
//             }

//             // Simulate a scoring mechanism without human interaction
//             int score = 0;
//             for (Question question : Collections.unmodifiableList(QuizApp.questions)) {
//                 if (question.getCorrectOption() == 2) { // Assume correct answers for simplicity
//                     score += 5;
//                 }
//             }
//             System.out.println("Thread 1 Score: " + score);
//         });

//         Thread t2 = new Thread(() -> {
//             synchronized (QuizApp.loggedInUserLock) {
//                 QuizApp.loggedInUser = new User("User2", "user2@example.com", "password2");
//             }

//             // Simulate a scoring mechanism without human interaction
//             int score = 0;
//             for (Question question : Collections.unmodifiableList(QuizApp.questions)) {
//                 if (question.getCorrectOption() == 2) { // Assume correct answers for simplicity
//                     score += 5;
//                 }
//             }
//             System.out.println("Thread 2 Score: " + score);
//         });

//         t1.start();
//         t2.start();

//         try {
//             t1.join();
//             t2.join();
//         } catch (InterruptedException e) {
//             throw new AssertionError("Thread interrupted");
//         }

//         System.out.println("Test case 3 passed.");

//     }
// }

// // Verify Thread Safety of loggedInUser
// QuizApp.users.put("test1@example.com", new User("User1", "test1@example.com", "password1"));
//         QuizApp.users.put("test2@example.com", new User("User2", "test2@example.com", "password2"));

//         Thread t1 = new Thread(() -> {
//             synchronized (QuizApp.loggedInUserLock) {
//                 QuizApp.loggedInUser = QuizApp.users.get("test1@example.com");
//             }
//         });

//         Thread t2 = new Thread(() -> {
//             synchronized (QuizApp.loggedInUserLock) {
//                 QuizApp.loggedInUser = QuizApp.users.get("test2@example.com");
//             }
//         });

//         t1.start();
//         t2.start();

//         try {
//             t1.join();
//             t2.join();
//         } catch (InterruptedException e) {
//             throw new AssertionError("Thread interrupted");
//         }

//         synchronized (QuizApp.loggedInUserLock) {
//             if (QuizApp.loggedInUser == null) {
//                 throw new AssertionError("loggedInUser should not be null after concurrent access.");
//             }
//         }

//         System.out.println("Test case 1 passed.");



// public class test{
//     public static void main(String args[]){
//     //duplicate empty option field
//      QuizApp.users.clear();
//         QuizApp.questions.clear();

//         // Register and login
//         QuizApp.scanner = new Scanner("quizUser\nquizUser@example.com\npassword123\npassword123\n");
//         QuizApp.registerUser();
//         QuizApp.scanner = new Scanner("quizUser@example.com\npassword123\n");
//         QuizApp.loginUser();

//         // Valid question
//         QuizApp.scanner = new Scanner("Question 1\nOption 1\nOption 2\nOption 3\nOption 4\n1\n");
//         QuizApp.createQuiz();
//         assert QuizApp.questions.size() == 1 : "Valid question addition failed";

//         // Duplicate options
//         QuizApp.scanner = new Scanner("Question 2\nOption 1\nOption 1\nOption 3\nOption 4\n1\n");
//         try {
//             QuizApp.createQuiz();
//             throw new AssertionError("Duplicate options not rejected");
//         } catch (IllegalArgumentException e) {
//             // Expected
//         }

//         // Empty option
//         QuizApp.scanner = new Scanner("Question 3\n\nOption 2\nOption 3\nOption 4\n2\n");
//         try {
//             QuizApp.createQuiz();
//             throw new AssertionError("Empty options not rejected");
//         } catch (IllegalArgumentException e) {
//             // Expected
//         }

//     }
// }

// //duplicate question

// public class test{
//     public static void main(String args[]){
//       QuizApp.users.clear();
//         QuizApp.questions.clear();

//         // Register and login
//         QuizApp.scanner = new Scanner("duplicateQuizUser\nduplicateQuiz@example.com\npassword123\npassword123\n");
//         QuizApp.registerUser();
//         QuizApp.scanner = new Scanner("duplicateQuiz@example.com\npassword123\n");
//         QuizApp.loginUser();

//         // Add a question
//         QuizApp.scanner = new Scanner("Question 1\nOption 1\nOption 2\nOption 3\nOption 4\n1\n");
//         QuizApp.createQuiz();

//         // Add the same question again
//         QuizApp.scanner = new Scanner("Question 1\nOption 1\nOption 2\nOption 3\nOption 4\n1\n");
//         try {
//             QuizApp.createQuiz();
//             throw new AssertionError("Duplicate question not rejected");
//         } catch (IllegalArgumentException e) {
//             // Expected
//         }
//     }
// }

// //retry and logout 
// QuizApp.users.clear();
//         QuizApp.questions.clear();

//         // Register and login
//         QuizApp.scanner = new Scanner("retryUser\nretry@example.com\npassword123\npassword123\n");
//         QuizApp.registerUser();
//         QuizApp.scanner = new Scanner("retry@example.com\npassword123\n");
//         QuizApp.loginUser();

//         // Add a question
//         QuizApp.scanner = new Scanner("Question 1\nOption 1\nOption 2\nOption 3\nOption 4\n1\n");
//         QuizApp.createQuiz();

//         // Play quiz and retry
//         QuizApp.scanner = new Scanner("1\n1\n2\n3\n4\n1\n1\n");
//         QuizApp.playQuiz();

//         // Logout
//         QuizApp.logoutUser();
//         assert QuizApp.loggedInUser == null : "Logout failed after retrying quiz";


// //valid and invalid registration
// public class test {
//     public static void main(String args[]) throws ValueError {
//         QuizApp.users.clear();

//         // Valid registration
//         QuizApp.scanner = new Scanner("validUser\nvalidEmail@example.com\npassword123\npassword123\n");
//         QuizApp.registerUser();
//         assert QuizApp.users.containsKey("validEmail@example.com") : "Valid user registration failed";

//         // Invalid registration (invalid email format)
//         QuizApp.scanner = new Scanner("invalidUser\ninvalidEmail\npassword123\npassword123\n");
//         try {
//             QuizApp.registerUser();
//             throw new ValueError("Invalid email registration not rejected");
//         } catch (ValueError e) {
//             System.out.println("Caught ValueError for invalid email: " + e.getMessage());
//         }

//         // Invalid registration (short password)
//         QuizApp.scanner = new Scanner("shortUser\nshort@example.com\nshort\nshort\n");
//         try {
//             QuizApp.registerUser();
//             throw new ValueError("Short password registration not rejected");
//         } catch (ValueError e) {
//             System.out.println("Caught ValueError for short password: " + e.getMessage());
//         }
//     }
// }

// // define the custom ValueError exception class 
// class ValueError extends Exception {
//     public ValueError(String message) {
//         super(message);
//     }
// }



//duplicate registration

// public class test{
//     public static void main(String args[]) throws ValueError{

// //duplicate registration
// QuizApp.users.clear();

//         QuizApp.scanner = new Scanner("user1\nuser1@example.com\npassword123\npassword123\n");
//         QuizApp.registerUser();

//         QuizApp.scanner = new Scanner("user1Duplicate\nuser1@example.com\npassword123\npassword123\n");
//         try{
//             QuizApp.registerUser();
//             throw new ValueError("Duplicate email registration not rejected");
//         } catch (Exception e) {
//             throw new ValueError("Duplicate email registration rejected" + e.getMessage());
//         }
//     }
// }
// // define the custom valueError exception class
// class ValueError extends Exception {

//     public ValueError(String message) {
//       super(message);
//     }
//   }


