#include <ctime>
#include <iostream>
#include <limits>
#include <map>
#include <regex>
#include <string>
#include <vector>

using namespace std;
// class email
class Email {
public:
  string sender;
  string receiver;
  string subject;
  string body;
  string timestamp;

  Email(string sender, string receiver, string subject, string body,
        string timestamp)
      : sender(sender), receiver(receiver), subject(subject), body(body),
        timestamp(timestamp) {}

  string toString() {
    return "From: " + sender + "\nTo: " + receiver + "\nSubject: " + subject +
           "\nBody: " + body + "\nTimestamp: " + timestamp;
  }
};

map<string, string> users;            // username -> password
map<string, string> emails;           // username -> email address
map<string, vector<Email>> inbox;     // username -> inbox emails
map<string, vector<Email>> sent;      // username -> sent emails
map<string, vector<Email>> archived;  // username -> archived emails
map<string, vector<Email>> important; // username -> important emails
string loggedInUser;

void validateInput(int &choice);
void login();
void registerUser();
void userDashboard();
void editProfile();
void deleteProfile();
void viewProfile();
void logout();
void composeEmail();
void deleteEmail();
void viewEmails(vector<Email> &emails, const string &folder);

// validation email
bool isValidEmail(const string &email) {
  regex emailRegex(R"((\w+)(\.{0,1})(\w*)@(\w+)\.(\w+))");
  return regex_match(email, emailRegex);
}

// validation for password
bool isValidPassword(const string &password) {
  return password.length() >= 8 &&
         regex_search(password, regex("[^a-zA-Z0-9]"));
}

// validation for i/p
void validateInput(int &choice) {
  while (cin.fail()) {
    cin.clear();
    cin.ignore(numeric_limits<streamsize>::max(), '\n');
    cout << "Invalid input. Please enter a valid number: ";
    cin >> choice;
  }
}

// menu
int startApp() {
  while (true) {
    cout << "Welcome to EmailWave!\n";
    cout << "1. Login\n2. Register\n3. Exit\nChoose an option: ";
    int choice;
    cin >> choice;
    validateInput(choice);

    switch (choice) {
    case 1:
      login();
      break;
    case 2:
      registerUser();
      break;
    case 3:
      cout << "Exiting EmailWave. Goodbye!" << endl;
      return 0;
    default:
      cout << "Invalid option. Try again." << endl;
    }
  }
}

// login function
void login() {
  cout << "Enter username: ";
  string username;
  cin >> username;
  cout << "Enter password: ";
  string password;
  cin >> password;

  if (users.find(username) != users.end() && users[username] == password) {
    loggedInUser = username;
    cout << "Login successful. Welcome, " << username << "!" << endl;
    userDashboard();
  } else {
    cout << "Invalid username or password." << endl;
  }
}

// register user
void registerUser() {
  cout << "Enter username (min 3 characters): ";
  string username;
  cin >> username;
  if (username.length() < 3) {
    cout << "Username must be at least 3 characters long." << endl;
    return;
  }

  cout << "Enter email: ";
  string email;
  cin >> email;
  if (!isValidEmail(email)) {
    cout << "Invalid email format." << endl;
    return;
  }

  cout << "Enter password (min 8 characters, including at least one special character): ";
  string password;
  cin >> password;
  if (!isValidPassword(password)) {
    cout << "Password must be at least 8 characters long and include at least "
            "one special character."
         << endl;
    return;
  }

  if (users.find(username) != users.end()) {
    cout << "Username already exists. Try another." << endl;
  } else {
    users[username] = password;
    emails[username] = email;
    inbox[username] = vector<Email>();
    sent[username] = vector<Email>();
    archived[username] = vector<Email>();
    cout << "Registration successful. You can now login." << endl;
  }
}

// userdashboard
void userDashboard() {
  while (!loggedInUser.empty()) {
    cout << "\nUser Dashboard:" << endl;
    cout << "1. Edit Profile\n2. Delete Profile\n3. View Profile\n4. "
            "Logout\n5. Compose Email\n6. Inbox\n7. Sent\n8. Archived\n9. "
            "Important\n10. Delete Email\nChoose an option: ";
    int choice;
    cin >> choice;
    validateInput(choice);

    switch (choice) {
    case 1:
      editProfile();
      break;
    case 2:
      deleteProfile();
      break;
    case 3:
      viewProfile();
      break;
    case 4:
      logout();
      break;
    case 5:
      composeEmail();
      break;
    case 6:
      viewEmails(inbox[loggedInUser], "Inbox");
      break;
    case 7:
      viewEmails(sent[loggedInUser], "Sent");
      break;
    case 8:
      viewEmails(archived[loggedInUser], "Archived");
      break;
    case 9:
      viewEmails(important[loggedInUser], "Important");
      break;
    case 10:
      deleteEmail();
      break;
    default:
      cout << "Invalid option. Try again." << endl;
    }
  }
}

