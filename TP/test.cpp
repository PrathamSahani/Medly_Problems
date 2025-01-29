#include <cassert>
#include <iostream>
#include <sstream>
#include <algorithm>
#include "Typing.cpp"

// Generate random word/para, calculate accuracy and WPM
void runTestCases() {
  // case 1: Check predefined word list size
  assert(predefinedWords.size() == 50);

  // case 2: Generate random paragraph (using predefined words)
  string paragraph;
  int sentences = 2;  // Simulating an easy difficulty level (2 sentences)
  for (int i = 0; i < sentences; ++i) {
    for (int j = 0; j < 8; ++j) {
      paragraph += predefinedWords[j % predefinedWords.size()] + " ";
    }
    paragraph.back() = '.'; // Add period to end the sentence
    paragraph += " ";
  }
  size_t sentenceCount = count(paragraph.begin(), paragraph.end(), '.');
  assert(sentenceCount == 2);

  // case 3: Calculate accuracy
  string original = "hello world";
  string typed = "hello worlp"; // 90% correct
  int accuracy = calculateAccuracy(toLowerCase(typed), toLowerCase(original));
  assert(accuracy == 90);

  // case 4: Calculate WPM
  string typedText = "hello world this is a test";
  duration<double> timeTaken = duration<double>(30); // 30 seconds
  int wpm = calculateWPM(typedText, typedText, timeTaken);
  assert(wpm == 10); // 10 words in 0.5 minutes
  
}

int main() {
  // Replace with your test!
  runTestCases();
  return 0;
}
