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

  // Constructor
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

  // Getters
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

  // Default constructor
  Chat() {}

  // Parameterized constructor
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
  // Register user
  bool registerUser(User user) {
    if (users.find(user.getEmail()) != users.end()) {
      return false;
    }
    users[user.getEmail()] = user;
    return true;
  }

  // Login user
  User *loginUser(string email, string password) {
    auto it = users.find(email);
    if (it != users.end() && it->second.password == password) {
      return &it->second;
    }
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
    auto it = users.find(email);
    return it != users.end() ? &it->second : nullptr;
  }
};

// ChatManager Class
class ChatManager {
private:
  unordered_map<string, unordered_map<string, Chat>> chats;

public:
  // Start Chat
  void startChat(string userEmail, string matchEmail) {
    chats[userEmail][matchEmail] = Chat(matchEmail);
    chats[matchEmail][userEmail] = Chat(userEmail);
  }

  // Get Chat of user and match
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
    if (email.empty())
      return false;
    regex pattern(R"(^(.+)@(.+)$)");
    return regex_match(email, pattern);
  }

  static bool isValidPassword(string password) {
    if (password.length() < 6)
      return false;
    bool hasLetter = false, hasDigit = false;
    for (char c : password) {
      if (isalpha(c))
        hasLetter = true;
      if (isdigit(c))
        hasDigit = true;
    }
    return hasLetter && hasDigit;
  }

  // Validation of Age
  static bool isValidAge(int age) { return age >= 18 && age <= 100; }

  static bool isValidAadhaar(string aadhaar) {
    return aadhaar.length() == 12 &&
           all_of(aadhaar.begin(), aadhaar.end(), ::isdigit);
  }

  // Validation for nonempty field
  static bool isNotEmpty(string str) {
    return !str.empty() && str.find_first_not_of(' ') != string::npos;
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
    while (true) {
      cout << "\n--- FindPartner App ---\n";
      cout << "1. Login\n2. Register\n3. Exit\n";
      cout << "Choose an option: ";
      int choice;
      cin >> choice;
      cin.ignore();
      switch (choice) {
      case 1:
        login();
        break;
      case 2:
        registerUser();
        break;
      case 3:
        cout << "Exiting the application. Goodbye!\n";
        return;
      default:
        cout << "Invalid option. Please try again.\n";
      }
    }
  }

  // Register method
  void registerUser() {
    string name, email, password, gender, location, aadhaar, religion,
        highestEducation, profession;
    int age;

    cout << "Enter Name: ";
    getline(cin, name);
    cout << "Enter Email: ";
    getline(cin, email);
    if (!ValidationUtils::isValidEmail(email)) {
      cout << "Invalid email format.\n";
      return;
    }
    cout << "Enter Password: ";
    getline(cin, password);
    if (!ValidationUtils::isValidPassword(password)) {
      cout << "Password must be at least 6 characters and contain letters and "
              "digits.\n";
      return;
    }
    cout << "Enter Gender: ";
    getline(cin, gender);
    cout << "Enter Age: ";
    cin >> age;
    cin.ignore();
    if (!ValidationUtils::isValidAge(age)) {
      cout << "Age must be between 18 and 100.\n";
      return;
    }
    cout << "Enter Location: ";
    getline(cin, location);
    cout << "Enter Aadhaar Number: ";
    getline(cin, aadhaar);
    if (!ValidationUtils::isValidAadhaar(aadhaar)) {
      cout << "Aadhaar must be a 12-digit number.\n";
      return;
    }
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

  // Dashboard after login
  void afterLogin() {
    while (true) {
      cout << "\n--- User Menu ---\n";
      cout << "1. View Profile\n2. Your Match\n3. Chat with Matches\n4. Report "
              "User\n5. Logout\n";
      cout << "Choose an option: ";
      int choice;
      cin >> choice;
      cin.ignore();
      switch (choice) {
      case 1:
        viewProfile();
        break;
      case 2:
        yourMatch();
        break;
      case 3:
        chatWithMatches();
        break;
      case 4:
        reportUser();
        break;
      case 5:
        loggedInUser = nullptr;
        cout << "Logged out successfully.\n";
        return;
      default:
        cout << "Invalid option. Please try again.\n";
      }
    }
  }

  // View Profile with editing
  void viewProfile() {
    cout << "\n--- Your Profile ---\n";
    cout << loggedInUser->getDetails() << endl;
    cout << "Followed Users: " << loggedInUser->follows.size() << endl;
    cout << "Followers: " << loggedInUser->followers.size() << endl;
    cout << "Likes: " << loggedInUser->likes.size() << endl;

    cout << "Do you want to see detailed lists of Follows, Followers, and "
            "Likes? (yes/no): ";
    string choice1;
    getline(cin, choice1);
    if (choice1 == "yes") {
      cout << "Follows: ";
      for (const auto &follow : loggedInUser->follows) {
        cout << follow << " ";
      }
      cout << endl;

      cout << "Followers: ";
      for (const auto &follower : loggedInUser->followers) {
        cout << follower << " ";
      }
      cout << endl;

      cout << "Likes: ";
      for (const auto &like : loggedInUser->likes) {
        cout << like << " ";
      }
      cout << endl;
    }

    cout << "Do you want to edit your details? (yes/no): ";
    string choice;
    getline(cin, choice);
    if (choice == "yes") {
      cout << "Enter new Email (or press Enter to skip): ";
      string email;
      getline(cin, email);
      if (ValidationUtils::isValidEmail(email)) {
        loggedInUser->email = email;
      }

      cout << "Enter new Location (or press Enter to skip): ";
      string location;
      getline(cin, location);
      if (ValidationUtils::isNotEmpty(location)) {
        loggedInUser->location = location;
      }

      cout << "Enter new Password (or press Enter to skip): ";
      string password;
      getline(cin, password);
      if (ValidationUtils::isValidPassword(password)) {
        loggedInUser->password = password;
      }

      cout << "Profile updated successfully!\n";
    }
  }

  // Your Match Find
  void yourMatch() {
    cout << "\n--- Your Match ---\n";
    cout << "Do you want to apply filters? (yes/no): ";
    string filterChoice;
    getline(cin, filterChoice);

    vector<User> matchList;
    for (const auto &user : userManager.getAllUsers()) {
      if (user.getEmail() != loggedInUser->getEmail() &&
          !user.isBlockedUser()) {
        matchList.push_back(user);
      }
    }

    if (filterChoice == "yes") {
      cout << "Enter Gender to filter (or press Enter to skip): ";
      string genderFilter;
      getline(cin, genderFilter);
      cout << "Enter Age Minimum (or press Enter to skip): ";
      string ageMinStr;
      getline(cin, ageMinStr);
      cout << "Enter Age Maximum (or press Enter to skip): ";
      string ageMaxStr;
      getline(cin, ageMaxStr);
      int ageMin =
          ageMinStr.empty() ? std::numeric_limits<int>::min() : stoi(ageMinStr);
      int ageMax =
          ageMaxStr.empty() ? std::numeric_limits<int>::max() : stoi(ageMaxStr);

      matchList.erase(remove_if(matchList.begin(), matchList.end(),
                                [&](User &user) {
                                  return (!genderFilter.empty() &&
                                          user.gender != genderFilter) ||
                                         user.age < ageMin || user.age > ageMax;
                                }),
                      matchList.end());
    }

    if (matchList.empty()) {
      cout << "No matches found.\n";
      return;
    }

    for (size_t i = 0; i < matchList.size(); i++) {
      User &user = matchList[i];
      cout << (i + 1) << ". " << user.getName() << " (" << user.age << ")\n";
    }

    cout << "Enter the number to view details or 0 to go back: ";
    int choice;
    cin >> choice;
    cin.ignore();
    if (choice > 0 && choice <= static_cast<int>(matchList.size())) {
    User selectedUser = matchList[choice - 1];
    cout << "\n--- User Details ---\n";
    cout << selectedUser.getDetails() << endl;

    cout << "Do you want to follow this user? (yes/no): ";
    string followChoice;
    getline(cin, followChoice);
    if (followChoice == "yes") {
        loggedInUser->addFollow(selectedUser.getEmail());
        selectedUser.addFollower(loggedInUser->getEmail());
        cout << "You are now following " << selectedUser.getName() << ".\n";
    }

    cout << "Do you want to like this user? (yes/no): ";
    string likeChoice;
    getline(cin, likeChoice);
    if (likeChoice == "yes") {
        loggedInUser->addLike(selectedUser.getEmail());
        cout << "You liked " << selectedUser.getName() << ".\n";
    }

    cout << "Do you want to start a chat with this user? (yes/no): ";
    string startChat;
    getline(cin, startChat);
    if (startChat == "yes") {
        chatManager.startChat(loggedInUser->getEmail(),
                              selectedUser.getEmail());
        cout << "Chat started with " << selectedUser.getName() << ".\n";
    }
}

  }

  void chatWithMatches() {
    cout << "\n--- Chat with Matches ---\n";
    auto userChats = chatManager.getUserChats(loggedInUser->getEmail());
    if (userChats->empty()) {
      cout << "No chats found.\n";
      return;
    }

    vector<string> matchEmails;
    for (const auto &pair : *userChats) {
      matchEmails.push_back(pair.first);
    }

    for (size_t i = 0; i < matchEmails.size(); i++) {
      User *user = userManager.getUserByEmail(matchEmails[i]);
      if (user->isBlockedUser() || loggedInUser->isBlockedUser()) {
        cout << (i + 1) << ". " << user->getName() << " (" << user->age
             << ") - This user is blocked.\n";
      } else {
        cout << (i + 1) << ". " << user->getName() << " (" << user->age
             << ")\n";
      }
    }

    cout << "Enter the number to chat or 0 to go back: ";
    int choice;
    cin >> choice;
    cin.ignore();
    if (choice > 0 && choice <= static_cast<int>(matchEmails.size())) {
    string matchEmail = matchEmails[choice - 1];
    User *match = userManager.getUserByEmail(matchEmail);
    if (match->isBlockedUser() || loggedInUser->isBlockedUser()) {
        cout << "This user is blocked. You cannot chat with them.\n";
        return;
    }

    Chat *chat = chatManager.getChat(loggedInUser->getEmail(), matchEmail);
    chat->displayChat(loggedInUser->getName(), match->getName());
    cout << "Type 'exit' to stop chatting.\n";
    while (true) {
        cout << loggedInUser->getName() << ": ";
        string message;
        getline(cin, message);
        if (message == "exit")
            break;
        chat->addUserMessage(message);
        Chat *matchChat =
            chatManager.getChat(matchEmail, loggedInUser->getEmail());
        matchChat->addMatchMessage(message);
    }
}

  }

  void reportUser() {
    cout << "\n--- Report User ---\n";
    auto userChats = chatManager.getUserChats(loggedInUser->getEmail());
    if (userChats->empty()) {
      cout << "No users to report.\n";
      return;
    }

    vector<string> matchEmails;
    for (const auto &pair : *userChats) {
      matchEmails.push_back(pair.first);
    }

    for (size_t i = 0; i < matchEmails.size(); i++) {
      User *user = userManager.getUserByEmail(matchEmails[i]);
      cout << (i + 1) << ". " << user->getName() << " (" << user->age << ")\n";
    }

    cout << "Enter the number to report/block or 0 to go back: ";
    int choice;
    cin >> choice;
    cin.ignore();
    if (choice > 0 && choice <= static_cast<int>(matchEmails.size())) {
    string matchEmail = matchEmails[choice - 1];
    User *user = userManager.getUserByEmail(matchEmail);
    if (!user) {
        cout << "User not found.\n";
        return;
    }
    user->setBlocked(true);
    cout << "User " << user->getName() << " has been reported and blocked.\n";
}

  }
};