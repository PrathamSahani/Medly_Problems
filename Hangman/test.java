import java.io.ByteArrayInputStream;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;


// import java.io.ByteArrayInputStream;
// import java.util.*;
// import java.util.concurrent.ConcurrentHashMap;

// //display CrossWordBox visually correctly
public class test {

  public static void main(String[] args) {
    try {
      List<String> wordList = Arrays.asList("JAVA");
      Map<String, String> hints = new ConcurrentHashMap<>();
      hints.put("JAVA", "A programming language");

      // wrong guesses and checking CrossWordBox display
      String wrongGuesses = "X\nY\nZ\nK\nB\nC"; // each incorrect guess is on a new line
      System.setIn(new ByteArrayInputStream(wrongGuesses.getBytes()));

      // expected CrossWordBox displays after each wrong guess
      String[] expectedCrossWordBoxStages = {
        CrossWordBox.stages[5], // after 4 wrong guess
        CrossWordBox.stages[4], // after 5 wrong guesses
        CrossWordBox.stages[3], // after 6 wrong guesses
        CrossWordBox.stages[2], // after 7 wrong guesses
        CrossWordBox.stages[1], // after 8 wrong guesses
        CrossWordBox.stages[0], // after 9 wrong guesses
      };

      // Play CrossWordBox
      CrossWordBox.playCrossWordBox(wordList, hints);

      // loop through the wrong guesses and assert CrossWordBox display
      for (int i = 0; i < wrongGuesses.split("\n").length; i++) {
        // check the CrossWordBox stage after each wrong guess
        String CrossWordBoxDisplay = CrossWordBox.displayCrossWordBox(i + 1);
        if (!CrossWordBoxDisplay.equals(expectedCrossWordBoxStages[i])) {
          throw new AssertionError("Test failed: Incorrect CrossWordBox display after " + (i + 1) + " wrong guesses.");
        }
      }

      // If all checks pass
      System.out.println("Test passed: CrossWordBox display updated correctly after each wrong guess.");
    } catch (Exception e) {
      throw new AssertionError("Exception occurred during CrossWordBox display test: " + e.getMessage());
    }
  }
}


// handle invalid i/p special character, number , double letter
// public class test {

//   public static void main(String[] args) {
//     try {
//       List<String> wordList = Arrays.asList("JAVA");
//       Map<String, String> hints = new ConcurrentHashMap<>();
//       hints.put("JAVA", "A programming language");

//       // enter several invalid inputs followed by a valid input for the test
//       String simulatedInput = "9\n@\nJ\n8\nA\n#\nSKIP"; // invalid number, special char, valid letter
//       System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));

//       // play CrossWordBox game
//       CrossWordBox.playCrossWordBox(wordList, hints);

//       // Assert that valid input is correctly handled, invalid input should throw exception
//       assert false : "Test failed: Invalid input handling during guessing should throw an exception.";
//     } catch (IllegalArgumentException e) {
//       // Assertion for invalid input handling
//       assert true : "Test passed: Invalid input correctly thrown exception.";
//     } catch (Exception e) {
//       throw new AssertionError("Exception occurred during invalid input test: " + e.getMessage());
//     }
//   }
// }




// import java.io.ByteArrayInputStream;
// import java.util.*;

// //valid/invalid registration with proepr format
// public class Main {

//   public static void main(String[] args) {
//     // case 1: Valid registration
//     try {
//       System.setIn(new ByteArrayInputStream("testuser\nvalidPass123\n".getBytes()));
//       CrossWordBox.register();
//       assert CrossWordBox.userDatabase.containsKey("testuser") : "Valid registration failed.";
//     } catch (Exception e) {
//       assert false : "Unexpected exception during valid registration: " + e.getMessage();
//     }

//     // case 2: Short username and password
//     try {
//       System.setIn(new ByteArrayInputStream("ab\n123\n".getBytes()));
//       CrossWordBox.register();
//       assert false : "Short username and password should have caused IllegalArgumentException.";
//     } catch (IllegalArgumentException e) {
//       // Expected behavior
//       assert e
//         .getMessage()
//         .equals(
//           "Username must be at least 3 characters long, and password must be at least 8 characters."
//         ) : "Unexpected exception message: " + e.getMessage();
//     } catch (Exception e) {
//       assert false : "Unexpected exception type: " + e.getMessage();
//     }

//     System.out.println("All registration tests passed.");
//   }
// }



