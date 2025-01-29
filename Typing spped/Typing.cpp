#include <iostream>
#include <string>
#include <vector>
#include <chrono>
#include <algorithm>
#include <cstdlib>
#include <ctime>
#include <cctype>
#include <limits>

using namespace std;
using namespace chrono;

// Forward declarations
string generateRandomWord(int length);
string generateRandomParagraph(int sentences, int wordsPerSentence);
string toLowerCase(const string &str);
int calculateAccuracy(const string &typed, const string &original);
int calculateWPM(const string &typedText, const string &originalText, chrono::duration<double> timeTaken);
void practiceMode(int difficulty);
void quizMode(int difficulty);
int startApp();


// Generate random word of given length
string generateRandomWord(int length) {
    string word;
    for (int i = 0; i < length; ++i) {
        word += 'a' + rand() % 26;
    }
    return word;
}

// Generate random paragraph with given sentence and word counts
string generateRandomParagraph(int sentences, int wordsPerSentence) {
    string paragraph;
    for (int i = 0; i < sentences; ++i) {
        for (int j = 0; j < wordsPerSentence; ++j) {
            paragraph += generateRandomWord(4 + rand() % 7) + " ";
        }
        paragraph.back() = '.';
        paragraph += " ";
    }
    return paragraph;
}

// Convert string to lowercase
string toLowerCase(const string &str) {
    string result;
    for (char c : str) {
        result += tolower(c);
    }
    return result;
}

// Function to calculate typing accuracy
int calculateAccuracy(const string &typed, const string &original) {
    int correct = 0;
    for (size_t i = 0; i < min(typed.size(), original.size()); ++i) {
        if (typed[i] == original[i]) correct++;
    }
    return (correct * 100) / original.size();
}

// Function to calculate typing speed (WPM)
int calculateWPM(const string &typedText, const string &originalText, duration<double> timeTaken) {
    int wordCount = count(originalText.begin(), originalText.end(), ' ') + 1;
    double timeInMinutes = timeTaken.count() / 60.0;
    if (timeInMinutes == 0) timeInMinutes = 1.0; // Avoid division by zero
    return static_cast<int>((typedText.size() / 5.0) / timeInMinutes);
}

// Practice Mode
void practiceMode(int difficulty) {
    int choice;
    cout << "\nDo you want to practice words (1) or paragraphs (2)? ";
    cin >> choice;
    cin.ignore(); // Clear the buffer

    if (choice == 1) {
        int wordCount;
        cout << "\nHow many words do you want to practice? ";
        cin >> wordCount;
        cin.ignore();

         vector<string> randomWords;
        string originalText;

        for (int i = 0; i < wordCount; ++i) {
            string word = generateRandomWord(4 + rand() % 7);
            randomWords.push_back(word);
            originalText += word + " ";
        }

        cout << "\nType the following words:\n" << originalText << "\n";

        string userInput;
        auto startTime = high_resolution_clock::now();
        getline(cin, userInput);
        auto endTime = high_resolution_clock::now();
        if (userInput.empty()) {
            cout << "No words typed. Returning to the menu.\n";
            return;
        }


        duration<double> timeTaken = endTime - startTime;
        int wpm = calculateWPM(userInput, originalText, timeTaken);

        cout << "\nWords Per Minute (WPM): " << wpm << "\n";
        cout << "\nPractice complete! Returning to the main menu.\n";
    } 
    else if (choice == 2) {
        int sentences = difficulty == 1 ? 2 : difficulty == 2 ? 5 : 10;
        string randomParagraph = generateRandomParagraph(sentences, 8);

        cout << "\nType the following paragraph:\n" << randomParagraph << "\n";

        string userInput;
        auto startTime = high_resolution_clock::now();
        getline(cin, userInput);
        auto endTime = high_resolution_clock::now();
        if (userInput.empty()) {
            cout << "No words typed. Returning to the menu.\n";
            return;
        }


        duration<double> timeTaken = endTime - startTime;
        int wpm = calculateWPM(userInput, randomParagraph, timeTaken);

        cout << "\nWords Per Minute (WPM): " << wpm << "\n";
        cout << "\nPractice complete! Returning to the main menu.\n";
    }
}