// edit profile
void editProfile() {
    cout << "Edit Profile:\n1. Edit Username\n2. Edit Email\n3. Edit Password\nChoose an option: ";
    int choice;
    cin >> choice;
    validateInput(choice);

    switch (choice) {
    case 1: {
        cout << "Enter new username (min 3 characters): ";
        string newUsername;
        cin >> newUsername;
        if (newUsername.length() < 3) {
            cout << "Username must be at least 3 characters long." << endl;
            return;
        }
        string oldUsername = loggedInUser;
        cout << "Current Username: " << oldUsername << "\nNew Username: " << newUsername << "\nConfirm changes? (y/n): ";
        char confirm;
        cin >> confirm;
        if (confirm == 'y' || confirm == 'Y') {
            users[newUsername] = users[oldUsername];
            users.erase(oldUsername);
            loggedInUser = newUsername;
            cout << "Username updated successfully." << endl;
        } else {
            cout << "Changes discarded." << endl;
        }
        break;
    }
    case 2: {
        cout << "Enter new email: ";
        string newEmail;
        cin >> newEmail;
        if (!isValidEmail(newEmail)) {
            cout << "Invalid email format." << endl;
            return;
        }
        string oldEmail = emails[loggedInUser];
        cout << "Current Email: " << oldEmail << "\nNew Email: " << newEmail << "\nConfirm changes? (y/n): ";
        char confirm;
        cin >> confirm;
        if (confirm == 'y' || confirm == 'Y') {
            emails[loggedInUser] = newEmail;
            cout << "Email updated successfully." << endl;
        } else {
            cout << "Changes discarded." << endl;
        }
        break;
    }
    case 3: {
        cout << "Enter new password (min 8 characters, including at least one special character): ";
        string newPassword;
        cin >> newPassword;
        if (!isValidPassword(newPassword)) {
            cout << "Password must be at least 8 characters long and include at least one special character." << endl;
            return;
        }
        cout << "New Password entered.\nConfirm changes? (y/n): ";
        char confirm;
        cin >> confirm;
        if (confirm == 'y' || confirm == 'Y') {
            users[loggedInUser] = newPassword;
            cout << "Password updated successfully." << endl;
        } else {
            cout << "Changes discarded." << endl;
        }
        break;
    }
    default:
        cout << "Invalid option." << endl;
    }
}

// delete profile
void deleteProfile() {
  cout << "Are you sure you want to delete your profile? . (yes/no): ";
  string confirmation;
  cin >> confirmation;

  if (confirmation == "yes") {
    users.erase(loggedInUser);
    emails.erase(loggedInUser);
    inbox.erase(loggedInUser);
    sent.erase(loggedInUser);
    archived.erase(loggedInUser);
    important.erase(loggedInUser);
    cout << "Profile deleted successfully." << endl;
    loggedInUser.clear();
  } else {
    cout << "Profile deletion canceled." << endl;
  }
}

// viewprofile
void viewProfile() {
  cout << "Username: " << loggedInUser << endl;
  cout << "Email: " << emails[loggedInUser] << endl;
}

// logout
void logout() {
  cout << "Logged out successfully." << endl;
  loggedInUser.clear();
}

