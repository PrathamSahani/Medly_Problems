import java.util.*;

public class MathSprintGame {

    static Scanner scanner = new Scanner(System.in);
    static int player1Score = 0;
    static int player2Score = 0;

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

    public static void startSinglePlayerGame() {
        player1Score = 0;
        System.out.println("\nSingle Player Mode:");
        customizeAndPlayGame(1);
    }

    public static void startTwoPlayerGame() {
        player1Score = 0;
        player2Score = 0;
        System.out.println("\nTwo Player Mode:");
        customizeAndPlayGame(2);
    }

public static void customizeAndPlayGame(int mode) {
    System.out.println("\nCustomize Your Game Settings:");

    int numQuestions = 0;
    while (true) {
        try {
            System.out.print("Enter the number of questions: ");
            numQuestions = Integer.parseInt(scanner.nextLine().trim());
            if (numQuestions < 1 || numQuestions > 100) {
                throw new IllegalArgumentException("Number of questions must be in the range (1-100).");
            }
            break; // Exit the loop if input is valid
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a valid integer.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
    

    int numberRange = 0;
    while (true) {
        try {
            System.out.print("Enter the number range (e.g., 10 for numbers 1-10): ");
            numberRange = Integer.parseInt(scanner.nextLine().trim());
            if (numberRange <= 0) throw new IllegalArgumentException("Number range must be a positive integer.");
            break;
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a valid integer.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    List<String> operators = new ArrayList<>();
    while (true) {
        try {
            System.out.println("Select operators to include (e.g., + - * /): ");
            System.out.println("Enter operators separated by space (e.g., + - *): ");
            
            String[] operatorsInput = scanner.nextLine().trim().split(" ");

            for (String op : operatorsInput) {
                if (!op.matches("[+\\-*/]")) {throw new IllegalArgumentException("Invalid operator: " + op);}
                operators.add(op);
            }
            if (operators.isEmpty()) {throw new IllegalArgumentException("At least one operator must be selected.");}
            break;
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    int level = 0;
    while (true) {
        try {
            System.out.println("\nSelect Difficulty Level:");
            System.out.println("1. Easy (2 marks, 10 seconds)");
            System.out.println("2. Medium (4 marks, 20 seconds)");
            System.out.println("3. Hard (4 marks, 30 seconds)");
            System.out.print("Enter your choice: ");
            level = Integer.parseInt(scanner.nextLine().trim());
            if (level < 1 || level > 3) throw new IllegalArgumentException("Invalid choice. Please select a valid difficulty level (1-3).");
            break;
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a valid integer.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    if (mode == 1) {
        singlePlayerGame(numQuestions, numberRange, operators, level);
    } else if (mode == 2) {
        twoPlayerGame(numQuestions, numberRange, operators, level);
    }
}

    public static void singlePlayerGame(int numQuestions, int numberRange, List<String> operators, int level) {
        int correctAnswers = 0;
        int incorrectAnswers = 0;

        for (int i = 1; i <= numQuestions; i++) {
            System.out.println("\nQuestion " + i + ":");
            boolean isCorrect = askQuestion("Single Player", level, numberRange, operators);
            if (isCorrect) {
                correctAnswers++;
            } else {
                incorrectAnswers++;
            }
        }

        displaySinglePlayerResults(correctAnswers, incorrectAnswers, player1Score, level);
    }

    public static void twoPlayerGame(int numQuestions, int numberRange, List<String> operators, int level) {
        int player1Correct = 0, player1Incorrect = 0;
        int player2Correct = 0, player2Incorrect = 0;

        for (int i = 1; i <= numQuestions; i++) {
            System.out.println("\nRound " + i + ":");

            System.out.println("Player 1's Turn:");
            if (askQuestion("Player 1", level, numberRange, operators)) {
                player1Correct++;
            } else {
                player1Incorrect++;
            }

            System.out.println("Player 2's Turn:");
            if (askQuestion("Player 2", level, numberRange, operators)) {
                player2Correct++;
            } else {
                player2Incorrect++;
            }
        }

        displayTwoPlayerResults(player1Correct, player1Incorrect, player2Correct, player2Incorrect);
    }

    public static boolean askQuestion(String player, int level, int numberRange, List<String> operators) {
        String problem = generateProblem(level, numberRange, operators);
        int correctAnswer = evaluateProblem(problem);
        int maxMarks = (level == 1) ? 2 : 4;
        int attempts = 0;
        boolean isCorrect = false;

        System.out.printf("Solve: %s = ?%n", problem);
        long startTime = System.nanoTime();

        while (attempts < 2) {
            long elapsedTime = (System.nanoTime() - startTime) / 1_000_000_000;
            if (elapsedTime > (level == 1 ? 10 : level == 2 ? 20 : 30)) {
                System.out.println("Time's up! Moving to the next question.");
                break;
            }

            System.out.print("Your Answer: ");
            try {
                int userAnswer = Integer.parseInt(scanner.nextLine().trim());
                if (userAnswer == correctAnswer) {
                    int earnedMarks = attempts == 0 ? maxMarks : maxMarks / 2;
                    System.out.println("Correct! You earned " + earnedMarks + " marks.");

                    if (player.equals("Player 1") || player.equals("Single Player")) {
                        player1Score += earnedMarks;
                    } else {
                        player2Score += earnedMarks;
                    }

                    isCorrect = true;
                    break;
                } else {
                    System.out.println("Wrong answer. Try again.");
                    attempts++;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter an integer.");
            }
        }

        return isCorrect;
    }

    public static String generateProblem(int level, int numberRange, List<String> operators) {
        Random random = new Random();
        int numOperators = level == 1 ? 1 : level == 2 ? 2 : 3; // Easy: 1, Medium: 2, Hard: 3
        StringBuilder problem = new StringBuilder();

        int numTerms = numOperators + 1; // Total terms = operators + 1
        for (int i = 0; i < numTerms; i++) {
            problem.append(random.nextInt(numberRange) + 1); // Append a number in the given range
            if (i < numOperators) {
                problem.append(" ").append(operators.get(random.nextInt(operators.size()))).append(" ");
            }
        }
        return problem.toString();
    }

    public static int evaluateProblem(String problem) {
        try {
            Stack<Integer> numbers = new Stack<>();
            Stack<Character> operators = new Stack<>();
            char[] tokens = problem.toCharArray();

            for (int i = 0; i < tokens.length; i++) {
                if (tokens[i] == ' ') continue;

                if (Character.isDigit(tokens[i])) {
                    int num = 0;
                    while (i < tokens.length && Character.isDigit(tokens[i])) {
                        num = num * 10 + (tokens[i] - '0');
                        i++;
                    }
                    i--;
                    numbers.push(num);
                } else if ("+-*/".indexOf(tokens[i]) != -1) {
                    while (!operators.isEmpty() && precedence(operators.peek()) >= precedence(tokens[i])) {
                        numbers.push(applyOperator(operators.pop(), numbers.pop(), numbers.pop()));
                    }
                    operators.push(tokens[i]);
                }
            }

            while (!operators.isEmpty()) {
                numbers.push(applyOperator(operators.pop(), numbers.pop(), numbers.pop()));
            }

            return numbers.pop();
        } catch (ArithmeticException e) {
            System.out.println("Arithmetic error in problem: " + problem);
        } catch (EmptyStackException e) {
            System.out.println("Malformed problem: " + problem);
        }
        return 0;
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
        System.out.println("\nGame Over!");
        System.out.println("Correct Answers: " + correct);
        System.out.println("Incorrect Answers: " + incorrect);
        System.out.println("Your Score: " + score);

        int maxMarksPerQuestion = (difficultyLevel == 1) ? 2 : 4; // Easy: 2, Medium/Hard: 4
        int maxScore = (correct + incorrect) * maxMarksPerQuestion;

        if (score < maxScore / 2) {
            System.out.println("Performance: Fail");
        } else if (score == maxScore / 2) {
            System.out.println("Performance: Good");
        } else if (score > maxScore / 2 && score < maxScore) {
            System.out.println("Performance: Nice");
        } else if (score == maxScore) {
            System.out.println("Performance: Hooray! Great, you did it!");
        }
    }

    public static void displayTwoPlayerResults(int p1Correct, int p1Incorrect, int p2Correct, int p2Incorrect) {
        System.out.println("\nGame Over!");
        System.out.println("Player 1: Correct Answers = " + p1Correct + ", Incorrect Answers = " + p1Incorrect + ", Score = " + player1Score);
        System.out.println("Player 2: Correct Answers = " + p2Correct + ", Incorrect Answers = " + p2Incorrect + ", Score = " + player2Score);

        if (player1Score > player2Score) {
            System.out.println("Player 1 wins!");
        } else if (player2Score > player1Score) {
            System.out.println("Player 2 wins!");
        } else {
            System.out.println("It's a tie!");
        }
    }
}
