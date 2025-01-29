// #include <iostream>
// #include <sstream>
// #include <string>
// #include <cassert>
// #include "Typing.cpp"

// using namespace std;

// // Test functions
// void testGenerateRandomWord() {
//     string word = generateRandomWord(5);
//     assert(word.size() == 5);
//     for (char c : word) assert(islower(c));
// }

// void testGenerateRandomParagraph() {
//     string paragraph = generateRandomParagraph(2, 3);
//     int sentenceCount = count(paragraph.begin(), paragraph.end(), '.');
//     assert(sentenceCount == 2);
// }

// void testToLowerCase() {
//     string original = "HeLLo WoRLd!";
//     string lower = toLowerCase(original);
//     assert(lower == "hello world!");
// }

// void testCalculateAccuracy() {
//     string original = "hello world";
//     string typedCorrect = "hello world";
//     string typedPartial = "hello worxd";
//     assert(calculateAccuracy(typedCorrect, original) == 100);
//     assert(calculateAccuracy(typedPartial, original) == 90);
// }

// void testCalculateWPM() {
//     string text = "hello world";
//     duration<double> timeTaken = seconds(60);
//     assert(calculateWPM(text, text, timeTaken) == 2); // 2 words in 1 minute
// }

// void testPracticeWords() {
//     ostringstream output;
//     istringstream input("1\n3\nhello world\n");
//     streambuf *coutBuf = cout.rdbuf(output.rdbuf());
//     streambuf *cinBuf = cin.rdbuf(input.rdbuf());

//     practiceMode(1);

//     string result = output.str();
//     assert(result.find("Words Per Minute (WPM): ") != string::npos);
//     assert(result.find("Practice complete! Returning to the main menu.") != string::npos);

//     cin.rdbuf(cinBuf);
//     cout.rdbuf(coutBuf);
// }

// void testPracticeParagraph() {
//     ostringstream output;
//     istringstream input("1\nhello world.\n");
//     streambuf *coutBuf = cout.rdbuf(output.rdbuf());
//     streambuf *cinBuf = cin.rdbuf(input.rdbuf());

//     practiceMode(1);

//     string result = output.str();
//     assert(result.find("Words Per Minute (WPM): ") != string::npos);
//     // assert(result.find("Accuracy:") != string::npos);

//     cin.rdbuf(cinBuf);
//     cout.rdbuf(coutBuf);
// }

// void testQuizWords() {
//     ostringstream output;
//     istringstream input("1\n3\nhello world\n");
//     streambuf *coutBuf = cout.rdbuf(output.rdbuf());
//     streambuf *cinBuf = cin.rdbuf(input.rdbuf());

//     quizMode(2);

//     string result = output.str();
//     assert(result.find("Results: ") != string::npos);
//     assert(result.find("Words Per Minute (WPM): ") != string::npos);

//     cin.rdbuf(cinBuf);
//     cout.rdbuf(coutBuf);
// }

// void testQuizParagraph() {
//     ostringstream output;
//     istringstream input("2\nhello world.\n");
//     streambuf *coutBuf = cout.rdbuf(output.rdbuf());
//     streambuf *cinBuf = cin.rdbuf(input.rdbuf());

//     quizMode(2);

//     string result = output.str();
//     assert(result.find("Results:") != string::npos);
//     assert(result.find("Accuracy:") != string::npos);

//     cin.rdbuf(cinBuf);
//     cout.rdbuf(coutBuf);
// }

// void testDivisionByZeroWPM() {
//     duration<double> zeroTime = seconds(0);
//     string text = "hello";
//     int wpm = calculateWPM(text, text, zeroTime);
//     assert(wpm > 0); // Should default to 1 minute
// }

// void testCaseSensitivityInAccuracy() {
//     string original = "Hello World";
//     string typed = "hello world";
//     assert(calculateAccuracy(toLowerCase(typed), toLowerCase(original)) == 100);
// }

// void testErrorHandlingForInvalidInput() {
//     ostringstream output;
//     istringstream input("invalid\n3\n3\n");
//     streambuf *coutBuf = cout.rdbuf(output.rdbuf());
//     streambuf *cinBuf = cin.rdbuf(input.rdbuf());

//     startApp();

//     string result = output.str();
//     assert(result.find("Invalid input. Please enter a number.") != string::npos);

//     cin.rdbuf(cinBuf);
//     cout.rdbuf(coutBuf);
// }

// void testRandomizationInPracticeAndQuiz() {
//     string firstWord = generateRandomWord(5);
//     string secondWord = generateRandomWord(5);
//     assert(firstWord != secondWord); // Ensure words are randomized
// }

// int main() {
//     testGenerateRandomWord();
//     testGenerateRandomParagraph();
//     testToLowerCase();
//     testCalculateAccuracy();
//     testCalculateWPM();
//     testPracticeWords();
//     testPracticeParagraph();
//     testQuizWords();
//     testQuizParagraph();
//     testDivisionByZeroWPM();
//     testCaseSensitivityInAccuracy();
//     testErrorHandlingForInvalidInput();
//     testRandomizationInPracticeAndQuiz();

//     cout << "All test cases passed!\n";
//     return 0;
// }

// =============

#include <iostream>
#include <sstream>
#include <cassert>
#include "Typing.cpp" // Assuming Typing.cpp contains the provided code

using namespace std;

