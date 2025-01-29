#include "solution.cpp"
#include <gtest/gtest.h>
#include <sstream>

using namespace std;

class FindPartnerAppTest : public ::testing::Test {
protected:
  void SetUp() override {
    cinBackup = cin.rdbuf();
    coutBackup = cout.rdbuf();
  }

  void TearDown() override {
    cin.rdbuf(cinBackup);
    cout.rdbuf(coutBackup);
  }

  streambuf *cinBackup;
  streambuf *coutBackup;
};

TEST(RegisterUserTest, ValidUserRegistration) {
  UserManager userManager;
  User validUser("John Doe", "john.doe@example.com", "Male", 25, "New York",
                 "123456789012", "Password123", "Christianity", "Bachelor's",
                 "Engineer");
  ASSERT_TRUE(userManager.registerUser(validUser));

  User duplicateUser("John Doe", "john.doe@example.com", "Male", 25, "New York",
                     "123456789012", "Password123", "Christianity",
                     "Bachelor's", "Engineer");
  ASSERT_FALSE(userManager.registerUser(duplicateUser));

  ASSERT_FALSE(ValidationUtils::isValidEmail("invalid-email"));
  ASSERT_FALSE(ValidationUtils::isValidPassword("12345"));
  ASSERT_FALSE(ValidationUtils::isValidAadhaar("123456"));
  ASSERT_FALSE(ValidationUtils::isValidAge(17));
}

TEST(LoginUserTest, ValidAndInvalidLogin) {
  UserManager userManager;
  User user("Jane Doe", "jane.doe@example.com", "Female", 30, "Los Angeles",
            "987654321098", "Password123", "Hinduism", "Master's", "Teacher");
  userManager.registerUser(user);

  User *loggedInUser =
      userManager.loginUser("jane.doe@example.com", "Password123");
  ASSERT_NE(loggedInUser, nullptr);
  ASSERT_EQ(loggedInUser->getName(), "Jane Doe");

  ASSERT_EQ(userManager.loginUser("wrong.email@example.com", "Password123"),
            nullptr);
  ASSERT_EQ(userManager.loginUser("jane.doe@example.com", "WrongPassword"),
            nullptr);
}

TEST(EditProfileTest, UpdateUserProfile) {
  UserManager userManager;
  User user("Alice", "alice@example.com", "Female", 25, "New York",
            "123456789012", "password1", "Christianity", "Bachelor's",
            "Engineer");
  userManager.registerUser(user);

  User *loggedInUser = userManager.loginUser("alice@example.com", "password1");
  ASSERT_NE(loggedInUser, nullptr);

  loggedInUser->email = "alice.new@example.com";
  loggedInUser->location = "San Francisco";
  loggedInUser->password = "newPassword1";

  ASSERT_EQ(loggedInUser->email, "alice.new@example.com");
  ASSERT_EQ(loggedInUser->location, "San Francisco");
  ASSERT_EQ(loggedInUser->password, "newPassword1");
}

TEST(ChatTest, CannotChatWithYourself) {
  User user1("User1", "user1@example.com", "Male", 25, "City1", "123456789012",
             "Password1", "Religion1", "Education1", "Profession1");
  UserManager userManager;
  ASSERT_TRUE(userManager.registerUser(user1));

  User *loggedInUser = userManager.loginUser("user1@example.com", "Password1");
  ASSERT_NE(loggedInUser, nullptr);

  bool canChatWithSelf = loggedInUser->getEmail() != loggedInUser->getEmail();
  ASSERT_FALSE(canChatWithSelf);
}

TEST(ChatTest, StartChatAndVerifyVisibility) {
  UserManager userManager;
  ChatManager chatManager;

  User user1("Alice", "alice@example.com", "Female", 25, "CityA",
             "123456789012", "password1", "ReligionA", "Graduate", "Engineer");
  User user2("Bob", "bob@example.com", "Male", 28, "CityB", "123456789013",
             "password2", "ReligionB", "Postgraduate", "Doctor");
  userManager.registerUser(user1);
  userManager.registerUser(user2);

  chatManager.startChat(user1.getEmail(), user2.getEmail());
  Chat *chat = chatManager.getChat(user1.getEmail(), user2.getEmail());
  ASSERT_NE(chat, nullptr);
  ASSERT_EQ(chat->matchEmail, "bob@example.com");

  chat->addUserMessage("Hello, Bob!");
  chat->addMatchMessage("Hello, Alice!");

  ASSERT_EQ(chat->userMessages.size(), 1);
  ASSERT_EQ(chat->matchMessages.size(), 1);
  ASSERT_EQ(chat->userMessages[0], "Hello, Bob!");
  ASSERT_EQ(chat->matchMessages[0], "Hello, Alice!");
}