// import java.io.ByteArrayInputStream;
// import java.util.*;
// import java.util.concurrent.ConcurrentHashMap;
// import java.util.concurrent.CopyOnWriteArrayList;

// public class Main {

//   public static void main(String[] args) {
//     try {
//       CrossWordBox.isLoggedIn.set(true);
//       List<String> wordList = new CopyOnWriteArrayList<>();
//       Map<String, String> hints = new ConcurrentHashMap<>();

//       // Valid addition
//       try {
//         System.setIn(new ByteArrayInputStream("JAVA\nA programming language\n".getBytes()));
//         CrossWordBox.addWordAndHint(wordList, hints);
//         assert wordList.contains("JAVA") &&
//         "A programming language".equals(hints.get("JAVA")) : "Valid word and hint addition failed";
//       } catch (IllegalArgumentException e) {
//         assert false : "Unexpected IllegalArgumentException for valid input: " + e.getMessage();
//       } catch (Exception e) {
//         assert false : "Unexpected exception for valid input: " + e.getMessage();
//       }

//       // Duplicate word
//       try {
//         System.setIn(new ByteArrayInputStream("JAVA\nAnother hint\n".getBytes()));
//         CrossWordBox.addWordAndHint(wordList, hints);
//         assert false : "Duplicate word was added";
//       } catch (IllegalArgumentException e) {
//         assert e.getMessage().equals("Word already exists.") : "Unexpected exception message: " + e.getMessage();
//       } catch (Exception e) {
//         assert false : "Unexpected exception for duplicate word: " + e.getMessage();
//       }

//       // Empty word or hint
//       try {
//         System.setIn(new ByteArrayInputStream("\n\n".getBytes()));
//         CrossWordBox.addWordAndHint(wordList, hints);
//         assert false : "Empty word or hint was added";
//       } catch (IllegalArgumentException e) {
//         assert e.getMessage().equals("Word and hint cannot be empty.") : "Unexpected exception message: " +
//         e.getMessage();
//       } catch (Exception e) {
//         assert false : "Unexpected exception for empty input: " + e.getMessage();
//       }

//       System.out.println("Add word and hint tests passed.");
//     } catch (Exception e) {
//       System.err.println("Exception occurred during addWordAndHint test: " + e.getMessage());
//     }
//   }
// }


// import java.io.ByteArrayInputStream;
// import java.util.*;
// import java.util.concurrent.ConcurrentHashMap;
// import java.util.concurrent.CopyOnWriteArrayList;

// //adding skip feature
// public class Main {

//   public static void main(String[] args) {
//     try {
//       List<String> wordList = Arrays.asList("PYTHON");
//       Map<String, String> hints = new ConcurrentHashMap<>();
//       hints.put("PYTHON", "A popular programming language");

//       // user input (user enters SKIP)
//       System.setIn(new ByteArrayInputStream("SKIP\n".getBytes()));

//       // invoke the CrossWordBox game
//       CrossWordBox.playCrossWordBox(wordList, hints);

//       // Assertion to verify the outcome
//       if (wordList.contains("PYTHON")) {
//         System.out.println("Test passed: Player chose to skip the game.");
//       } else {
//         throw new AssertionError("Test failed: Expected player to skip.");
//       }
//     } catch (Exception e) {
//       throw new AssertionError("Exception occurred during skip functionality test: " + e.getMessage());
//     }
//   }
// }


// import java.io.ByteArrayInputStream;
// import java.util.*;
// import java.util.concurrent.ConcurrentHashMap;
// import java.util.concurrent.CopyOnWriteArrayList;

// //exit and replay
// public class Main {

//   public static void main(String[] args) {
//     try {
//       List<String> wordList = Arrays.asList("JAVA");
//       Map<String, String> hints = new ConcurrentHashMap<>();
//       hints.put("JAVA", "A programming language");

//       // user input (user enter 4 )
//       System.setIn(new ByteArrayInputStream("4\n".getBytes()));

//       // invoke the CrossWordBox game
//       CrossWordBox.playCrossWordBox(wordList, hints);

//       // Assertion to verify the outcome
//       if (wordList.contains("JAVA")) {
//         System.out.println("Test passed: Player lost the game after 4 enter.");
//       } else {
//         throw new AssertionError("Test failed: Expected player to lose.");
//       }
//     } catch (Exception e) {
//       throw new AssertionError("Exception occurred during wrong guess limit test: " + e.getMessage());
//     }
//   }
// }



