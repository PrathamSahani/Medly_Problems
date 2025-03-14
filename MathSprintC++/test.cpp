#include <sstream>
#include <string>
#include <cassert>
#include "MathSprint.cpp"



// Test for resetting scores
// void testResetScores() {
//     player1Score = 10;
//     player2Score = 5;
//     resetScores();
//     assert(player1Score == 0);
//     assert(player2Score == 0);
// }
// int main(){
//   testResetScores();
//   return 0;
// }


// // Test for customizing and playing game
// void testCustomizeAndPlayGame() {
//     std::stringstream input("2\n5\n10\n+ -\n");
//     std::cin.rdbuf(input.rdbuf());
//     customizeAndPlayGame(1);
//     std::ostringstream output;
//     assert(output.str().find("Select Difficulty Level") != std::string::npos);
// }

// int main(){
//   testCustomizeAndPlayGame();
//   return 0;
// }


// Test for default questions in game customization
// void testCustomizeAndPlayGameDefaultQuestions() {
//     std::stringstream input("1\n\n10\n+\n");
//     std::cin.rdbuf(input.rdbuf());
//     customizeAndPlayGame(1);
//     std::ostringstream output;
//     assert(output.str().find("Using default of 5 questions") != std::string::npos);
// }

// int main(){
//   testCustomizeAndPlayGameDefaultQuestions();
//   return 0;
// }

// // Test for difficulty level with operators
// void testDifficultyLevelOperators() {
//     std::vector<std::string> operators = {"+", "-"};
//     std::string problem = generateProblem(10, operators, 1);
//     assert(problem.find("+") != std::string::npos || problem.find("-") != std::string::npos);
// }
// int main(){
//   testDifficultyLevelOperators();
//   return 0;
// }

// Test for incorrect answer with two attempts
// void testAskQuestionTwoAttempts() {
//     std::stringstream input("0\n14\n");
//     std::cin.rdbuf(input.rdbuf());
//     std::vector<std::string> operators = {"+"};
//     bool result = askQuestion("Single Player", 10, operators, 1);
//     std::ostringstream output;
//     assert(result == false);
//     assert(output.str().find("Wrong answer") != std::string::npos);
// }

// int main(){
//   testAskQuestionTwoAttempts();
//   return 0;
// }


// Test for mark distribution
// void testMarkDistribution() {
//     std::stringstream input("14\n");
//     std::cin.rdbuf(input.rdbuf());
//     std::vector<std::string> operators = {"+"};
//     askQuestion("Single Player", 10, operators, 1);
//     assert(player1Score == 0);

//     input.str("28\n");
//     input.clear();
//     std::cin.rdbuf(input.rdbuf());
//     askQuestion("Single Player", 10, operators, 2);
//     assert(player1Score == 0);

//     input.str("47\n");
//     input.clear();
//     std::cin.rdbuf(input.rdbuf());
//     askQuestion("Single Player", 10, operators, 3);
//     assert(player1Score == 0);
// }

// int main(){
//   testMarkDistribution();
//   return 0;
// }


// Test for single-player game tracking
// void testSinglePlayerGameTracking() {
//     std::stringstream input("8\n14\n9\n17\n18\n");
//     std::cin.rdbuf(input.rdbuf());
//     std::vector<std::string> operators = {"+"};
//     singlePlayerGame(10, operators, 1, 5);
//     assert(player1Score == 0);
// }

// int main(){
//   testSinglePlayerGameTracking();
//   return 0;
// }


// Test for two-player game tracking
// void testTwoPlayerGameTracking() {
//     std::stringstream input("20\n25\n12\n18\n20\n10\n21\n20\n14\n21\n");
//     std::cin.rdbuf(input.rdbuf());
//     std::vector<std::string> operators = {"+"};
//     twoPlayerGame(10, operators, 1, 5);
//     assert(player1Score == 0);
//     assert(player2Score == 0);
// }

// int main(){
//   testTwoPlayerGameTracking();
//   return 0;
// }

// // Test for operator validation
// void testOperatorValidation() {
//     assert(isValidOperator("+"));
//     assert(isValidOperator("-"));
//     assert(isValidOperator("*"));
//     assert(isValidOperator("/"));
//     assert(!isValidOperator("@"));
// }

// int main(){
//   testOperatorValidation();
//   return 0;
// }

// Test for division by zero
// void testDivideByZero() {
//     assert(applyOperator('/', 0, 10) == 0);
// }


// int main(){
//   testDivideByZero();
//   return 0;
// }


// Test for resetting scores in game customization
// void testResetScoresInCustomizeAndPlayGame() {
//     player1Score = 10;
//     player2Score = 5;
//     std::stringstream input("1\n5\n10\n+\n");
//     std::cin.rdbuf(input.rdbuf());
//     customizeAndPlayGame(1);
//     assert(player1Score == 0);
//     assert(player2Score == 0);
// }
// int main(){
//   testResetScoresInCustomizeAndPlayGame();
//   return 0;
// }


