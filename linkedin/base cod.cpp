#include <algorithm>
#include <iostream>
#include <limits>
#include <regex>
#include <string>
#include <unordered_map>
#include <vector>

using namespace std;

// User Class
class User {
public:
  string name, email, gender, location, aadhaar, password, religion,
      highestEducation, profession;
  int age;
  bool isBlocked;
  vector<string> follows;
  vector<string> followers;
  vector<string> likes;

  User()
      : name(""), email(""), gender(""), location(""), aadhaar(""),
        password(""), religion(""), highestEducation(""), profession(""),
        age(0), isBlocked(false) {}

  User(string name, string email, string gender, int age, string location,
       string aadhaar, string password, string religion,
       string highestEducation, string profession) {
    this->name = name;
    this->email = email;
    this->gender = gender;
    this->age = age;
    this->location = location;
    this->aadhaar = aadhaar;
    this->password = password;
    this->religion = religion;
    this->highestEducation = highestEducation;
    this->profession = profession;
    this->isBlocked = false;
  }

  string getEmail() const { return email; }

  string getName() { return name; }

  bool isBlockedUser() const { return isBlocked; }

  void setBlocked(bool blocked) { isBlocked = blocked; }

  void addFollower(string followerEmail) { followers.push_back(followerEmail); }

  void addFollow(string followEmail) { follows.push_back(followEmail); }

  void addLike(string likedEmail) { likes.push_back(likedEmail); }

  string getDetails() {
    return "Name: " + name + "\nEmail: " + email + "\nGender: " + gender +
           "\nAge: " + to_string(age) + "\nLocation: " + location +
           "\nReligion: " + religion +
           "\nHighest Education: " + highestEducation +
           "\nProfession: " + profession;
  }
};

// Chat Class
class Chat {
public:
  string matchEmail;
  vector<string> userMessages;
  vector<string> matchMessages;

  Chat() {}

  Chat(string matchEmail) { this->matchEmail = matchEmail; }

  void addUserMessage(string message) { userMessages.push_back(message); }

  void addMatchMessage(string message) { matchMessages.push_back(message); }

  void displayChat(string userName, string matchName) {
    cout << "\nChat History with " << matchName << ":\n";
    for (size_t i = 0; i < max(userMessages.size(), matchMessages.size());
         i++) {
      if (i < userMessages.size()) {
        cout << userName << ": " << userMessages[i] << endl;
      }
      if (i < matchMessages.size()) {
        cout << matchName << ": " << matchMessages[i] << endl;
      }
    }
  }
};

// UserManager Class
class UserManager {
private:
  unordered_map<string, User> users;

public:
  bool registerUser(User user) {
    if (users.find(user.getEmail()) != users.end()) {
      return false;
    }
    users[user.getEmail()] = user;
    return true;
  }

  User *loginUser(string email, string password) {
    // Implement the logic for login validation with match and mismatch password and email here
    return nullptr;
  }

  vector<User> getAllUsers() {
    vector<User> userList;
    for (const auto &pair : users) {
      userList.push_back(pair.second);
    }
    return userList;
  }

  User *getUserByEmail(string email) {
    // Implement the logic to retrieve a user by email here
    return nullptr;
  }
};

// ChatManager Class
class ChatManager {
private:
  unordered_map<string, unordered_map<string, Chat>> chats;

public:
  void startChat(string userEmail, string matchEmail) {
    // Implement the logic to prevent a user from starting a chat with themselves here
    // Implement the logic to check if a chat already exists and display an appropriate message here
  }

  Chat *getChat(string userEmail, string matchEmail) {
    return &chats[userEmail][matchEmail];
  }

  unordered_map<string, Chat> *getUserChats(string userEmail) {
    return &chats[userEmail];
  }
};

// ValidationUtils Class
class ValidationUtils {
public:
  static bool isValidEmail(string email) {
    // Implement the logic for validating email format here
    return false;
  }

  static bool isValidPassword(string password) {
    // Implement the logic for validating password complexity here
    return false;
  }

  static bool isValidAge(int age) {
    // Implement the logic for validating age range here
    return false;
  }

  static bool isValidAadhaar(string aadhaar) {
    // Implement the logic for validating Aadhaar format here
    return false;
  }

  static bool isNotEmpty(string str) {
    // Implement the logic for checking non-empty strings here
    return false;
  }
};

// FindPartner Class (Main App Logic)
class FindPartner {
private:
  UserManager userManager;
  ChatManager chatManager;
  User *loggedInUser = nullptr;

public:
  void start() {
    // Implement the main menu logic here
  }

  void registerUser() {
    // Implement user registration with i/p validation here

        string name, email, password, gender, location, aadhaar, religion,
        highestEducation, profession;
    int age;

    cout << "Enter Name: ";
    getline(cin, name);
    cout << "Enter Email: ";
    getline(cin, email);
    cout << "Enter Password: ";
    getline(cin, password);
    
    cout << "Enter Gender: ";
    getline(cin, gender);
    cout << "Enter Age: ";
    cin >> age;
    cin.ignore();
  
    cout << "Enter Location: ";
    getline(cin, location);
    cout << "Enter Aadhaar Number: ";
    getline(cin, aadhaar);
  
    cout << "Enter Religion: ";
    getline(cin, religion);
    cout << "Enter Highest Education: ";
    getline(cin, highestEducation);
    cout << "Enter Profession: ";
    getline(cin, profession);

    User user(name, email, gender, age, location, aadhaar, password, religion,
              highestEducation, profession);
    bool success = userManager.registerUser(user);
    if (success) {
      cout << "Registration successful!\n";
    } else {
      cout << "User already exists with this email.\n";
    }
  }

  // Login Method
  void login() {
    string email, password;
    cout << "Enter Email: ";
    getline(cin, email);
    cout << "Enter Password: ";
    getline(cin, password);

    loggedInUser = userManager.loginUser(email, password);
    if (loggedInUser) {
      cout << "Login successful! Welcome, " << loggedInUser->getName() << "!\n";
      afterLogin();
    } else {
      cout << "Invalid email or password. Please try again.\n";
    }
  }

  void login() {
    string email, password;
    cout << "Enter Email: ";
    getline(cin, email);
    cout << "Enter Password: ";
    getline(cin, password);

    if (loggedInUser) {
          // Implement login Validation process 
      afterLogin();
    } else {
      cout << "Invalid email or password. Please try again.\n";
    }
  
  }

  void afterLogin() {
    // Implement the after-login dashboard menu logic here
  }

  void viewProfile() {
    // Implement the logic for viewing and editing profile here
  }

  void yourMatch() {
    // Implement the logic for filtering users by age and gender here
  }

  void chatWithMatches() {
    // Implement the chat logic between two users here
  }

  void reportUser() {
    // Implement the logic for reporting/blocking and unblocking a user here
  }
};

int main() {
  FindPartner app;
  app.start();
  return 0;
}
