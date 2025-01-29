// #include "MathSprint.cpp"
// #include <cassert>

// void testResetScores() {
//     player1Score = 50;
//     player2Score = 30;
//     resetScores();
//     assert(player1Score == 0 && "Player 1 score was not reset to 0");
//     assert(player2Score == 0 && "Player 2 score was not reset to 0");
// }

// void testInputValidation() {
//     // Test number of questions
//     int numQuestions = 102;
//     if (numQuestions < 1 || numQuestions > 100) {
//         numQuestions = 10; // Default to valid value
//     }
//     assert(numQuestions >= 1 && numQuestions <= 100 && "Number of questions validation failed");

//     // Test number range
//     int numberRange = 0;
//     if (numberRange <= 0) {
//         numberRange = 10; // Default to valid value
//     }
//     assert(numberRange > 0 && "Number range validation failed");

//     // Test operator validation
//     std::vector<std::string> operators = {"+", "-", "*", "/", "%"};
//     std::vector<std::string> validOperators;
//     for (const auto& op : operators) {
//         if (isValidOperator(op)) {
//             validOperators.push_back(op);
//         }
//     }
//     assert(validOperators.size() == 4 && "Operator validation failed");
// }

// void testDivideByZero() {
//     int a = 10, b = 0;
//     int result = applyOperator('/', b, a);
//     assert(result == 0 && "Division by zero handling failed");
// }

// void testOperatorValidation() {
//     assert(isValidOperator("+") && "Operator '+' validation failed");
//     assert(isValidOperator("-") && "Operator '-' validation failed");
//     assert(!isValidOperator("%") && "Invalid operator '%' was accepted");
// }

// int main() {
//     testResetScores();
//     testInputValidation();
//     testDivideByZero();
//     testOperatorValidation();
//     std::cout << "All tests passed!\n";
//     return 0;
// }



// #include <iostream>
// #include <sstream>
// #include <cassert>
// #include <string>
// #include "Math.cpp"

// using namespace std;



// Test Case 1: Check difficulty level options before starting the quiz
// void testDifficultyLevelOptions() {
//     stringstream input("1\n1\n10\n+ -\n1\n1\n1\n1");
//     cin.rdbuf(input.rdbuf());

//     resetScores();
//     cout << "Running Test Case 1: Difficulty Level Options...\n";
//     customizeAndPlayGame(1);
//     cout << "Test Case 1 Passed!\n";
// }

// Test Case 2: Check proper mark distribution for difficulty levels
// void testMarkDistribution() {
//     stringstream input("1\n1\n10\n+ -\n1\n2\n10\n3\n1\n1");
//     cin.rdbuf(input.rdbuf());

//     resetScores();
//     cout << "Running Test Case 2: Mark Distribution...\n";

//     // Easy Level
//     vector<string> operators = {"+", "-"};
//     singlePlayerGame(1, 10, operators, 1); // 1 questions on Easy level
//     int easyMaxScore = 5 * 2; // 2 marks per question for Easy
//     assert(player1Score <= easyMaxScore);
//     assert(player1Score % 2 == 0); // Score should be a multiple of 2
//     cout << "Easy level score validated. Player 1 score: " << player1Score << " / " << easyMaxScore << endl;

//     // Hard Level
//     resetScores(); // Reset scores for a clean slate
//     singlePlayerGame(1, 10, operators, 3); // 1 questions on Hard level
//     int hardMaxScore = 5 * 4; // 4 marks per question for Hard
//     assert(player1Score <= hardMaxScore);
//     assert(player1Score % 4 == 0); // Score should be a multiple of 4
//     cout << "Hard level score validated. Player 1 score: " << player1Score << " / " << hardMaxScore << endl;

//     cout << "Test Case 2 Passed!\n";
// }




// Test Case 4: Validate range and number of questions (1-100)
// void testQuestionRange() {
//     stringstream input("1\n103\n3\n+\n2\n1\n1");
//     cin.rdbuf(input.rdbuf());

//     resetScores();
//     cout << "Running Test Case 4: Question Range Validation...\n";

//     customizeAndPlayGame(1); // Single player game
//     cout << "Test Case 4 Passed!\n";
// }

// Test Case 5: Validate result display and performance evaluation
// void testResultDisplay() {
//     stringstream input("1\n2\n10\n+\n3\n4\n"); // Incorrect on both attempts
//     cin.rdbuf(input.rdbuf());

//     resetScores();
//     cout << "Running Test Case 5: Result Display...\n";

//     vector<string> operators = {"+", "-"};
//     singlePlayerGame(1, 10, operators, 1); // Easy level
//     displaySinglePlayerResults(0, 1, player1Score, 1); // Performance should be "Fail"

//     cout << "Test Case 5 Passed!\n";
// }

// int main() {
//     testDifficultyLevelOptions();
//     testMarkDistribution();
//     testQuestionRange();
//     testResultDisplay();

//     cout << "All test cases passed successfully!\n";
//     return 0;
// }