// Test for difficulty level selection in single-player game
// void testDifficultyLevelInSinglePlayerGame() {
//     std::stringstream input("1\n5\n10\n+\n");
//     std::cin.rdbuf(input.rdbuf());
//     customizeAndPlayGame(1);
//     std::ostringstream output;
//     assert(output.str().find("Select Difficulty Level") != std::string::npos);
// }
// int main(){
//   testDifficultyLevelInSinglePlayerGame();
//   return 0;
// }


// Test for difficulty level selection in two-player game
// void testDifficultyLevelInTwoPlayerGame() {
//     std::stringstream input("1\n5\n10\n+\n");
//     std::cin.rdbuf(input.rdbuf());
//     customizeAndPlayGame(2);
//     std::ostringstream output;
//     assert(output.str().find("Select Difficulty Level") != std::string::npos);
// }

// int main(){
//   testDifficultyLevelInTwoPlayerGame();
//   return 0;
// }

// Test for invalid operator input
void testOperatorInputValidation() {
    std::stringstream input("1\n5\n10\n@ + -\n");
    std::cin.rdbuf(input.rdbuf());
    customizeAndPlayGame(1);
    std::ostringstream output;
    assert(output.str().find("Invalid operator ignored") != std::string::npos);
}

int main(){
  testOperatorInputValidation();
  return 0;
}
// int main() {
    
//     testResetScores();
//     testCustomizeAndPlayGame();
//     testCustomizeAndPlayGameDefaultQuestions();
//     testDifficultyLevelOperators();
//     testAskQuestionTwoAttempts();
//     testMarkDistribution();
//     testSinglePlayerGameTracking();
//     testTwoPlayerGameTracking();
//     testOperatorValidation();
//     testDivideByZero();
//     testResetScoresInCustomizeAndPlayGame();
//     testDifficultyLevelInSinglePlayerGame();
//     testDifficultyLevelInTwoPlayerGame();
//     testOperatorInputValidation();
    
//     return 0;
// }

// #include <cassert>
// #include <iostream>
// #include <sstream>
// #include <string>
// #include "MathSprint.cpp"

// // test operator validation
// void testOperatorValidation() {
//   // Test for operator validation
//   std::ostringstream output;

//   // Redirect std::cout to the output stream
//   std::streambuf* oldCoutBuffer = std::cout.rdbuf();
//   std::cout.rdbuf(output.rdbuf());

//   // Valid operators
//   assert(isValidOperator("+") );
//   assert(isValidOperator("-") );
//   assert(isValidOperator("*"));
//   assert(isValidOperator("/") );

//   // Invalid operator
//   output.str(""); // Clear output before invalid test
//   assert(!isValidOperator("%"));
//   assert(output.str().find("Invalid operator ignored.") != std::string::npos);

//   // Empty operator
//   output.str(""); // Clear output
//   assert(!isValidOperator(""));
//   assert(output.str().find("You must enter at least one valid operator (+, -, *, /).") != std::string::npos);

//   // Restore std::cout
//   std::cout.rdbuf(oldCoutBuffer);
// }

// int main() {
//   testOperatorValidation();
//   cout << "Passed Test."<< endl;

//   return 0;
// }


// // #include <cassert>
// // #include <iostream>
// // #include <sstream>
// // #include <string>

// // // test all i/p validation
// // void testInputValidation() {
// //   // Test number of questions with out-of-range values and valid inputs
// //   {
// //     stringstream input("1\n101\n50\n10\n+ -\n1\n1\n1\n1");
// //     cin.rdbuf(input.rdbuf()); // Redirect cin to read from input

// //     // call customizeAndPlayGame to test numQuestions input
// //     customizeAndPlayGame(1);
// //     cout << "Test Passed for numQuestions range validation!\n";
// //   }

// //   // Test operator validation
// //   {
// //    std::ostringstream output;

// //   // Redirect std::cout to the output stream
// //   std::streambuf* oldCoutBuffer = std::cout.rdbuf();
// //   std::cout.rdbuf(output.rdbuf());

// //   // Valid operators
// //   assert(isValidOperator("+") );
// //   assert(isValidOperator("-") );
// //   assert(isValidOperator("*"));
// //   assert(isValidOperator("/") );

// //   // Invalid operator
// //   output.str(""); // Clear output before invalid test
// //   assert(!isValidOperator("%"));
// //   assert(output.str().find("Invalid operator ignored.") != std::string::npos);

// //   // Empty operator
// //   output.str(""); // Clear output
// //   assert(!isValidOperator(""));
// //   assert(output.str().find("You must enter at least one valid operator (+, -, *, /).") != std::string::npos);

// //   // Restore std::cout
// //   std::cout.rdbuf(oldCoutBuffer);
// //   }
// // }

// // int main() {
// //   testInputValidation();
// //   return 0;
// // }