#include <chrono>
#include <cstdlib>
#include <ctime>
#include <iostream>
#include <iterator>
#include <limits>
#include <sstream>
#include <stack>
#include <string>
#include <vector>

using namespace std;

// global variables to store player scores
int player1Score = 0;
int player2Score = 0;

// function declarations
int precedence(char op);
int applyOperator(char op, int b, int a);
string generateProblem(int level, int numberRange, vector<string> &operators);
int evaluateProblem(const string &problem);
void displaySinglePlayerResults(int correct, int incorrect, int score,
                                int difficultyLevel);
void displayTwoPlayerResults(int p1Correct, int p1Incorrect, int p2Correct,
                             int p2Incorrect);
bool askQuestion(string player, int level, int numberRange,
                 vector<string> &operators);
void singlePlayerGame(int numQuestions, int numberRange,
                      vector<string> &operators, int level);
void twoPlayerGame(int numQuestions, int numberRange, vector<string> &operators,
                   int level);
void customizeAndPlayGame(int mode);

bool isValidOperator(const string &op);
void resetScores();

// main function for starting the app
int startApp() {
  srand(time(0)); // seed for random number generation

  while (true) {
    cout << "Welcome to Math Sprint!" << endl;
    cout << "1. Play (Single Player)" << endl;
    cout << "2. Two Player" << endl;
    cout << "3. Exit" << endl;
    cout << "Enter your choice: ";
    int choice;
    cin >> choice;

    if (choice == 1) {
      customizeAndPlayGame(1); // start single-player game
    } else if (choice == 2) {
      customizeAndPlayGame(2); // start two-player game
    } else if (choice == 3) {
      cout << "Exiting the game. Goodbye!" << endl;
      break; // Exit the game
    } else {
      cout << "Invalid choice. Please try again." << endl;
    }
  }
  return 0;
}

// customize and start the game based on the mode (single or two-player)
void customizeAndPlayGame(int mode) {
  resetScores(); // reset scores for new game

   int numQuestions;
  do {
    cout << "\nEnter the number of questions (1-100): ";
            cout.flush(); 
    cin >> numQuestions;
    if (numQuestions < 1 || numQuestions > 100) {
      cout << "Please enter a valid number of questions between 1 and 100."<< endl;
    }
  } while (numQuestions < 1 || numQuestions > 100); // validate number of questions


  int numberRange;
  do {
    cout << "Enter the number range (positive number): ";
    cin >> numberRange;
    if (numberRange <= 0) {
      cout << "Number range must be greater than 0." << endl;
    }
  } while (numberRange <= 0); // validate number range

  cin.ignore(); // ignore leftover newline character from input
  vector<string> operators;
  while (operators.empty()) {
    cout << "Select operators to include (e.g., + - * /): ";
    string operatorsInput;
    getline(cin, operatorsInput); // operators i/p from user
    istringstream iss(operatorsInput);
    string op;
    while (iss >> op) {
      if (isValidOperator(op)) {
        operators.push_back(op);
      } 
    }
  }

  int level;
  do {
    cout << "\nSelect Difficulty Level:" << endl;
    cout << "1. Easy (2 marks, 10 seconds)" << endl;
    cout << "2. Medium (4 marks, 20 seconds)" << endl;
    cout << "3. Hard (4 marks, 30 seconds)" << endl;
    cout << "Enter your choice: ";
    cin >> level;
    if (level < 1 || level > 3) {
      cout << "Invalid difficulty level. Please select 1, 2, or 3." << endl;
    }
  } while (level < 1 || level > 3); // validate difficulty level

  if (mode == 1) {
    singlePlayerGame(numQuestions, numberRange, operators,
                     level); // single-player game
  } else if (mode == 2) {
    twoPlayerGame(numQuestions, numberRange, operators,
                  level); // two-player game
  }
}

// reset the scores of both players
void resetScores() {
  player1Score = 0;
  player2Score = 0;
}

bool isValidOperator(const string& op) {
    if (op == "+" || op == "-" || op == "*" || op == "/") {
        return true; // Valid operator
    }

    if (op.empty()) {
        std::cout << "You must enter at least one valid operator (+, -, *, /)." << std::endl; // Handle empty input
    } else {
        std::cout << "Invalid operator ignored." << std::endl; // Invalid operator case
    }
    
    return false; // Return false for invalid operator
}


// ask a question and check if the answer is correct
bool askQuestion(string player, int level, int numberRange,
                 vector<string> &operators) {
  string problem =
      generateProblem(level, numberRange, operators); // generate problem
  int correctAnswer = evaluateProblem(problem); // evaluate the correct answer
  int maxMarks = level == 1 ? 2 : 4;            // max marks based on level
  int attempts = 0;
  bool isCorrect = false;

  cout << "Solve: " << problem << " = ?" << endl;
  auto startTime = chrono::steady_clock::now(); // start timer

  // up to 2 attempts to answer the question
  while (attempts < 2) {
    cout << "Your Answer: ";
    int userAnswer;
    if (!(cin >> userAnswer)) { // check for invalid i/p
      cout << "Invalid input. Please enter an integer." << endl;
      cin.clear();
      cin.ignore(numeric_limits<streamsize>::max(), '\n');
      continue;
    }

    auto elapsed = chrono::duration_cast<chrono::seconds>(
                       chrono::steady_clock::now() - startTime)
                       .count();
    if (elapsed > (level == 1   ? 10
                   : level == 2 ? 20
                                : 30)) { // check if time's up
      cout << "Time's up! Moving to the next question." << endl;
      break;
    }

    // check if the user's answer is correct
    if (userAnswer == correctAnswer) {
      int earnedMarks =
          attempts == 0
              ? maxMarks
              : maxMarks / 2; // full marks for first attempt, half for second
      cout << "Correct! You earned " << earnedMarks << " marks." << endl;

      if (player == "Player 1" || player == "Single Player") {
        player1Score += earnedMarks; // update player 1 score
      } else {
        player2Score += earnedMarks; // update player 2 score
      }

      isCorrect = true;
      break;
    } else {
      cout << "Wrong answer. Try again." << endl;
      attempts++;
    }
  }

  return isCorrect;
}