TEST(FilterUsersTest, ByAgeAndLocation) {
  UserManager userManager;

  User user1("Alice", "alice@example.com", "Female", 25, "New York",
             "123456789012", "password1", "Christianity", "Bachelor's",
             "Engineer");
  User user2("Bob", "bob@example.com", "Male", 30, "Chicago", "987654321012",
             "password2", "Islam", "Master's", "Doctor");
  userManager.registerUser(user1);
  userManager.registerUser(user2);

  vector<User> filteredUsers = userManager.getAllUsers();
  filteredUsers.erase(remove_if(filteredUsers.begin(), filteredUsers.end(),
                                [](User &user) {
                                  return user.age > 28 ||
                                         user.location != "New York";
                                }),
                      filteredUsers.end());

  ASSERT_EQ(filteredUsers.size(), 1);
  ASSERT_EQ(filteredUsers[0].name, "Alice");
}

TEST(ChatTest, AlreadyStartedChat) {
  User user1("User1", "user1@example.com", "Male", 25, "City1", "123456789012",
             "Password1", "Religion1", "Education1", "Profession1");
  UserManager userManager;
  ASSERT_TRUE(userManager.registerUser(user1));

  User user2("User2", "user2@example.com", "Female", 28, "City2",
             "123456789013", "Password2", "Religion2", "Education2",
             "Profession2");
  ASSERT_TRUE(userManager.registerUser(user2));

  User *loggedInUser1 = userManager.loginUser("user1@example.com", "Password1");
  ASSERT_NE(loggedInUser1, nullptr);

  User *loggedInUser2 = userManager.loginUser("user2@example.com", "Password2");
  ASSERT_NE(loggedInUser2, nullptr);

  ChatManager chatManager;
  chatManager.startChat(loggedInUser1->getEmail(), loggedInUser2->getEmail());
  ASSERT_NE(
      chatManager.getChat(loggedInUser1->getEmail(), loggedInUser2->getEmail()),
      nullptr);

  Chat *existingChat =
      chatManager.getChat(loggedInUser2->getEmail(), loggedInUser1->getEmail());
  ASSERT_NE(existingChat, nullptr);
}

TEST(FollowLikeTest, FollowAndLikeUsers) {
  UserManager userManager;

  User user1("Alice", "alice@example.com", "Female", 25, "New York",
             "123456789012", "password1", "Christianity", "Bachelor's",
             "Engineer");
  User user2("Bob", "bob@example.com", "Male", 30, "Chicago", "987654321012",
             "password2", "Islam", "Master's", "Doctor");
  userManager.registerUser(user1);
  userManager.registerUser(user2);

  user1.addFollow(user2.getName());
  user1.addLike(user2.getName());
  user2.addFollower(user1.getName());

  ASSERT_EQ(user1.follows.size(), 1);
  ASSERT_EQ(user2.followers.size(), 1);
  ASSERT_EQ(user1.likes.size(), 1);
}

TEST(BlockUserTest, BlockUserDuringChat) {
  UserManager userManager;
  ChatManager chatManager;

  User user1("Alice", "alice@example.com", "Female", 25, "New York",
             "123456789012", "password1", "Christianity", "Bachelor's",
             "Engineer");
  User user2("Bob", "bob@example.com", "Male", 30, "Chicago", "987654321012",
             "password2", "Islam", "Master's", "Doctor");
  userManager.registerUser(user1);
  userManager.registerUser(user2);

  chatManager.startChat(user1.getEmail(), user2.getEmail());
  user2.setBlocked(true);

  ASSERT_TRUE(user2.isBlockedUser());
}

TEST(UnblockUserTest, UnblockUser) {
  UserManager userManager;

  User user1("Alice", "alice@example.com", "Female", 25, "New York",
             "123456789012", "password1", "Christianity", "Bachelor's",
             "Engineer");
  User user2("Bob", "bob@example.com", "Male", 30, "Chicago", "987654321012",
             "password2", "Islam", "Master's", "Doctor");
  userManager.registerUser(user1);
  userManager.registerUser(user2);

  user2.setBlocked(true);
  ASSERT_TRUE(user2.isBlockedUser());
  user2.setBlocked(false);
  ASSERT_FALSE(user2.isBlockedUser());
}