// import java.io.ByteArrayInputStream;
// import java.util.*;
// import java.util.concurrent.ConcurrentHashMap;
// import java.util.concurrent.CopyOnWriteArrayList;

// // thread based concurrent access
// public class Main {

//   public static void main(String[] args) {
//     try {
//       CrossWordBox.userDatabase.put("testuser", "securePassword");
//       // define a task to simulate concurrent login attempts
//       Runnable loginTask = () -> {
//         // Create a custom ByteArrayInputStream for each thread
//         System.setIn(new ByteArrayInputStream("testuser\nsecurePassword\n".getBytes()));

//         // login and check if login is successful for each thread
//         boolean loggedIn = CrossWordBox.login();
//         if (!loggedIn) {
//           throw new AssertionError("Concurrent login failed for a valid user");
//         }

//         // after login, check if the user is logged in for the current thread (individual check)
//         if (!CrossWordBox.isLoggedIn.get()) {
//           throw new AssertionError("Login state not properly set in thread: " + Thread.currentThread().getName());
//         }
//       };

//       // create and start multiple threads for login attempts
//       Thread thread1 = new Thread(loginTask, "LoginThread1");
//       Thread thread2 = new Thread(loginTask, "LoginThread2");
//       Thread thread3 = new Thread(loginTask, "LoginThread3");

//       thread1.start();
//       thread2.start();
//       thread3.start();

//       // wait for all threads to finish
//       thread1.join();
//       thread2.join();
//       thread3.join();

//       // If all threads pass, the test is successful
//       System.out.println("All login threads completed successfully!");
//     } catch (Exception e) {
//       throw new AssertionError("Exception occurred during concurrent login test: " + e.getMessage());
//     }
//   }
// }


// import java.io.ByteArrayInputStream;
// import java.util.*;
// import java.util.concurrent.ConcurrentHashMap;
// import java.util.concurrent.CopyOnWriteArrayList;

// //blank hint handle
// public class Main {

//   public static void main(String[] args) {
//     try {
//       // Prepare test data
//       List<String> wordList = Arrays.asList("JAVA");
//       Map<String, String> hints = new ConcurrentHashMap<>();
//       hints.put("JAVA", ""); // no hint provided for JAVA

//       // user input
//       System.setIn(new ByteArrayInputStream("4\n".getBytes()));

//       // invoke the CrossWordBox game logic
//       String wordToTest = "JAVA";
//       try {
//         String hint = CrossWordBox.getHint(hints, wordToTest);

//         // validate the result
//         if (!"No hints available for this word.".equals(hint)) {
//           throw new RuntimeException("Test failed: Expected 'No hints available for this word.', but got: " + hint);
//         }

//         // If no exception was thrown by getHint, the test fails
//         throw new RuntimeException("Test failed: Expected RuntimeException but none was thrown.");
//       } catch (RuntimeException e) {
//         if (!"No hints available for this word.".equals(e.getMessage())) {
//           throw new RuntimeException("Test failed: Unexpected RuntimeException message: " + e.getMessage());
//         }
//         System.out.println("Test passed: RuntimeException was thrown with the correct message.");
//       }
//     } catch (Exception e) {
//       // test fails if any other exception is thrown
//       throw new RuntimeException("Test failed: Unexpected exception occurred: " + e.getMessage(), e);
//     }
//   }
// }



// import java.io.ByteArrayInputStream;
// import java.util.*;
// import java.util.concurrent.ConcurrentHashMap;

// //invalid i/p character special case
// public class Main {

//   public static void main(String[] args) {
//     try {
//       List<String> wordList = Arrays.asList("JAVA");
//       Map<String, String> hints = new ConcurrentHashMap<>();
//       hints.put("JAVA", "A programming language");

//       // enter several invalid inputs followed by a valid input for the test
//       String simulatedInput = "9\n@\nJ\n8\nAA\n#\nSKIP"; // invalid number, special char, valid letter
//       System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));

//       // play CrossWordBox game
//       CrossWordBox.playCrossWordBox(wordList, hints);

//       // If the code reaches this point, it means the exception was not thrown.
//       // Hence, we fail the test
//       assert false : "Test failed: Invalid input handling during guessing should throw an exception.";
//     } catch (IllegalArgumentException e) {
//       // test passed if exception was thrown for invalid input
//       System.out.println("Test passed: Invalid input correctly thrown exception.");
//     } catch (Exception e) {
//       throw new AssertionError("Exception occurred during invalid input test: " + e.getMessage());
//     }
//   }
// }