// single player game
void singlePlayerGame(int numQuestions, int numberRange,
                      vector<string> &operators, int level) {
  int correctAnswers = 0;
  int incorrectAnswers = 0;

  for (int i = 1; i <= numQuestions; i++) {
    cout << "\nQuestion " << i << ":" << endl;
    bool isCorrect =
        askQuestion("Single Player", level, numberRange, operators);
    if (isCorrect) {
      correctAnswers++;
    } else {
      incorrectAnswers++;
    }
  }

  displaySinglePlayerResults(correctAnswers, incorrectAnswers, player1Score,
                             level); // Display results
}

// two player game
void twoPlayerGame(int numQuestions, int numberRange, vector<string> &operators,
                   int level) {
  int player1Correct = 0, player1Incorrect = 0;
  int player2Correct = 0, player2Incorrect = 0;

  for (int i = 1; i <= numQuestions; i++) {
    cout << "\nRound " << i << ":" << endl;

    cout << "Player 1's Turn:" << endl;
    if (askQuestion("Player 1", level, numberRange, operators)) {
      player1Correct++;
    } else {
      player1Incorrect++;
    }

    cout << "Player 2's Turn:" << endl;
    if (askQuestion("Player 2", level, numberRange, operators)) {
      player2Correct++;
    } else {
      player2Incorrect++;
    }
  }

  displayTwoPlayerResults(player1Correct, player1Incorrect, player2Correct,
                          player2Incorrect); // Display results
}

// generate a random problem based on the level and operators
string generateProblem(int level, int numberRange, vector<string> &operators) {
  int numOperators =
      level == 1   ? 2
      : level == 2 ? 4
                   : 8; // Set number of operators based on difficulty level
  string problem;

  // generate the problem with random numbers and operators
  for (int i = 0; i < numOperators + 1; i++) {
    problem += to_string(rand() % numberRange + 1);
    if (i < numOperators - 1) {
      problem += " " + operators[rand() % operators.size()] + " ";
    }
  }

  return problem;
}

// evaluate the math problem using a stack-based approach
int evaluateProblem(const string &problem) {
  try {
    stack<int> numbers;    // stack to store numbers
    stack<char> operators; // stack to store operators

    istringstream iss(problem);
    string token;
    while (iss >> token) {
      if (isdigit(token[0])) {
        numbers.push(stoi(token)); // push number to stack
      } else {
        // operator if precedence requires it
        while (!operators.empty() &&
               precedence(operators.top()) >= precedence(token[0])) {
          int b = numbers.top();
          numbers.pop();
          int a = numbers.top();
          numbers.pop();
          numbers.push(
              applyOperator(operators.top(), b, a)); // operator to operands
          operators.pop();
        }
        operators.push(token[0]); // push the operator
      }
    }

    // apply remaining operators
    while (!operators.empty()) {
      int b = numbers.top();
      numbers.pop();
      int a = numbers.top();
      numbers.pop();
      numbers.push(applyOperator(operators.top(), b, a));
      operators.pop();
    }

    return numbers.top(); // final result
  } catch (...) {
    cout << "Error evaluating problem: " << problem << endl;
    return 0; // Return 0 if there's an error
  }
}

// Function to determine precedence of operators
int precedence(char op) {
  return (op == '+' || op == '-') ? 1 : (op == '*' || op == '/') ? 2 : -1;
}

// apply an operator to two operands
int applyOperator(char op, int b, int a) {
  switch (op) {
  case '+':
    return a + b;
  case '-':
    return a - b;
  case '*':
    return a * b;
  case '/':
    return b != 0 ? a / b : 0; // handle division by zero
  default:
    return 0;
  }
}

// display results for single-player game
void displaySinglePlayerResults(int correct, int incorrect, int score,
                                int difficultyLevel) {
  cout << "\nGame Over!" << endl;
  cout << "Correct Answers: " << correct << endl;
  cout << "Incorrect Answers: " << incorrect << endl;
  cout << "Your Score: " << score << endl;

  // performance based on score
  int maxMarksPerQuestion = (difficultyLevel == 1) ? 2 : 4;
  int maxScore = (correct + incorrect) * maxMarksPerQuestion;

  if (score < maxScore / 2) {
    cout << "Performance: Fail" << endl;
  } else if (score == maxScore / 2) {
    cout << "Performance: Good" << endl;
  } else if (score > maxScore / 2 && score < maxScore) {
    cout << "Performance: Nice" << endl;
  } else if (score == maxScore) {
    cout << "Performance: Hooray! Great, you did it!" << endl;
  }
}

// display results for two-player game
void displayTwoPlayerResults(int p1Correct, int p1Incorrect, int p2Correct,
                             int p2Incorrect) {
  cout << "\nGame Over!" << endl;
  cout << "Player 1: Correct Answers = " << p1Correct
       << ", Incorrect Answers = " << p1Incorrect
       << ", Score = " << player1Score << endl;
  cout << "Player 2: Correct Answers = " << p2Correct
       << ", Incorrect Answers = " << p2Incorrect
       << ", Score = " << player2Score << endl;

  // winner based on scores
  if (player1Score > player2Score) {
    cout << "Player 1 wins!" << endl;
  } else if (player2Score > player1Score) {
    cout << "Player 2 wins!" << endl;
  } else {
    cout << "It's a tie!" << endl;
  }
}
