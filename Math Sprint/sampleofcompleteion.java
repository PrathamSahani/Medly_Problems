import java.util.*;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicInteger;

public class MathSprintGame {

    public static Scanner scanner = new Scanner(System.in);
    public static AtomicInteger player1Score = new AtomicInteger(0);
    public static AtomicInteger player2Score = new AtomicInteger(0);

    public static synchronized void incrementPlayerScore(String player, int score) {
        // Need to be implemented
    }

    public static void main(String[] args) {
        while (true) {
            System.out.println("Welcome to Math Sprint!");
            System.out.println("1. Play (Single Player)");
            System.out.println("2. Two Player");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");

            try {
                int choice = Integer.parseInt(scanner.nextLine().trim());

                switch (choice) {
                    case 1 -> startSinglePlayerGame();
                    case 2 -> startTwoPlayerGame();
                    case 3 -> {
                        System.out.println("Exiting the game. Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid choice. Please try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number between 1 and 3.");
            }
        }
    }

    public static synchronized void startSinglePlayerGame() {
        player1Score.set(0);
        System.out.println("\nSingle Player Mode:");
        customizeAndPlayGame(1);
    }

    public static synchronized void startTwoPlayerGame() {
        player1Score.set(0);
        player2Score.set(0);
        System.out.println("\nTwo Player Mode:");
        customizeAndPlayGame(2);
    }


public static void customizeAndPlayGame(int mode) {
   // Need to be implemented
}

public static void singlePlayerGame(int numQuestions, int numberRange, List<String> operators, int level) {
     // Need to be implemented
}

public static void twoPlayerGame(int numQuestions, int numberRange, List<String> operators, int level) {
      // Need to be implemented
}

public static boolean askQuestion(String player, int level, int numberRange, List<String> operators) {
   // Need to be implemented
}

public static String generateProblem(int level, int numberRange, List<String> operators) {
   // Need to be implemented
}

public static synchronized int evaluateProblem(String problem) {
     // Need to be implemented
}

public static int applyOperator(char operator, int b, int a) {
    return switch (operator) {
        case '+' -> a + b;
        case '-' -> a - b;
        case '*' -> a * b;
        case '/' -> {
            if (b == 0) throw new ArithmeticException("Division by zero");
            yield a / b;
        }
        default -> 0;
    };
}

public static int precedence(char operator) {
    return switch (operator) {
        case '+', '-' -> 1;
        case '*', '/' -> 2;
        default -> -1;
    };
}
    

    public static void displaySinglePlayerResults(int correct, int incorrect, int score, int difficultyLevel) {
      // Need to be implemented
    }

    public static void displayTwoPlayerResults(int p1Correct, int p1Incorrect, int p2Correct, int p2Incorrect) {
      // Need to be implemented
    }
}