void runTestCases() {
    // Test case 1: Generate random word
    string word = generateRandomWord(5);
    assert(word.length() == 5);

    // Test case 2: Generate random paragraph
    string paragraph = generateRandomParagraph(2, 8);
    size_t sentences = count(paragraph.begin(), paragraph.end(), '.');
    assert(sentences == 2);

    // Test case 3: Calculate accuracy
    string original = "Hello world";
    string typed = "Hello worlp"; // 90% correct
    int accuracy = calculateAccuracy(toLowerCase(typed), toLowerCase(original));
    assert(accuracy == 90);

    // Test case 4: Calculate WPM
    string typedText = "Hello world this is a test";
    duration<double> timeTaken = duration<double>(30); // 30 seconds
    int wpm = calculateWPM(typedText, typedText, timeTaken);
    assert(wpm == 10); // 10 words in 0.5 minutes

    // Test case 5: Practice Mode - Word Practice
    {
        istringstream input("1\n3\nHello world test\n");
        ostringstream output;
        streambuf* cinBackup = cin.rdbuf(input.rdbuf());
        streambuf* coutBackup = cout.rdbuf(output.rdbuf());

        practiceMode(1);

        cin.rdbuf(cinBackup);
        cout.rdbuf(coutBackup);

        assert(output.str().find("Type the following words:") != string::npos);
        assert(output.str().find("Words Per Minute (WPM): ")!=string::npos);
        assert(output.str().find("Practice complete!") != string::npos);
    }

    // Test case 6: Practice Mode - Paragraph Practice
    {
        istringstream input("2\nThis is a sample test paragraph.\n");
        ostringstream output;
        streambuf* cinBackup = cin.rdbuf(input.rdbuf());
        streambuf* coutBackup = cout.rdbuf(output.rdbuf());

        practiceMode(2);

        cin.rdbuf(cinBackup);
        cout.rdbuf(coutBackup);

        assert(output.str().find("Type the following paragraph:") != string::npos);
        assert(output.str().find("Words Per Minute (WPM): ")!=string::npos);
        assert(output.str().find("Practice complete!") != string::npos);
    }

    // Test case 7: Quiz Mode - Word Quiz
    {
        istringstream input("1\n3\nHello world test\n");
        ostringstream output;
        streambuf* cinBackup = cin.rdbuf(input.rdbuf());
        streambuf* coutBackup = cout.rdbuf(output.rdbuf());

        quizMode(1);

        cin.rdbuf(cinBackup);
        cout.rdbuf(coutBackup);

       assert(output.str().find("Type the following words:") != string::npos);
       assert(output.str().find("Results:") != string::npos);
       assert(output.str().find("Words Per Minute (WPM): ") != string::npos);
       assert(output.str().find("Accuracy: ") != string::npos);
    }

    // Test case 8: Invalid input handling
    {
        istringstream input("abc\n3\n1\n1\n3\n");
        ostringstream output;
        streambuf* cinBackup = cin.rdbuf(input.rdbuf());
        streambuf* coutBackup = cout.rdbuf(output.rdbuf());

        startApp();

        cin.rdbuf(cinBackup);
        cout.rdbuf(coutBackup);

        assert(output.str().find("Invalid input. Please enter a number.") != string::npos);
        assert(output.str().find("Thank you for using the Typing Speed App. Goodbye!") != string::npos);
    }
   
   {
     istringstream input("1\n3\n\n"); // Hard quiz -> Correct
    ostringstream output;
    streambuf *cinBuf = cin.rdbuf(input.rdbuf());
    streambuf *coutBuf = cout.rdbuf(output.rdbuf());

      quizMode(1);

    cin.rdbuf(cinBuf);
    cout.rdbuf(coutBuf);

    assert(output.str().find("Type the following words:") != string::npos);
    assert(output.str().find("No words typed. Returning to the menu.") != string::npos);
    cout << "test_quizFeedback passed!\n";
   }

    {
     istringstream input("1\n3\nHello Police\n"); // Hard quiz -> Correct
    ostringstream output;
    streambuf *cinBuf = cin.rdbuf(input.rdbuf());
    streambuf *coutBuf = cout.rdbuf(output.rdbuf());

      quizMode(1);

    cin.rdbuf(cinBuf);
    cout.rdbuf(coutBuf);

    assert(output.str().find("Type the following words:") != string::npos);
    assert(output.str().find("You need to improve your typing speed.") != string::npos);
    cout << "test_quizFeedback passed!\n";
   }
   
   {
     istringstream input("1\nabd\n2\n1\n2\nHello Police\n3\n3"); // Hard quiz -> Correct
    ostringstream output;
    streambuf *cinBuf = cin.rdbuf(input.rdbuf());
    streambuf *coutBuf = cout.rdbuf(output.rdbuf());

    startApp();

    cin.rdbuf(cinBuf);
    cout.rdbuf(coutBuf);
      
    assert(output.str().find("Invalid input. Please enter a valid difficulty level.") != string::npos);
    assert(output.str().find("Type the following words:") != string::npos);
    cout << "test_quizFeedback passed!\n";
   
   }
   {
     istringstream input("2\n3\n1\n2\nHello\n3\n3\n"); // Practice -> Difficulty: Hard -> Exit
    ostringstream output;
    streambuf *cinBuf = cin.rdbuf(input.rdbuf());
    streambuf *coutBuf = cout.rdbuf(output.rdbuf());

    startApp();

    cin.rdbuf(cinBuf);
    cout.rdbuf(coutBuf);

    assert(output.str().find("Select difficulty level") != string::npos);
    cout << "test_difficultyLevelLogic passed!\n";
   }

  


    cout << "All test cases passed!\n";
}

int main() {
    runTestCases();
    return 0;
}
