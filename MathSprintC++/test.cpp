#include <cassert>
#include <iostream>
#include <sstream>
#include <string>
#include "MathSprint.cpp"
#include <cassert>
#include <iostream>
#include <sstream>
#include <string>

using namespace std;

// #include <cassert>
// #include <iostream>
// #include <sstream>
// #include <string>

// #include <cassert>
// #include <iostream>
// #include <sstream>
// #include <string>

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
#include <cassert>
#include <iostream>
#include <sstream>
#include <string>

// test all i/p validation
void testInputValidation() {
  // Test number of questions with out-of-range values and valid inputs
  {
    stringstream input("1\n101\n50\n10\n+ -\n1\n1\n1\n1");
    cin.rdbuf(input.rdbuf()); // Redirect cin to read from input

    // call customizeAndPlayGame to test numQuestions input
    customizeAndPlayGame(1);
    cout << "Test Passed for numQuestions range validation!\n";
  }

  // Test operator validation
  {
   std::ostringstream output;

  // Redirect std::cout to the output stream
  std::streambuf* oldCoutBuffer = std::cout.rdbuf();
  std::cout.rdbuf(output.rdbuf());

  // Valid operators
  assert(isValidOperator("+") );
  assert(isValidOperator("-") );
  assert(isValidOperator("*"));
  assert(isValidOperator("/") );

  // Invalid operator
  output.str(""); // Clear output before invalid test
  assert(!isValidOperator("%"));
  assert(output.str().find("Invalid operator ignored.") != std::string::npos);

  // Empty operator
  output.str(""); // Clear output
  assert(!isValidOperator(""));
  assert(output.str().find("You must enter at least one valid operator (+, -, *, /).") != std::string::npos);

  // Restore std::cout
  std::cout.rdbuf(oldCoutBuffer);
  }
}

int main() {
  testInputValidation();
  return 0;
}