// Quiz Mode
void quizMode(int difficulty) {
   
    int choice;
    cout << "\nDo you want to take a quiz on words (1) or paragraphs (2)? ";
    cin >> choice;
    cin.ignore(); // Clear the buffer

    if (choice == 1) {
        int wordCount;
        cout << "\nHow many words do you want in the quiz? ";
        cin >> wordCount;
        cin.ignore();

        vector<string> randomWords;
        string originalText;

         // Set the word length based on the difficulty
        int wordLength = difficulty == 1 ? 4 : difficulty == 2 ? 6 : 8;

        for (int i = 0; i < wordCount; ++i) {
            string word = generateRandomWord(wordLength);
            randomWords.push_back(word);
            originalText += word + " ";
        }

        cout << "\nType the following words:\n" << originalText << "\n";

        string userInput;
        
        auto startTime = high_resolution_clock::now();
        getline(cin, userInput);
        auto endTime = high_resolution_clock::now();
        if (userInput.empty()) {
            cout << "No words typed. Returning to the menu.\n";
            return;
        }


        duration<double> timeTaken = endTime - startTime;
        int accuracy = calculateAccuracy(toLowerCase(userInput), toLowerCase(originalText));
        int wpm = calculateWPM(userInput, originalText, timeTaken);

        // Display result based on accuracy
        string ans;
         if (accuracy < 50) {
            ans = "You need to improve your typing speed.";
        } else if (accuracy == 50) {
            ans = "Your typing speed is average.";
        } else if (accuracy > 50 && accuracy < 100) {
            ans = "Your typing speed is good.";
        } else if (accuracy == 100) {
            ans = "Yeah, Hooray! You did it!";
        }
        cout << "\nResults: " << ans<< "\n";
        cout << "Words Per Minute (WPM): " << wpm << "\n";
        cout << "Accuracy: " << accuracy << "%\n";

       
    } else if (choice == 2) {
        int sentences = difficulty == 1 ? 2 : difficulty == 2 ? 5 : 10;
        string randomParagraph = generateRandomParagraph(sentences, 8);

        cout << "\nType the following paragraph:\n" << randomParagraph << "\n";

        string userInput;
        auto startTime = high_resolution_clock::now();
        getline(cin, userInput);
        auto endTime = high_resolution_clock::now();
        if (userInput.empty()) {
            cout << "No words typed. Returning to the menu.\n";
            return;
        }


        duration<double> timeTaken = endTime - startTime;
        int accuracy = calculateAccuracy(toLowerCase(userInput), toLowerCase(randomParagraph));
        int wpm = calculateWPM(userInput, randomParagraph, timeTaken);

        // Display result based on accuracy
        string ans;
         if (accuracy < 50) {
            ans = "You need to improve your typing speed.\n";
        } else if (accuracy == 50) {
            ans = "Your typing speed is average.\n";
        } else if (accuracy > 50 && accuracy < 100) {
            ans = "Your typing speed is good.\n";
        } else if (accuracy == 100) {
            ans = "Yeah, Hooray! You did it!\n";
        }
        cout << "\nResults:"<< ans<< "\n";
        cout << "Words Per Minute (WPM): " << wpm << "\n";
        cout << "Accuracy: " << accuracy << "%\n";

       
    } else {
        cout << "\nInvalid choice. Returning to the main menu.\n";
    }
}

// Main function
int startApp() {
    srand(static_cast<unsigned int>(time(0)));
    int choice;

    do {
        cout << "\n--- Typing Speed App ---\n";
        cout << "1. Practice\n2. Start Quiz\n3. Exit\n";
        cout << "Enter your choice: ";
        cin >> choice;

        if (cin.fail()) {
            cout << "Invalid input. Please enter a number.\n";
            cin.clear();
            cin.ignore(numeric_limits<streamsize>::max(), '\n');
            continue;
        }

        int difficulty;
        do {
            cout << "\nSelect difficulty level (1 = Easy, 2 = Medium, 3 = Hard): ";
            if (!(cin >> difficulty) || difficulty < 1 || difficulty > 3) {
                cout << "Invalid input. Please enter a valid difficulty level.\n";
                cin.clear();
                cin.ignore(numeric_limits<streamsize>::max(), '\n');
            } else {
                break;
            }
        } while (true);

        switch (choice) {
            case 1:
                practiceMode(difficulty);
                break;
            case 2:
                quizMode(difficulty);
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
