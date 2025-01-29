#include <iostream>
#include <string>
#include <vector>
#include <chrono>
#include <algorithm>
#include <cstdlib>
#include <ctime>

using namespace std;
using namespace chrono;

// Sample words and paragraphs
vector<string> words = {"apple", "banana", "orange", "grape", "pineapple", "mango", "strawberry", "cherry", "watermelon", "blueberry"};
string paragraph = "Typing speed is essential for improving productivity. Practicing daily helps achieve this goal.";

// Function to calculate typing speed
int calculateWPM(const string &typedText, const string &originalText, duration<double> timeTaken) {
    int wordCount = count(originalText.begin(), originalText.end(), ' ') + 1;
    double timeInMinutes = timeTaken.count() / 60.0;
    if (timeInMinutes == 0) timeInMinutes = 1.0; // Avoid division by zero
    return static_cast<int>((typedText.size() / 5.0) / timeInMinutes);
}

// Function to display practice or quiz options
void practiceMode(const string &mode) {
    int choice;
    cout << "\nDo you want to " << mode << " words (1) or paragraphs (2)? ";
    cin >> choice;
    cin.ignore(); // Clear newline character from the buffer

    if (choice == 1) {
        // Words mode
        random_shuffle(words.begin(), words.end());
        string wordSet = "";

        auto startTime = high_resolution_clock::now();
        for (int i = 0; i < 10; ++i) {
            cout << "\nType the following words: " << words[i] << "\n";
            string userInput;
            getline(cin, userInput);

            wordSet += words[i] + " ";
        }
        auto endTime = high_resolution_clock::now();

        duration<double> timeTaken = endTime - startTime;
        int wpm = calculateWPM(wordSet, wordSet, timeTaken);
        cout << "\nYou typed at a speed of " << wpm << " WPM!\n";

    } else if (choice == 2) {
        // Paragraph mode
        cout << "\nType the following paragraph:\n" << paragraph << "\n";
        string userInput;
        auto startTime = high_resolution_clock::now();
        getline(cin, userInput);
        auto endTime = high_resolution_clock::now();

        duration<double> timeTaken = endTime - startTime;
        int wpm = calculateWPM(userInput, paragraph, timeTaken);
        cout << "\nYou typed at a speed of " << wpm << " WPM!\n";
    } else {
        cout << "\nInvalid choice. Returning to main menu.\n";
    }
}
void quizMode(const string &mode) {
    int choice;
    cout << "\nDo you want to " << mode << " words (1) or paragraphs (2)? ";
    cin >> choice;
    cin.ignore(); // Clear newline character from the buffer

    if (choice == 1) {
        // Words mode
        random_shuffle(words.begin(), words.end());
        string wordSet = "";

        auto startTime = high_resolution_clock::now();
        for (int i = 0; i < 10; ++i) {
            cout << "\nType the following words: " << words[i] << "\n";
            string userInput;
            getline(cin, userInput);

           
            wordSet += words[i] + " ";
        }
        auto endTime = high_resolution_clock::now();

        duration<double> timeTaken = endTime - startTime;
        int wpm = calculateWPM(wordSet, wordSet, timeTaken);
        cout << "\nYou typed at a speed of " << wpm << " WPM!\n";

    } else if (choice == 2) {
        // Paragraph mode
        cout << "\nType the following paragraph:\n" << paragraph << "\n";
        string userInput;
        auto startTime = high_resolution_clock::now();
        getline(cin, userInput);
        auto endTime = high_resolution_clock::now();

        duration<double> timeTaken = endTime - startTime;
        int wpm = calculateWPM(userInput, paragraph, timeTaken);
        cout << "\nYou typed at a speed of " << wpm << " WPM!\n";
    } else {
        cout << "\nInvalid choice. Returning to main menu.\n";
    }
}
int startApp() {
    srand(static_cast<unsigned int>(time(0)));
    int choice;

    do {
        cout << "\n--- Typing Speed App ---\n";
        cout << "1. Practice\n2. Start Quiz\n3. Exit\n";
        cout << "Enter your choice: ";
        cin >> choice;

        switch (choice) {
            case 1:
                practiceMode("practice");
                break;
            case 2:
                quizMode("quiz");
                break;
            case 3:
                cout << "\nThank you for using the Typing Speed App. Goodbye!\n";
                break;
            default:
                cout << "\nInvalid choice. Please try again.\n";
        }

    } while (choice != 3);

    return 0;
}