// composeEmial
void composeEmail() {
  cout << "Compose Email:" << endl;
  cout << "From (default): " << loggedInUser << endl;
  cout << "To (enter recipient's email): ";
  string receiverEmail;
  cin >> receiverEmail;

  // Validate that the entered "To" field is a valid email format
  if (!isValidEmail(receiverEmail)) {
    cout << "Error: Invalid email format. Cannot send email." << endl;
    return;
  }

  // Check if the email belongs to any registered user
  string receiverUsername = "";
  for (const auto &user : emails) {
    if (user.second == receiverEmail) {
      receiverUsername = user.first; // Find the corresponding username
      break;
    }
  }

  if (receiverUsername.empty()) {
    cout << "Error: Email not registered. Cannot send email." << endl;
    return;
  }

  cin.ignore(); // Consume newline left in the input buffer
  cout << "Subject: ";
  string subject;
  getline(cin, subject);
  cout << "Body: ";
  string body;
  getline(cin, body);

  time_t now = time(0);
  string timestamp = ctime(&now);
  timestamp.pop_back(); // Remove trailing newline

  cout << "Confirm to send? (yes/no): ";
  string confirmation;
  cin >> confirmation;

  if (confirmation == "yes") {
    Email email(loggedInUser, receiverUsername, subject, body, timestamp);
    sent[loggedInUser].push_back(email);      // Add to sender's "sent" folder
    inbox[receiverUsername].push_back(email); // Add to receiver's "inbox"
    cout << "Email sent successfully." << endl;
  } else {
    cout << "Email not sent." << endl;
  }
}
// viewemails
void viewEmails(vector<Email> &emails, const string &folder) {
  if (emails.empty()) {
    cout << folder << " is empty." << endl;
    return;
  }

  cout << folder << ":" << endl;
  for (size_t i = 0; i < emails.size(); ++i) {
    cout << (i + 1) << ". " << emails[i].toString() << endl;
  }

  int choice;
  bool validChoice = false;

  // Keep prompting the user until they enter a valid choice
  while (!validChoice) {
    cout << "Enter the number of the email to view details or 0 to exit: ";
    cin >> choice;

    // Validate the input
    if (choice == 0 || (choice > 0 && choice <= emails.size())) {
      validChoice = true;
    } else {
      cout << "Email not exist. Enter a valid email number." << endl;
    }
  }

  if (choice > 0 && choice <= emails.size()) {
    cout << emails[choice - 1].toString() << endl;

    if (folder != "Archived") {
      cout << "Do you want to archive this email? (yes/no): ";
      string archiveConfirmation;
      cin >> archiveConfirmation;

      if (archiveConfirmation == "yes") {
        archived[loggedInUser].push_back(emails[choice - 1]);
        emails.erase(emails.begin() + (choice - 1));
        cout << "Email archived." << endl;
      }
    }

    cout << "Do you want to mark this email as Important? (yes/no): ";
    string importantConfirmation;
    cin >> importantConfirmation;

    if (importantConfirmation == "yes") {
      important[loggedInUser].push_back(emails[choice - 1]);
      emails.erase(emails.begin() + (choice - 1));
      cout << "Email marked as Important.." << endl;
    }
  }
}

void deleteEmail() {
  // Display all emails in the inbox, sent, and archived
  cout << "\nChoose the folder to delete email from:\n";
  cout << "1. Inbox\n2. Sent\n3. Archived\nChoose an option: ";
  int folderChoice;
  cin >> folderChoice;
  validateInput(folderChoice);

  vector<Email> *selectedFolder = nullptr;

  switch (folderChoice) {
  case 1:
    selectedFolder = &inbox[loggedInUser];
    break;
  case 2:
    selectedFolder = &sent[loggedInUser];
    break;
  case 3:
    selectedFolder = &archived[loggedInUser];
    break;
  default:
    cout << "Invalid option." << endl;
    return;
  }

  // If the selected folder is empty, return
  if (selectedFolder->empty()) {
    cout << "No emails in this folder." << endl;
    return;
  }

  // Display all emails in the selected folder
  cout << "Emails in the folder:\n";
  for (size_t i = 0; i < selectedFolder->size(); ++i) {
    cout << (i + 1) << ". " << (*selectedFolder)[i].toString() << endl;
  }

  // Ask the user to choose an email to delete
  cout << "Enter the number of the email you want to delete: ";
  int emailNumber;
  cin >> emailNumber;
  validateInput(emailNumber);

  if (emailNumber > 0 && emailNumber <= selectedFolder->size()) {
    // Display confirmation prompt
    cout << "Are you sure you want to delete this email? (yes/no): ";
    string confirmation;
    cin >> confirmation;

    if (confirmation == "yes" || confirmation == "Yes") {
      selectedFolder->erase(selectedFolder->begin() + (emailNumber - 1));
      cout << "Email deleted successfully." << endl;
    } else {
      cout << "Email deletion canceled." << endl;
    }
  } else {
    cout << "Invalid email number." << endl;
  }
}
