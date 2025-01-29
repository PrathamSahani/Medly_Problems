#include <iostream>
#include <vector>
#include <string>
#include <stack>
#include <iterator>
#include <cstdlib>
#include <ctime>
#include <sstream>
#include <chrono>

using namespace std;

int player1Score = 0;
int player2Score = 0;

int precedence(char op);
int applyOperator(char op, int b, int a);
string generateProblem(int numberRange, vector<string>& operators);
int evaluateProblem(const string& problem);
bool askQuestion(string player, int numberRange, vector<string>& operators);
void singlePlayerGame(int numberRange, vector<string>& operators);
void twoPlayerGame(int numberRange, vector<string>& operators);

int startApp() {
    srand(time(0)); // Seed for random number generation

    while (true) {
        cout << "Welcome to Math Sprint!" << endl;
        cout << "1. Play (Single Player)" << endl;
        cout << "2. Two Player" << endl;
        cout << "3. Exit" << endl;
        cout << "Enter your choice: ";
        int choice;
        cin >> choice;

        cout << "Enter the number range (e.g., 10 for numbers 1-10): ";
        int numberRange;
        cin >> numberRange;

        cin.ignore(); // Ignore leftover newline
        cout << "Select operators to include (e.g., + - * /): ";
        string operatorsInput;
        getline(cin, operatorsInput);
        istringstream iss(operatorsInput);
        vector<string> operators;
        string op;
        while (iss >> op) {
            operators.push_back(op);
        }

        if (choice == 1) {
            singlePlayerGame(numberRange, operators);
        } else if (choice == 2) {
            twoPlayerGame(numberRange, operators);
        } else if (choice == 3) {
            cout << "Exiting the game. Goodbye!" << endl;
            break;
        } else {
            cout << "Invalid choice. Please try again." << endl;
        }
    }
    return 0;
}

void singlePlayerGame(int numberRange, vector<string>& operators) {
    for (int i = 1; i <= 10; i++) { // Fixed 10 questions
        cout << "\nQuestion " << i << ":" << endl;
        askQuestion("Single Player", numberRange, operators);
    }

    cout << "\nGame Over!" << endl;
    cout << "Your Score: " << player1Score << endl;
}

void twoPlayerGame(int numberRange, vector<string>& operators) {
    for (int i = 1; i <= 10; i++) { // Fixed 10 questions
        cout << "\nRound " << i << ":" << endl;

        cout << "Player 1's Turn:" << endl;
        askQuestion("Player 1", numberRange, operators);

        cout << "Player 2's Turn:" << endl;
        askQuestion("Player 2", numberRange, operators);
    }

    cout << "\nGame Over!" << endl;
    cout << "Player 1 Score: " << player1Score << endl;
    cout << "Player 2 Score: " << player2Score << endl;

    if (player1Score > player2Score) {
        cout << "Player 1 wins!" << endl;
    } else if (player2Score > player1Score) {
        cout << "Player 2 wins!" << endl;
    } else {
        cout << "It's a tie!" << endl;
    }
}

bool askQuestion(string player, int numberRange, vector<string>& operators) {
    string problem = generateProblem(numberRange, operators);
    int correctAnswer = evaluateProblem(problem);

    cout << "Solve: " << problem << " = ?" << endl;
    cout << "Your Answer: ";
    int userAnswer;
    cin >> userAnswer;

    if (userAnswer == correctAnswer) {
        cout << "Correct!" << endl;
        player1Score += 2; // Fixed 2 marks per correct answer
        return true;
    } else {
        cout << "Wrong answer." << endl;
        return false;
    }
}

string generateProblem(int numberRange, vector<string>& operators) {
    string problem;
    problem += to_string(rand() % numberRange + 1);
    problem += " " + operators[rand() % operators.size()] + " ";
    problem += to_string(rand() % numberRange + 1);
    return problem;
}

int evaluateProblem(const string& problem) {
    try {
        stack<int> numbers;
        stack<char> operators;

        istringstream iss(problem);
        string token;
        while (iss >> token) {
            if (isdigit(token[0])) {
                numbers.push(stoi(token));
            } else {
                while (!operators.empty() && precedence(operators.top()) >= precedence(token[0])) {
                    int b = numbers.top();
                    numbers.pop();
                    int a = numbers.top();
                    numbers.pop();
                    numbers.push(applyOperator(operators.top(), b, a));
                    operators.pop();
                }
                operators.push(token[0]);
            }
        }

        while (!operators.empty()) {
            int b = numbers.top();
            numbers.pop();
            int a = numbers.top();
            numbers.pop();
            numbers.push(applyOperator(operators.top(), b, a));
            operators.pop();
        }

        return numbers.top();
    } catch (...) {
        cout << "Error evaluating problem: " << problem << endl;
        return 0;
    }
}

int precedence(char op) {
    return (op == '+' || op == '-') ? 1 : (op == '*' || op == '/') ? 2 : -1;
}

