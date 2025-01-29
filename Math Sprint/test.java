import java.util.*;
import java.io.InputStream;
import java.io.ByteArrayInputStream;
import java.io.*;
import java.util.*;

//test the customizeAndPlayGame method
// public class test {
//   public static void main(String[] args) {
//         testEvaluateProblem();
//         testGenerateProblem();

//   }
//   // Test the generateProblem method
//   public static void testGenerateProblem() {
//         try {
//             // Generate a problem using operators "+" and "-"
//             String problem = MathSprintGame.generateProblem(1, 10, List.of("+", "-"));
//             assert problem != null && !problem.isEmpty() : "Generated problem is invalid";

//             System.out.println("testGenerateProblem: Passed");
//         } catch (AssertionError e) {
//             System.out.println("testGenerateProblem: Failed - " + e.getMessage());
//         }
//     }

//     // Test the evaluateProblem method
//     public static void testEvaluateProblem() {
//         try {
//             // Evaluate a basic addition problem
//             int result = MathSprintGame.evaluateProblem("2 + 3");
//             assert result == 5 : "Evaluation mismatch for '2 + 3'";

//             // Evaluate a division problem
//             result = MathSprintGame.evaluateProblem("10 / 2");
//             assert result == 5 : "Evaluation mismatch for '10 / 2'";

//             System.out.println("testEvaluateProblem: Passed");
//         } catch (AssertionError e) {
//             System.out.println("testEvaluateProblem: Failed - " + e.getMessage());
//         }
//     }
// }

// ++++++++++++++++++++++++++


// public class test{
//     public static void main(String args[]){
//         try {
//             // Reset scores
//             MathSprintGame.player1Score.set(0);
//             MathSprintGame.player2Score.set(0);

//             // Simulate score increment for Player 1 and Player 2
//             MathSprintGame.incrementPlayerScore("Player 1", 10);
//             MathSprintGame.incrementPlayerScore("Player 2", 15);

//             // Assert scores
//             assert MathSprintGame.player1Score.get() == 10 : "Player 1 Score mismatch!";
//             assert MathSprintGame.player2Score.get() == 15 : "Player 2 Score mismatch!";
//             System.out.println("Test 1 passed: Shared variable access and static variable fixes verified.");
//         } catch (AssertionError e) {
//             System.out.println("Test 1 failed: " + e.getMessage());
//         }
//     }
// }


// public class test{
//     public static void main(String args[]){
//         try {
//             // Mock input for single-player mode
//             String input = "1\n1\n10\n+\n1\n1\n1";
//             ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
//             System.setIn(in);

//             // Start single-player game
//             MathSprintGame.startSinglePlayerGame();

//             // Assert player1Score (should be updated in single-player mode)
//             assert MathSprintGame.player1Score.get() >= 0 : "Player 1 Score not updated properly!";
//             System.out.println("Test 2 passed: Global scanner and simultaneous game modes fixes verified.");
//         } catch (AssertionError e) {
//             System.out.println("Test 2 failed: " + e.getMessage());
//         }

//     }
// }


// // trieal pblm 
// public class test {
//     public static void main(String args[]) {
//         // Simulating inputs for two players
//         String secinput = "2\n1\n10\n*\n1\n1\n2\n1\n1\n1\n1\n1"; // Two Player -> 5 questions each
//         System.setIn(new ByteArrayInputStream(secinput.getBytes()));

//         try {
//             MathSprintGame.startTwoPlayerGame();
//             try {
//                 assert MathSprintGame.player1Score.get() >= 0 : "Player 1 score is not updated in two-player mode!";
//                 System.out.println("Player 1 Score Test: Passed");
//             } catch (AssertionError e) {
//                 System.out.println("Player 1 Score Test: Failed - " + e.getMessage());
//             }

//             try {
//                 assert MathSprintGame.player2Score.get() >= 0 : "Player 2 score is not updated in two-player mode!";
//                 System.out.println("Player 2 Score Test: Passed");
//             } catch (AssertionError e) {
//                 System.out.println("Player 2 Score Test: Failed - " + e.getMessage());
//             }
//         } catch (Exception e) {
//             System.out.println("Exception occurred in two-player game: Failed");
//         }
//     }
// }


