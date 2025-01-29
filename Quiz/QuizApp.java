import java.util.*;

// QuizApp class
class QuizApp {

  public static Scanner scanner = new Scanner(System.in);
  public static List<Question> questions = new ArrayList<>();
  public static Map<String, User> users = new HashMap<>();
  public static User loggedInUser = null;

  // main class
  public static void main(String[] args) {
    addDefaultQuestions();
    while (true) {
      System.out.println("\n=== Quiz Application ===");
      System.out.println("1. Play Quiz");
      System.out.println("2. Create Quiz");
      System.out.println("3. Register");
      System.out.println("4. Login");
      System.out.println("5. Exit");
      System.out.print("Choose an option: ");
      int choice = scanner.nextInt();
      scanner.nextLine();

      switch (choice) {
        case 1 -> playQuiz();
        case 2 -> createQuiz();
        case 3 -> registerUser();
        case 4 -> loginUser();
        case 5 -> {
          System.out.println("Exiting the application. Goodbye!");
          return;
        }
        default -> System.out.println("Invalid choice. Try again.");
      }
    }
  }

  // created default quizes
  public static void addDefaultQuestions() {
    questions.add(new Question("What is the capital of France?", "Paris", "London", "Berlin", "Rome", 1));
    questions.add(new Question("What is 2 + 2?", "3", "4", "5", "6", 2));
    questions.add(new Question("Which planet is known as the Red Planet?", "Earth", "Mars", "Venus", "Jupiter", 2));
    questions.add(new Question("Who wrote 'Hamlet'?", "Shakespeare", "Dickens", "Austen", "Hemingway", 1));
    questions.add(new Question("What is the boiling point of water?", "90°C", "100°C", "110°C", "120°C", 2));
  }

  // playquiz method
  public static void playQuiz() {
    System.out.println("\n=== Play Quiz ===");
    int score = 0;
    long startTime = System.currentTimeMillis();

    for (Question question : questions) {
      long currentTime = System.currentTimeMillis();
      if ((currentTime - startTime) / 1000 >= 30) {
        System.out.println("\nTime's up! The quiz has ended.");
        break;
      }

      // questions option..
      System.out.println(question.getQuestion());
      System.out.println("1. " + question.getOption1());
      System.out.println("2. " + question.getOption2());
      System.out.println("3. " + question.getOption3());
      System.out.println("4. " + question.getOption4());
      System.out.print("Your answer: ");
      int answer = scanner.nextInt();
      scanner.nextLine();

      if (answer == question.getCorrectOption()) {
        score += 5;
      }
    }

    System.out.println("You scored: " + score + " points.");
    displayResult(score, questions.size());
  }

  //displying result
  public static void displayResult(int score, int totalQuestions) {
    int maxScore = totalQuestions * 5;
    if (score == maxScore) {
      System.out.println("Result: Excellent!");
    } else if (score >= (maxScore / 2)) {
      System.out.println("Result: Good.");
    } else {
      System.out.println("Result: Fail. Try again!");
    }
  }

  // creating quiz
  public static void createQuiz() {
    if (loggedInUser == null) {
      System.out.println("Please login to create a quiz.");
      return;
    }

    System.out.println("\n=== Create Quiz ===");
    System.out.print("Enter the question: ");
    String questionText = scanner.nextLine();
    System.out.print("Enter option 1: ");
    String option1 = scanner.nextLine();
    System.out.print("Enter option 2: ");
    String option2 = scanner.nextLine();
    System.out.print("Enter option 3: ");
    String option3 = scanner.nextLine();
    System.out.print("Enter option 4: ");
    String option4 = scanner.nextLine();
    System.out.print("Enter the correct option (1-4): ");
    int correctOption = scanner.nextInt();
    scanner.nextLine();

    questions.add(new Question(questionText, option1, option2, option3, option4, correctOption));
    System.out.println("Question added successfully!");
  }

  //register user
  public static void registerUser() {
    System.out.println("\n=== Register ===");
    System.out.print("Enter username: ");
    String username = scanner.nextLine();
    System.out.print("Enter email: ");
    String email = scanner.nextLine();
    System.out.print("Enter password: ");
    String password = scanner.nextLine();
    System.out.print("Confirm password: ");
    String confirmPassword = scanner.nextLine();

    if (!password.equals(confirmPassword)) {
      System.out.println("Passwords do not match. Try again.");
      return;
    }

    users.put(email, new User(username, email, password));
    System.out.println("Registration successful!");
  }

  //login user
  public static void loginUser() {
    System.out.println("\n=== Login ===");
    System.out.print("Enter email: ");
    String email = scanner.nextLine();
    System.out.print("Enter password: ");
    String password = scanner.nextLine();

    User user = users.get(email);
    if (user == null || !user.getPassword().equals(password)) {
      System.out.println("Invalid email or password. Try again.");
      return;
    }

    loggedInUser = user;
    System.out.println("Login successful! Welcome, " + loggedInUser.getUsername());
  }
}

//question class
class Question {

  public String question;
  public String option1, option2, option3, option4;
  public int correctOption;

  public Question(String question, String option1, String option2, String option3, String option4, int correctOption) {
    this.question = question;
    this.option1 = option1;
    this.option2 = option2;
    this.option3 = option3;
    this.option4 = option4;
    this.correctOption = correctOption;
  }

  public String getQuestion() {
    return question;
  }

  public String getOption1() {
    return option1;
  }

  public String getOption2() {
    return option2;
  }

  public String getOption3() {
    return option3;
  }

  public String getOption4() {
    return option4;
  }

  public int getCorrectOption() {
    return correctOption;
  }
}

// users class
class User {

  public String username;
  public String email;
  public String password;

  public User(String username, String email, String password) {
    this.username = username;
    this.email = email;
    this.password = password;
  }

  public String getUsername() {
    return username;
  }

  public String getPassword() {
    return password;
  }

  public String getEmail() {
    return email;
  }
}