int applyOperator(char op, int b, int a) {
    switch (op) {
        case '+':
            return a + b;
        case '-':
            return a - b;
        case '*':
            return a * b;
        case '/':
            return a/b;
        default:
            return 0;
    }
}



// ==================== Correct ====================



// #include <iostream>
// #include <vector>
// #include <string>
// #include <stack>
// #include <iterator> // For istream_iterator
// #include <cstdlib>
// #include <ctime>
// #include <sstream>
// #include <chrono>

// using namespace std;

// int player1Score = 0;
// int player2Score = 0;

// int precedence(char op);
// int applyOperator(char op, int b, int a);
// string generateProblem(int level, int numberRange, vector<string>& operators);
// int evaluateProblem(const string& problem);
// void displaySinglePlayerResults(int correct, int incorrect, int score, int difficultyLevel);
// void displayTwoPlayerResults(int p1Correct, int p1Incorrect, int p2Correct, int p2Incorrect);
// bool askQuestion(string player, int level, int numberRange, vector<string>& operators);
// void singlePlayerGame(int numQuestions, int numberRange, vector<string>& operators, int level);
// void twoPlayerGame(int numQuestions, int numberRange, vector<string>& operators, int level);
// void customizeAndPlayGame(int mode);

// int main() {
//     srand(time(0)); // Seed for random number generation

//     while (true) {
//         cout << "Welcome to Math Sprint!" << endl;
//         cout << "1. Play (Single Player)" << endl;
//         cout << "2. Two Player" << endl;
//         cout << "3. Exit" << endl;
//         cout << "Enter your choice: ";
//         int choice;
//         cin >> choice;

//         if (choice == 1) {
//             customizeAndPlayGame(1);
//         } else if (choice == 2) {
//             customizeAndPlayGame(2);
//         } else if (choice == 3) {
//             cout << "Exiting the game. Goodbye!" << endl;
//             break;
//         } else {
//             cout << "Invalid choice. Please try again." << endl;
//         }
//     }
//     return 0;
// }

// void customizeAndPlayGame(int mode) {
//     cout << "\nCustomize Your Game Settings:" << endl;
//     cout << "Enter the number of questions: ";
//     int numQuestions;
//     cin >> numQuestions;

//     cout << "Enter the number range (e.g., 10 for numbers 1-10): ";
//     int numberRange;
//     cin >> numberRange;

//       cin.ignore(); // Ignore leftover newline
// cout << "Select operators to include (e.g., + - * /): ";
// string operatorsInput;
// getline(cin, operatorsInput);
// istringstream iss(operatorsInput);
// vector<string> operators;
// string op;
// while (iss >> op) {
//     operators.push_back(op);
// }


//     cout << "\nSelect Difficulty Level:" << endl;
//     cout << "1. Easy (2 marks, 10 seconds)" << endl;
//     cout << "2. Medium (4 marks, 20 seconds)" << endl;
//     cout << "3. Hard (4 marks, 30 seconds)" << endl;
//     cout << "Enter your choice: ";
//     int level;
//     cin >> level;

//     if (mode == 1) {
//         singlePlayerGame(numQuestions, numberRange, operators, level);
//     } else if (mode == 2) {
//         twoPlayerGame(numQuestions, numberRange, operators, level);
//     }
// }

// void singlePlayerGame(int numQuestions, int numberRange, vector<string>& operators, int level) {
//     int correctAnswers = 0;
//     int incorrectAnswers = 0;

//     for (int i = 1; i <= numQuestions; i++) {
//         cout << "\nQuestion " << i << ":" << endl;
//         bool isCorrect = askQuestion("Single Player", level, numberRange, operators);
//         if (isCorrect) {
//             correctAnswers++;
//         } else {
//             incorrectAnswers++;
//         }
//     }

//     displaySinglePlayerResults(correctAnswers, incorrectAnswers, player1Score, level);
// }

// void twoPlayerGame(int numQuestions, int numberRange, vector<string>& operators, int level) {
//     int player1Correct = 0, player1Incorrect = 0;
//     int player2Correct = 0, player2Incorrect = 0;

//     for (int i = 1; i <= numQuestions; i++) {
//         cout << "\nRound " << i << ":" << endl;

//         cout << "Player 1's Turn:" << endl;
//         if (askQuestion("Player 1", level, numberRange, operators)) {
//             player1Correct++;
//         } else {
//             player1Incorrect++;
//         }

//         cout << "Player 2's Turn:" << endl;
//         if (askQuestion("Player 2", level, numberRange, operators)) {
//             player2Correct++;
//         } else {
//             player2Incorrect++;
//         }
//     }

//     displayTwoPlayerResults(player1Correct, player1Incorrect, player2Correct, player2Incorrect);
// }

