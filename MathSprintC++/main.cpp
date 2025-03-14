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

class MathQuiz {
private:
    int player1Score;
    int player2Score;

public:
    MathQuiz() : player1Score(0), player2Score(0) {}

    void resetScores() {
        player1Score = 0;
        player2Score = 0;
    }

    int getPlayer1Score() const { return player1Score; }
    int getPlayer2Score() const { return player2Score; }

    int precedence(char op) {
        return (op == '+' || op == '-') ? 1 : (op == '*' || op == '/') ? 2 : -1;
    }

    int applyOperator(char op, int b, int a) {
        switch (op) {
            case '+': return a + b;
            case '-': return a - b;
            case '*': return a * b;
            case '/': return b != 0 ? a / b : 0;
            default: return 0;
        }
    }

    string generateProblem(int numberRange, const vector<string>& operators, int level) {
        int numOperators = level == 1 ? 1 : (level == 2 ? 3 : 7);
        string problem;

        for (int i = 0; i < numOperators + 1; i++) {
            problem += to_string(rand() % numberRange + 1);
            if (i < numOperators) {
                problem += " " + operators[rand() % operators.size()] + " ";
            }
        }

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
                    while (!operators.empty() &&
                           precedence(operators.top()) >= precedence(token[0])) {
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

    bool askQuestion(string player, int numberRange, const vector<string>& operators, int level) {
        string problem = generateProblem(numberRange, operators, level);
        int correctAnswer = evaluateProblem(problem);
        int maxMarks = level == 1 ? 2 : 4;
        int attempts = 0;
        bool isCorrect = false;

        cout << "Solve: " << problem << " = ?" << endl;

        while (attempts < 2) {
            cout << "Your Answer: ";
            int userAnswer;
            if (!(cin >> userAnswer)) {
                cout << "Invalid input. Please enter a number." << endl;
                cin.clear();
                cin.ignore(numeric_limits<streamsize>::max(), '\n');
                attempts++;
                continue;
            }

            if (userAnswer == correctAnswer) {
                int earnedMarks = attempts == 0 ? maxMarks : maxMarks / 2;
                if (attempts == 0) {
                    cout << "Correct! You earned " << earnedMarks << " marks." << endl;
                } else {
                    cout << "Correct! You got " << earnedMarks << " mark(s) for the second attempt." << endl;
                }

                if (player == "Player 1" || player == "Single Player") {
                    player1Score += earnedMarks;
                } else {
                    player2Score += earnedMarks;
                }

                isCorrect = true;
                break;
            } else {
                if (attempts == 0) {
                    cout << "Wrong answer. Try again." << endl;
                }
                attempts++;
            }
        }

        if (!isCorrect) {
            cout << "Wrong answer. The correct answer was: " << correctAnswer << endl;
        }

        return isCorrect;
    }

    void singlePlayerGame(int numberRange, const vector<string>& operators, int level, int numQuestions) {
        int correctAnswers = 0;
        int incorrectAnswers = 0;

        for (int i = 1; i <= numQuestions; i++) {
            cout << "\nQuestion " << i << ":" << endl;
            bool isCorrect = askQuestion("Single Player", numberRange, operators, level);
            if (isCorrect) {
                correctAnswers++;
            } else {
                incorrectAnswers++;
            }
        }

        displaySinglePlayerResults(correctAnswers, incorrectAnswers, player1Score, level);
    }

    void twoPlayerGame(int numberRange, const vector<string>& operators, int level, int numQuestions) {
        int player1Correct = 0, player1Incorrect = 0;
        int player2Correct = 0, player2Incorrect = 0;

        for (int i = 1; i <= numQuestions; i++) {
            cout << "\nRound " << i << ":" << endl;

            cout << "Player 1's Turn:" << endl;
            if (askQuestion("Player 1", numberRange, operators, level)) {
                player1Correct++;
            } else {
                player1Incorrect++;
            }

            cout << "Player 2's Turn:" << endl;
            if (askQuestion("Player 2", numberRange, operators, level)) {
                player2Correct++;
            } else {
                player2Incorrect++;
            }
        }

        displayTwoPlayerResults(player1Correct, player1Incorrect, player2Correct, player2Incorrect);
    }

    void displaySinglePlayerResults(int correct, int incorrect, int score, int level) {
        cout << "\nGame Over!" << endl;
        cout << "Correct Answers: " << correct << endl;
        cout << "Incorrect Answers: " << incorrect << endl;
        cout << "Your Score: " << score << endl;

        int maxMarksPerQuestion = (level == 1) ? 2 : 4;
        int maxScore = (correct + incorrect) * maxMarksPerQuestion;
        double percentage = (double)score / maxScore * 100;

        cout << "Performance: ";
        if (percentage < 50) cout << "Fail";
        else if (percentage == 50) cout << "Good";
        else if (percentage > 50 && percentage < 100) cout << "Nice";
        else cout << "Hooray! You did it.";
        cout << endl;
    }

    void displayTwoPlayerResults(int p1Correct, int p1Incorrect, int p2Correct, int p2Incorrect) {
        cout << "\nGame Over!" << endl;
        cout << "Player 1: Correct Answers = " << p1Correct
             << ", Incorrect Answers = " << p1Incorrect
             << ", Score = " << player1Score << endl;
        cout << "Player 2: Correct Answers = " << p2Correct
             << ", Incorrect Answers = " << p2Incorrect
             << ", Score = " << player2Score << endl;

        if (player1Score > player2Score) {
            cout << "Player 1 wins!" << endl;
        } else if (player2Score > player1Score) {
            cout << "Player 2 wins!" << endl;
        } else {
            cout << "It's a tie!" << endl;
        }
    }

    bool isValidOperator(const string& op) {
        if (op == "+" || op == "-" || op == "*" || op == "/") {
            return true;
        }
        cout << "Invalid operator ignored." << endl;
        return false;
    }

    void customizeAndPlayGame(int mode) {
        resetScores();

        int level;
        do {
            cout << "Select Difficulty Level:" << endl;
            cout << "1. Easy" << endl;
            cout << "2. Medium" << endl;
            cout << "3. Hard" << endl;
            cout << "Enter your choice: ";
            if (!(cin >> level) || level < 1 || level > 3) {
                cout << "Invalid difficulty level. Please select 1, 2, or 3." << endl;
                cin.clear();
                cin.ignore(numeric_limits<streamsize>::max(), '\n');
            }
        } while (level < 1 || level > 3);

        int numQuestions;
        do {
            if (mode == 1) {
                cin.ignore(numeric_limits<streamsize>::max(), '\n');
                cout << "Enter the number of questions (1-99) or press Enter for default (5): ";
                string input;
                getline(cin, input);
                if (input.empty()) {
                    numQuestions = 5;
                    cout << "Using default of 5 questions." << endl;
                    break;
                }
            } else {
                cout << "Enter the number of questions (1-99): ";
            }
            
            if (!(cin >> numQuestions) || numQuestions < 1 || numQuestions > 99) {
                cout << "Invalid input. Please enter a number between 1 and 99." << endl;
                cin.clear();
                cin.ignore(numeric_limits<streamsize>::max(), '\n');
            } else {
                break;
            }
        } while (true);

        int numberRange;
        do {
            cout << "Enter the number range (positive number): ";
            if (!(cin >> numberRange) || numberRange <= 0) {
                cout << "Number range must be greater than 0." << endl;
                cin.clear();
                cin.ignore(numeric_limits<streamsize>::max(), '\n');
            } else {
                break;
            }
        } while (true);

        cin.ignore();
        vector<string> operators;
        while (operators.empty()) {
            cout << "Select operators to include (e.g., + - * /): ";
            string operatorsInput;
            getline(cin, operatorsInput);
            istringstream iss(operatorsInput);
            string op;
            while (iss >> op) {
                if (isValidOperator(op)) {
                    operators.push_back(op);
                }
            }
            if (operators.empty()) {
                cout << "You must enter at least one valid operator (+, -, *, /)." << endl;
            }
        }

        if (mode == 1) {
            singlePlayerGame(numberRange, operators, level, numQuestions);
        } else if (mode == 2) {
            twoPlayerGame(numberRange, operators, level, numQuestions);
        }
    }
};

int startApp() {
    srand(time(0));
    MathQuiz quiz;

    while (true) {
        cout << "Welcome to Math Sprint!" << endl;
        cout << "1. Play (Single Player)" << endl;
        cout << "2. Two Player" << endl;
        cout << "3. Exit" << endl;
        cout << "Enter your choice: ";
        int choice;
        cin >> choice;

        if (choice == 1) {
            quiz.customizeAndPlayGame(1);
        } else if (choice == 2) {
            quiz.customizeAndPlayGame(2);
        } else if (choice == 3) {
            cout << "Exiting the game. Goodbye!" << endl;
            break;
        } else {
            cout << "Invalid choice. Please try again." << endl;
        }
    }
    return 0;
}
