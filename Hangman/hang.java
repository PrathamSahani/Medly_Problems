import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class CrossWordBox {

  // array shows the cordwordbox stages for each wrong attempt
  public static String[] stages = {
    """
    +---+---+---+
    | X | X | X |
    +---+---+---+
    | X | X | X |
    +---+---+---+
    GAME OVER!
    """,
    """
    +---+---+---+
    | X | X | X |
    +---+---+---+
    | X | X |   |
    +---+---+---+
    """,
    """
    +---+---+---+
    | X | X | X |
    +---+---+---+
    | X |   |   |
    +---+---+---+
    """,
    """
    +---+---+---+
    | X | X | X |
    +---+---+---+
    |   |   |   |
    +---+---+---+
    """,
    """
    +---+---+---+
    | X | X |   |
    +---+---+---+
    |   |   |   |
    +---+---+---+
    """,
    """
    +---+---+---+
    | X |   |   |
    +---+---+---+
    |   |   |   |
    +---+---+---+
    """,
    """
    +---+---+---+
    |   |   |   |
    +---+---+---+
    |   |   |   |
    +---+---+---+
    "START GAME!"
    """,
   
  };

  // cordwordbox design corresponding to the remaining tries
  public static String displayCrossWordBox(int tries) {
    return stages[6-tries];
  }

  //  random word from the given word list
  public static String getWord(List<String> wordList) {
    Random rand = new Random();
    return wordList.get(rand.nextInt(wordList.size())).toUpperCase();
  }

  // hint for the selected word
  public static String getHint(Map<String, String> hints, String word) {
    String hint = hints.get(word);
    if (hint == null || hint.isEmpty()) {
      throw new RuntimeException("No hints available for this word.");
    }
    return hint;
  }

  // user database with usernames and passwords
  // concurretnHashMap for userDatabase
  public static Map<String, String> userDatabase = new ConcurrentHashMap<>();

  // Thread-safe boolean for isLoggedIn
  public static ThreadLocal<Boolean> isLoggedIn = ThreadLocal.withInitial(() -> false);

  public static void register() {
    Scanner scanner = new Scanner(System.in);
    System.out.println("Register to create magic words and hints.");
    System.out.print("Username: ");
    String username = scanner.nextLine();

    // check if the username already exists
      if (userDatabase.containsKey(username)) {
        throw new IllegalArgumentException("Username already exists. Try logging in.");
      }
  

    System.out.print("Password: ");
    String password = scanner.nextLine();

    // validation for username and password length
      if (username.length() < 3 || password.length() < 8) {
        throw new IllegalArgumentException("Username must be at least 3 characters long, and password at least 8 characters.");
      }
   

    userDatabase.put(username, password);
    System.out.println("Registration successful! You can now log in.");
  }

  public static boolean login() {
    Scanner scanner = new Scanner(System.in);
    System.out.println("Login to create magic words and hints.");
    System.out.print("Username: ");
    String username = scanner.nextLine();
    System.out.print("Password: ");
    String password = scanner.nextLine();

    // verify credentials
    if (userDatabase.containsKey(username) && userDatabase.get(username).equals(password)) {
      System.out.println("Login successful!");
      isLoggedIn.set(true);
      return true;
    } else {
      System.out.println("Invalid credentials. Please try again.");
      return false;
    }
  }

  public static void logout() {
    System.out.println("Logging out...");
    isLoggedIn.set(false);
  }

  // adds a new word and its corresponding hint to the word list/hints map
  public static synchronized void addWordAndHint(List<String> wordList, Map<String, String> hints) {
    if (!isLoggedIn.get()) {
      System.out.println("You must be logged in to add words and hints.");
      return;
    }

    Scanner scanner = new Scanner(System.in);
    System.out.print("Enter the word to add: ");
    String word = scanner.nextLine().toUpperCase();

    
      if (word.isEmpty()) {
        throw new IllegalArgumentException("Word cannot be empty.");
      }
      if (hints.containsKey(word)) {
        throw new IllegalArgumentException("Word already exists.");
      }

    System.out.print("Enter a hint for the word '" + word + "': ");
    String hint = scanner.nextLine();

      if (hint.isEmpty()) {
        throw new IllegalArgumentException("Hint cannot be empty.");
      }

    wordList.add(word);
    hints.put(word, hint);
    System.out.println("Word '" + word + "' with hint '" + hint + "' added successfully!");
  }

  // play cordwordbox
  public static void playCrossWordBox(List<String> wordList, Map<String, String> hints) {
    Scanner scanner = new Scanner(System.in);
    System.out.println("Welcome to CrossWordBox!");

    String word = getWord(wordList);
    String hint = getHint(hints, word);
    StringBuilder wordCompletion = new StringBuilder("_".repeat(word.length()));

    boolean guessed = false;
    List<Character> guessedLetters = new ArrayList<>();
    List<String> guessedWords = new ArrayList<>();
    int tries = 6; // number of attempts allowed

    System.out.println("Hint: " + hint);
    System.out.println(displayCrossWordBox(tries));
    System.out.println(wordCompletion);

    while (!guessed && tries > 0) {
      System.out.print("Please guess a letter or word (or type 'SKIP' to skip): ");
      String guess = scanner.nextLine().toUpperCase();

      if (guess.equals("4")) {
        System.out.println("Exiting to the main menu...");
        return;
      }

      if (guess.equals("SKIP")) {
        System.out.println("Skipping to the next word.");
        return;
      }

      // handle single letter guesses
      if (guess.length() == 1 && Character.isAlphabetic(guess.charAt(0))) {
        if (guessedLetters.contains(guess.charAt(0))) {
          System.out.println("You already guessed the letter " + guess + ".");
        } else if (!word.contains(guess)) {
          System.out.println(guess + " is not in the word.");
          tries--; // deducts a try for a wrong guess
          guessedLetters.add(guess.charAt(0));
        } else {
          System.out.println("Good job! " + guess + " is in the word.");
          guessedLetters.add(guess.charAt(0));
          for (int i = 0; i < word.length(); i++) {
            if (word.charAt(i) == guess.charAt(0)) {
              wordCompletion.setCharAt(i, guess.charAt(0));
            }
          }
          if (!wordCompletion.toString().contains("_")) {
            guessed = true;
          }
        }
      }
      // handle full word guesses
      else if (guess.length() == word.length() && guess.matches("[A-Z]+")) {
        if (guessedWords.contains(guess)) {
          System.out.println("You already guessed the word " + guess + ".");
        } else if (!guess.equals(word)) {
          System.out.println(guess + " is not the word.");
          tries--; // deducts a try for a wrong word guess
          guessedWords.add(guess);
        } else {
          guessed = true;
          wordCompletion = new StringBuilder(word);
        }
      } else {
        System.out.println("Invalid input. Please enter only letters.");
      }

      System.out.println(displayCrossWordBox(tries));
      System.out.println(wordCompletion);
    }

    if (guessed) {
      System.out.println("Congratulations, you guessed the word! You win!");
    } else {
      System.out.println("Out of attempts! Moving to the next word."); // Error message when tries reach 0
      System.out.println("The word was " + word + ". Better luck next time!");
    }
  }

  public static void main(String[] args) {
    Scanner scanner = new Scanner(System.in);
    List<String> wordList = new CopyOnWriteArrayList<>(
      Arrays.asList("PYTHON", "CrossWordBox", "PROGRAMMING", "CHALLENGE", "DEVELOPER", "TERMINAL")
    );
    Map<String, String> hints = new ConcurrentHashMap<>();

    hints.put("PYTHON", "A popular programming language.");
    hints.put("CROSSWORDBOX", "A word-guessing game.");
    hints.put("PROGRAMMING", "The process of creating software.");
    hints.put("CHALLENGE", "A task requiring effort.");
    hints.put("DEVELOPER", "A person who writes code.");
    hints.put("TERMINAL", "A command-line interface.");

    while (true) {
      System.out.println("\nWelcome to CrossWordBox!");
      System.out.println("1. Play Game");
      System.out.println("2. Register");
      System.out.println("3. Login");
      System.out.println("4. Exit");
      System.out.print("Enter your choice: ");
      String choice = scanner.nextLine();

      switch (choice) {
        case "1":
          playCrossWordBox(wordList, hints);
          break;
        case "2":
          register();
          break;
        case "3":
          if (login()) {
            while (isLoggedIn.get()) {
              System.out.println("\n1. Add New Word and Hint");
              System.out.println("2. Play CrossWordBox");
              System.out.println("3. Logout");
              System.out.print("Choose an action: ");
              String action = scanner.nextLine();

              switch (action) {
                case "1":
                  addWordAndHint(wordList, hints);
                  break;
                case "2":
                  playCrossWordBox(wordList, hints);
                  break;
                case "3":
                  logout();
                  break;
                default:
                  System.out.println("Invalid choice. Please try again.");
              }
            }
          }
          break;
        case "4":
          System.out.println("Exiting. Goodbye!");
          return;
        default:
          System.out.println("Invalid choice. Please try again.");
      }
    }
  }
}
