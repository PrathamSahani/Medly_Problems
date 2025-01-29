import java.util.*;

public class CrossWordBox {

  // cordwordbox desing 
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

  // stages display 
  public static String displayCrossWordBox(int tries) {
    return stages[tries];
  }

  public static String getWord(List<String> wordList) {
    Random rand = new Random();
    return wordList.get(rand.nextInt(wordList.size())).toUpperCase();
  }

  public static String getHint(Map<String, String> hints, String word) {
    String hint = hints.get(word);
    if (hint == null || hint.isEmpty()) {
      return "No hints available for this word.";
    }
    return hint;
  }

  public static Map<String, String> userDatabase = new HashMap<>();
  public static boolean isLoggedIn = false;

  // register user
  public static void register() {
    Scanner scanner = new Scanner(System.in);
    System.out.println("Register to create magic words and hints.");
    System.out.print("Username: ");
    String username = scanner.nextLine();
    if (userDatabase.containsKey(username)) {
      System.out.println("Username already exists. Try logging in.");
      return;
    }
    System.out.print("Password: ");
    String password = scanner.nextLine();
    userDatabase.put(username, password);
    System.out.println("Registration successful! You can now log in.");
  }

  //login user
  public static boolean login() {
    Scanner scanner = new Scanner(System.in);
    System.out.println("Login to create magic words and hints.");
    System.out.print("Username: ");
    String username = scanner.nextLine();
    System.out.print("Password: ");
    String password = scanner.nextLine();
    if (userDatabase.containsKey(username) && userDatabase.get(username).equals(password)) {
      System.out.println("Login successful!");
      isLoggedIn = true;
      return true;
    } else {
      System.out.println("Invalid credentials. Please try again.");
      return false;
    }
  }

  //logout user
  public static void logout() {
    System.out.println("Logging out...");
    isLoggedIn = false;
  }

  //add hint
  public static void addWordAndHint(List<String> wordList, Map<String, String> hints) {
    if (!isLoggedIn) {
      System.out.println("You must be logged in to add words and hints.");
      return;
    }
    Scanner scanner = new Scanner(System.in);
    System.out.print("Enter the word to add: ");
    String word = scanner.nextLine().toUpperCase();
    System.out.print("Enter a hint for the word '" + word + "': ");
    String hint = scanner.nextLine();
    wordList.add(word);
    hints.put(word, hint);
    System.out.println("Word '" + word + "' with hint '" + hint + "' added successfully!");
  }

  //play crosswordbox
  public static void playCrossWordBox(List<String> wordList, Map<String, String> hints) {
    Scanner scanner = new Scanner(System.in);
    System.out.println("Welcome to CrossWordBox!");
    String word = getWord(wordList);
    String hint = getHint(hints, word);
    StringBuilder wordCompletion = new StringBuilder("_".repeat(word.length()));
    boolean guessed = false;
    List<Character> guessedLetters = new ArrayList<>();
    List<String> guessedWords = new ArrayList<>();
    int tries = 6;

    System.out.println("Hint: " + hint);
    System.out.println(displayCrossWordBox(tries));
    System.out.println(wordCompletion);
    System.out.println();

    while (!guessed && tries > 0) {
      System.out.print("Please guess a letter or word: ");
      String guess = scanner.nextLine().toUpperCase();

      if (guess.length() == 1 && Character.isAlphabetic(guess.charAt(0))) {
        if (guessedLetters.contains(guess.charAt(0))) {
          System.out.println("You already guessed the letter " + guess + ".");
        } else if (!word.contains(guess)) {
          System.out.println(guess + " is not in the word.");
          tries--;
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
      } else if (guess.length() == word.length() && guess.matches("[A-Z]+")) {
        if (guessedWords.contains(guess)) {
          System.out.println("You already guessed the word " + guess + ".");
        } else if (!guess.equals(word)) {
          System.out.println(guess + " is not the word.");
          tries--;
          guessedWords.add(guess);
        } else {
          guessed = true;
          wordCompletion = new StringBuilder(word);
        }
      } else {
        System.out.println("Invalid input. Please try again.");
      }

      System.out.println(displayCrossWordBox(tries));
      System.out.println(wordCompletion);
      System.out.println();
    }

    if (guessed) {
      System.out.println("Congratulations, you guessed the word! You win!");
    } else {
      System.out.println("Sorry, you ran out of tries. The word was " + word + ". Better luck next time!");
    }
  }

  //main menu
  public static void main(String[] args) {
    Scanner scanner = new Scanner(System.in);
    List<String> wordList = new ArrayList<>(Arrays.asList("python", "CrossWordBox", "programming", "challenge", "developer", "terminal"));
    Map<String, String> hints = new HashMap<>();

    //default hints
    hints.put("PYTHON", "A popular programming language often used for web development and data science.");
    hints.put("CrossWordBox", "A word-guessing game where players try to guess letters in a word before they run out of attempts.");
    hints.put("PROGRAMMING", "The process of creating software by writing code in different languages.");
    hints.put("CHALLENGE", "A task that requires great effort and determination to overcome.");
    hints.put("DEVELOPER", "A person who writes code to create software applications.");
    hints.put("TERMINAL", "A command-line interface used to interact with a computer's operating system.");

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
            while (isLoggedIn) {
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