// bool askQuestion(string player, int level, int numberRange, vector<string>& operators) {
//     string problem = generateProblem(level, numberRange, operators);
//     int correctAnswer = evaluateProblem(problem);
//     int maxMarks = level == 1 ? 2 : 4;
//     int attempts = 0;
//     bool isCorrect = false;

//     cout << "Solve: " << problem << " = ?" << endl;
//     auto startTime = chrono::steady_clock::now();

//     while (attempts < 2) {
//         cout << "Your Answer: ";
//         int userAnswer;
//         cin >> userAnswer;

//         auto elapsed = chrono::duration_cast<chrono::seconds>(chrono::steady_clock::now() - startTime).count();
//         if (elapsed > (level == 1 ? 10 : level == 2 ? 20 : 30)) {
//             cout << "Time's up! Moving to the next question." << endl;
//             break;
//         }

//         if (userAnswer == correctAnswer) {
//             int earnedMarks = attempts == 0 ? maxMarks : maxMarks / 2;
//             cout << "Correct! You earned " << earnedMarks << " marks." << endl;

//             if (player == "Player 1" || player == "Single Player") {
//                 player1Score += earnedMarks;
//             } else {
//                 player2Score += earnedMarks;
//             }

//             isCorrect = true;
//             break;
//         } else {
//             cout << "Wrong answer. Try again." << endl;
//             attempts++;
//         }
//     }

//     return isCorrect;
// }

// string generateProblem(int level, int numberRange, vector<string>& operators) {
//     int numOperators = level == 1 ? 2 : level == 2 ? 4 : 8;
//     string problem;

//     for (int i = 0; i < numOperators + 1; i++) {
//         problem += to_string(rand() % numberRange + 1);
//         if (i < numOperators) {
//             problem += " " + operators[rand() % operators.size()] + " ";
//         }
//     }

//     return problem;
// }

// int evaluateProblem(const string& problem) {
//     try {
//         stack<int> numbers;
//         stack<char> operators;

//         istringstream iss(problem);
//         string token;
//         while (iss >> token) {
//             if (isdigit(token[0])) {
//                 numbers.push(stoi(token));
//             } else {
//                 while (!operators.empty() && precedence(operators.top()) >= precedence(token[0])) {
//                     int b = numbers.top(); numbers.pop();
//                     int a = numbers.top(); numbers.pop();
//                     numbers.push(applyOperator(operators.top(), b, a));
//                     operators.pop();
//                 }
//                 operators.push(token[0]);
//             }
//         }

//         while (!operators.empty()) {
//             int b = numbers.top(); numbers.pop();
//             int a = numbers.top(); numbers.pop();
//             numbers.push(applyOperator(operators.top(), b, a));
//             operators.pop();
//         }

//         return numbers.top();
//     } catch (...) {
//         cout << "Error evaluating problem: " << problem << endl;
//         return 0;
//     }
// }

// int precedence(char op) {
//     return (op == '+' || op == '-') ? 1 : (op == '*' || op == '/') ? 2 : -1;
// }

// int applyOperator(char op, int b, int a) {
//     switch (op) {
//         case '+': return a + b;
//         case '-': return a - b;
//         case '*': return a * b;
//         case '/': return b != 0 ? a / b : 0;
//         default: return 0;
//     }
// }

// void displaySinglePlayerResults(int correct, int incorrect, int score, int difficultyLevel) {
//     cout << "\nGame Over!" << endl;
//     cout << "Correct Answers: " << correct << endl;
//     cout << "Incorrect Answers: " << incorrect << endl;
//     cout << "Your Score: " << score << endl;

//     int maxMarksPerQuestion = (difficultyLevel == 1) ? 2 : 4;
//     int maxScore = (correct + incorrect) * maxMarksPerQuestion;

//     if (score < maxScore / 2) {
//         cout << "Performance: Fail" << endl;
//     } else if (score == maxScore / 2) {
//         cout << "Performance: Good" << endl;
//     } else if (score > maxScore / 2 && score < maxScore) {
//         cout << "Performance: Nice" << endl;
//     } else if (score == maxScore) {
//         cout << "Performance: Hooray! Great, you did it!" << endl;
//     }
// }

// void displayTwoPlayerResults(int p1Correct, int p1Incorrect, int p2Correct, int p2Incorrect) {
//     cout << "\nGame Over!" << endl;
//     cout << "Player 1: Correct Answers = " << p1Correct << ", Incorrect Answers = " << p1Incorrect << ", Score = " << player1Score << endl;
//     cout << "Player 2: Correct Answers = " << p2Correct << ", Incorrect Answers = " << p2Incorrect << ", Score = " << player2Score << endl;

//     if (player1Score > player2Score) {
//         cout << "Player 1 wins!" << endl;
//     } else if (player2Score > player1Score) {
//         cout << "Player 2 wins!" << endl;
//     } else {
//         cout << "It's a tie!" << endl;
//     }
// }