//         Simulating two threads incrementing player scores

// public class test {
//     public static void main(String args[]) {
//    // Test Case 1: Shared Variable Access & Concurrent Question Evaluation

//         // Simulating two threads incrementing player scores
//         Thread player1 = new Thread(() -> MathSprintGame.incrementPlayerScore("Player 1", 10));
//         Thread player2 = new Thread(() -> MathSprintGame.incrementPlayerScore("Player 2", 20));

//         player1.start();
//         player2.start();

//         try {
//             player1.join();
//             player2.join();

//             try {
//                 assert MathSprintGame.player1Score.get() == 10 : "Player 1 score mismatch!";
//                 System.out.println("Player 1 score test: Passed");
//             } catch (AssertionError e) {
//                 System.out.println("Player 1 score test: Failed - " + e.getMessage());
//             }

//             try {
//                 assert MathSprintGame.player2Score.get() == 20 : "Player 2 score mismatch!";
//                 System.out.println("Player 2 score test: Passed");
//             } catch (AssertionError e) {
//                 System.out.println("Player 2 score test: Failed - " + e.getMessage());
//             }
//         } catch (InterruptedException e) {
//             System.out.println("Thread interruption occurred: Failed");
//         }
//     }
// }

// // invalid answer /stack overflow
// public class test{
//     public static void main(String args[]){
//         String input = "2\n-5\n1\nabc\n10\n/\nabc\n1\n2\n1\n1\n1\n1";
//         System.setIn(new ByteArrayInputStream(input.getBytes()));

//         try {
//             MathSprintGame.startTwoPlayerGame();
//             throw new IllegalArgumentException("Expected IllegalArgumentException due to invalid question input");
//         } catch (IllegalArgumentException e) {
//             // Exception is expected, test passes
//             System.out.println("Two-Player Game: Caught IllegalArgumentException as expected");

//         }
        
//     }
// }


// public class test{
//     public static void main(String args[]){
//          // Simulating input where number of questions is invalid and non-integer input for number range
//          String input = "2\n-5\n1\nabc\n10\n/\n1\n2\n1\n1\n1\n1";
//          System.setIn(new ByteArrayInputStream(input.getBytes()));
 
//          try {
//              MathSprintGame.startTwoPlayerGame();
//              throw new IllegalArgumentException("Expected IllegalArgumentException due to invalid question input");
//          } catch (IllegalArgumentException e) {
//              // Exception is expected, test passes
//              System.out.println("Test 1 passed: " + e.getMessage());
//          }
       
//     }
// }


// public class test{
//     public static void main(String args[]){
//         // Simulating input where the user enters invalid operator and empty operator list
//         String input = "2\n1\n20\n#\n\n/\n1\n2\n2\n1\n1\n1"; // Invalid operator and empty operator list
//         System.setIn(new ByteArrayInputStream(input.getBytes()));

//         try {
//             MathSprintGame.startTwoPlayerGame();
//             throw new IllegalArgumentException("Expected IllegalArgumentException due to invalid operator");
//         } catch (IllegalArgumentException e) {
//             // Exception is expected, test passes
//             System.out.println("Test 1 passed: " + e.getMessage());

//         }
           
//     }
// }


// public class test{
//     public static void main(String args[]){
//         // Simulating input for single player with 1 question, range 10, and operator /
//         String input = "1\n1\n10\n/\n1\n1";
//         System.setIn(new ByteArrayInputStream(input.getBytes()));

//         try {
//             MathSprintGame.startSinglePlayerGame();
//         } catch (ArithmeticException e) {
//             throw new AssertionError("Expected ArithmeticException due to division by zero");
//         }

//         try {
//             // Ensure no overflow in time, even if elapsed time is handled
//             if (System.nanoTime() <= 0) {
//                 throw new AssertionError("Expected time measurement using nanoTime");
//             }
//         } catch (Exception e) {
//             throw new AssertionError("Unexpected exception occurred during time measurement");
//         }
//     }
// }

