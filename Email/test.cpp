#include <cassert>
#include <iostream>
#include <sstream>
#include "EmailWave.cpp" // Assuming your main implementation file is EmailWave.cpp

#include <cassert>
#include <iostream>

#include <iostream>
#include <iostream>


// Important an Email
void testEmailImportant() {
  // logged-in user and email sent
  loggedInUser = "validUser";
  users["validUser"] = "password123";
  inbox["validUser"].push_back(Email("validUser", "receiver@example.com",
                                     "Subject", "Body", "timestamp"));
  
  // Capture output stream to validate messages
    std::ostringstream output_stream;
    std::streambuf* original_cout = std::cout.rdbuf(output_stream.rdbuf());

  // view email and decide to important
  std::string input = "1\nno\nyes"; // no for archived and yes for the important
  std::istringstream input_stream(input);
  std::cin.rdbuf(input_stream.rdbuf());
  viewEmails(inbox[loggedInUser], "Inbox");

  // assert the email is moved to archived
  assert(important[loggedInUser].size() == 1);
  assert(inbox[loggedInUser].empty()); // Inbox should be empty now
  // Validate that the correct message was shown
    assert(output_stream.str().find("Email marked as Important..") != std::string::npos); // Check for important message

    // Restore original output stream
    std::cout.rdbuf(original_cout);
}

int main() {
  testEmailImportant();
  return 0;
}


// // Email Sending (Invalid Email Address)
// void emailSent() {
//   stringstream output_stream;
//   streambuf *old_cout = cout.rdbuf(output_stream.rdbuf());

//   // Registering valid users
//   string input = "validUser\nvalidUser@gmail.com\npassword123";
//   istringstream input_stream(input);
//   cin.rdbuf(input_stream.rdbuf());
//   registerUser();

//   loggedInUser = "validUser";
//   users["validUser"] = "password123";

//   input = "validUser2\nvalidUser2@gmail.com\npassword@23";
//   input_stream.str(input);
//   input_stream.clear();
//   cin.rdbuf(input_stream.rdbuf());
//   registerUser();

//   loggedInUser = "validUser";

//   // Compose email to an invalid email address
//   output_stream.str(""); // Clear previous output
//   input = "invalidEmail\nSubject Text\nBody of email\nyes\n";
//   input_stream.str(input);
//   input_stream.clear();
//   cin.rdbuf(input_stream.rdbuf());
//   composeEmail();
//   assert(output_stream.str().find(
//              "Error: Invalid email . Cannot send email.") !=
//          string::npos);

//   // Compose email to an unregistered email
//   output_stream.str(""); // Clear previous output
//   input = "unregistered@gmail.com\nSubject Text\nBody of email\nyes\n";
//   input_stream.str(input);
//   input_stream.clear();
//   cin.rdbuf(input_stream.rdbuf());
//   composeEmail();
//   assert(output_stream.str().find(
//              "Error: Email not registered. Cannot send email.") !=
//          string::npos);

//   // Compose email to a valid user
//   output_stream.str(""); // Clear previous output
//   input = "validUser2@gmail.com\nSubject Text\nBody of email\nyes\n";
//   input_stream.str(input);
//   input_stream.clear();
//   cin.rdbuf(input_stream.rdbuf());
//   composeEmail();
//   assert(output_stream.str().find("Email sent successfully.") != string::npos);
//   assert(inbox["validUser2"].size() == 1);

//   // Restore original cout
//   cout.rdbuf(old_cout);

//   cout << "All tests passed!" << endl;
// }

// int main() {
//   emailSent();
//   return 0;
// }

// // Important an Email
// void testEmailImportant() {
//   // logged-in user and email sent
//   loggedInUser = "validUser";
//   users["validUser"] = "password123";
//   inbox["validUser"].push_back(Email("validUser", "receiver@example.com",
//                                      "Subject", "Body", "timestamp"));
//    // Capture output stream to validate messages
//     std::ostringstream output_stream;
//     std::streambuf* original_cout = std::cout.rdbuf(output_stream.rdbuf());

//   // view email and decide to important
//   std::string input = "1\nno\nyes"; // no for archived and yes for the important
//   std::istringstream input_stream(input);
//   std::cin.rdbuf(input_stream.rdbuf());
//   viewEmails(inbox[loggedInUser], "Inbox");

//   // assert the email is moved to archived
//   assert(important[loggedInUser].size() == 1);
//   assert(inbox[loggedInUser].empty()); // Inbox should be empty now
//       assert(output_stream.str().find("Email marked as Important.") != std::string::npos); // Validate success message

// }

// int main() {
//   testEmailImportant();
//   return 0;
// }

// // Test case for profile deletion
// void testProfileDeletion() {
//     // Register a user
//     std::string input = "validUser\nvalid@example.com\npassword123"; // Register user
//     std::istringstream input_stream(input);
//     std::cin.rdbuf(input_stream.rdbuf());
//     registerUser();

//     // Logging in before deletion
//     loggedInUser = "validUser";
//     users["validUser"] = "password123";

//     // Capture output stream to validate messages
//     std::ostringstream output_stream;
//     std::streambuf* original_cout = std::cout.rdbuf(output_stream.rdbuf());

//     // Try to delete profile without confirmation
//     input = "no"; // Profile deletion canceled
//     std::istringstream input_stream_cancel(input);
//     std::cin.rdbuf(input_stream_cancel.rdbuf());
//     deleteProfile();

//     // Validate that profile is not deleted and correct message is shown
//     assert(users.find("validUser") != users.end());
//     assert(output_stream.str().find("Profile deletion canceled.") != std::string::npos); // Validate cancellation message

//     // Clear the output stream for next validation
//     output_stream.str("");
//     output_stream.clear();

//     // Try to delete profile with confirmation
//     input = "yes"; // Profile deletion confirmed
//     std::istringstream input_stream_confirm(input);
//     std::cin.rdbuf(input_stream_confirm.rdbuf());
//     deleteProfile();

//     // Assert that the profile is deleted
//     assert(users.find("validUser") == users.end()); // Profile should be deleted
//     assert(output_stream.str().find("Profile deleted successfully.") != std::string::npos); // Validate success message

//     // Restore original output stream
//     std::cout.rdbuf(original_cout);
// }

// int main() {
//     testProfileDeletion();
//     std::cout << "Profile deletion test passed." << std::endl;
//     return 0;
// }










// void testEditProfile() {
//     // Setup: Log in and initialize user data
//     loggedInUser = "validUser";
//     users["validUser"] = "password123";
//     emails["validUser"] = "valid@example.com";

//     // Capture output stream for validating error messages
//     std::ostringstream output_stream;
//     std::streambuf* original_cout = std::cout.rdbuf(output_stream.rdbuf());

//     // Test username edit with confirmation
//     {
//         std::string input = "1\nnewUser\ny\n"; // Select username edit, provide new username, confirm with 'y'
//         std::istringstream input_stream(input);
//         std::cin.rdbuf(input_stream.rdbuf());
//         editProfile();

//         // Assert username is updated
//         assert(users.find("validUser") == users.end()); // Old username should be removed
//         assert(users.find("newUser") != users.end());   // New username should exist
//         assert(loggedInUser == "newUser");              // Logged-in user should update
//     }

//     // Test invalid username edit with confirmation
//     {
//         output_stream.str(""); // Clear output stream
//         std::string input = "1\nab\ny\n"; // Provide invalid username (less than 3 characters)
//         std::istringstream input_stream(input);
//         std::cin.rdbuf(input_stream.rdbuf());
//         editProfile();

//         // Assert username is not updated
//         assert(users.find("newUser") != users.end()); // Username should remain unchanged
//         assert(loggedInUser == "newUser");           // Logged-in user should remain unchanged

//         // Validate error message
//         assert(output_stream.str().find("Username must be at least 3 characters long.") != std::string::npos);
//     }

//     // Test password edit with confirmation
//     {
//         std::string input = "3\nnewPasswor@123\ny\n"; // Select password edit, provide new password, confirm with 'y'
//         std::istringstream input_stream(input);
//         std::cin.rdbuf(input_stream.rdbuf());
//         editProfile();

//         // Assert password is updated
//         assert(users["newUser"] == "newPasswor@123"); // New password should be saved
//     }

//     // Test password edit with invalid password
//     {
//         output_stream.str(""); // Clear output stream
//         std::string input = "3\nshort\ny\n"; // Provide invalid password
//         std::istringstream input_stream(input);
//         std::cin.rdbuf(input_stream.rdbuf());
//         editProfile();

//         // Assert password is not updated
//         assert(users["newUser"] == "newPasswor@123"); // Password should remain unchanged

//         // Validate error message
//         assert(output_stream.str().find("Password must be at least 8 characters long and include at least one special character.") != std::string::npos);
//     }

//     // Test email edit with confirmation
//     {
//         std::string input = "2\nnewemail@example.com\ny\n"; // Select email edit, provide new email, confirm with 'y'
//         std::istringstream input_stream(input);
//         std::cin.rdbuf(input_stream.rdbuf());
//         editProfile();

//         // Assert email is updated
//         assert(emails["newUser"] == "newemail@example.com"); // Email should be updated
//     }

//     // Test email edit with invalid email format
//     {
//         output_stream.str(""); // Clear output stream
//         std::string input = "2\ninvalidemail\ny\n"; // Provide invalid email
//         std::istringstream input_stream(input);
//         std::cin.rdbuf(input_stream.rdbuf());
//         editProfile();

//         // Assert email is not updated
//         assert(emails["newUser"] == "newemail@example.com"); // Email should remain unchanged

//         // Validate error message
//         assert(output_stream.str().find("Invalid email format.") != std::string::npos);
//     }

//     // Restore original std::cout buffer
//     std::cout.rdbuf(original_cout);
// }

// int main() {
//     testEditProfile();
//     std::cout << "Profile edit test passed.\n";
//     return 0;
// }

// #include <cassert>
// #include <iostream>
// #include <sstream>
// #include <vector>
// #include "EmailWave.cpp" // Assuming your main implementation file is EmailWave.cpp

// void testDeleteEmail() {
//     // Setup: Initialize user data and emails
//     loggedInUser = "validUser";
//     inbox["validUser"].push_back(Email("sender1@example.com", "validUser", "Subject 1", "Body 1", "timestamp1"));
//     inbox["validUser"].push_back(Email("sender2@example.com", "validUser", "Subject 2", "Body 2", "timestamp2"));
//     sent["validUser"].push_back(Email("validUser", "recipient1@example.com", "Subject 3", "Body 3", "timestamp3"));
//     archived["validUser"].push_back(Email("sender3@example.com", "validUser", "Subject 4", "Body 4", "timestamp4"));

//     // Redirect std::cout to capture output
//     std::ostringstream output_stream;
//     std::streambuf* old_cout = std::cout.rdbuf(output_stream.rdbuf());

//     // Test deleting an email from Inbox with confirmation
//     {
//         std::string input = "1\n1\nyes\n"; // Select Inbox, choose the first email, confirm with 'yes'
//         std::istringstream input_stream(input);
//         std::cin.rdbuf(input_stream.rdbuf());
//         deleteEmail();

//         // Assert email is deleted from Inbox
//         assert(inbox["validUser"].size() == 1); // One email should remain
//         assert(output_stream.str().find("Email deleted successfully.") != std::string::npos);

//         // Clear output stream for next test
//         output_stream.str("");
//         output_stream.clear();
//     }

//     // Test deleting an email from Sent without confirmation
//     {
//         std::string input = "2\n1\nno\n"; // Select Sent, choose the first email, decline with 'no'
//         std::istringstream input_stream(input);
//         std::cin.rdbuf(input_stream.rdbuf());
//         deleteEmail();

//         // Assert email is not deleted from Sent
//         assert(sent["validUser"].size() == 1); // Email should remain unchanged
//         assert(output_stream.str().find("Email deletion canceled.") != std::string::npos);

//         // Clear output stream for next test
//         output_stream.str("");
//         output_stream.clear();
//     }

//     // Test attempting to delete from an empty folder
//     {
//         inbox["validUser"].clear(); // Empty the Inbox
//         std::string input = "1\n"; // Select Inbox
//         std::istringstream input_stream(input);
//         std::cin.rdbuf(input_stream.rdbuf());
//         deleteEmail();

//         // Assert no action was taken
//         assert(inbox["validUser"].empty()); // Inbox should remain empty
//         assert(output_stream.str().find("No emails in this folder.") != std::string::npos);

//         // Clear output stream for next test
//         output_stream.str("");
//         output_stream.clear();
//     }

//     // Test invalid folder choice
//     {
//         std::string input = "4\n"; // Select invalid folder
//         std::istringstream input_stream(input);
//         std::cin.rdbuf(input_stream.rdbuf());
//         deleteEmail();

//         // No state change expected, verify existing folder sizes
//         assert(sent["validUser"].size() == 1);
//         assert(archived["validUser"].size() == 1);
//         assert(output_stream.str().find("Invalid option.") != std::string::npos);

//         // Clear output stream for next test
//         output_stream.str("");
//         output_stream.clear();
//     }

//     // Test invalid email number
//     {
//         std::string input = "3\n5\n"; // Select Archived, choose invalid email number
//         std::istringstream input_stream(input);
//         std::cin.rdbuf(input_stream.rdbuf());
//         deleteEmail();

//         // Assert no email was deleted
//         assert(archived["validUser"].size() == 1);
//         assert(output_stream.str().find("Invalid email number.") != std::string::npos);

//         // Clear output stream for next test
//         output_stream.str("");
//         output_stream.clear();
//     }

//     // Restore std::cout
//     std::cout.rdbuf(old_cout);
// }

// int main() {
//     testDeleteEmail();
//     std::cout << "Delete email test passed.\n";
//     return 0;
// }






// #include <cassert>
// #include <iostream>
// #include <sstream> // For input string stream
// #include "EmailWave.cpp"

// // Test cases for email sending
// void emailSent() {
//     stringstream output_stream;
//     streambuf *old_cout = cout.rdbuf(output_stream.rdbuf());

//     // Registering valid users
//     string input = "validUser\nvalidUser@gmail.com\npassword123";
//     istringstream input_stream(input);
//     cin.rdbuf(input_stream.rdbuf());
//     registerUser();

//     loggedInUser = "validUser";
//     users["validUser"] = "password123";

//     input = "validUser2\nvalidUser2@gmail.com\npassword@23";
//     input_stream.str(input);
//     input_stream.clear();
//     cin.rdbuf(input_stream.rdbuf());
//     registerUser();

//     loggedInUser = "validUser";

//     // Compose email to an invalid email address
//     output_stream.str("");  // Clear previous output
//     input = "invalidEmail\nSubject Text\nBody of email\nyes\n";
//     input_stream.str(input);
//     input_stream.clear();
//     cin.rdbuf(input_stream.rdbuf());
//     composeEmail();
//     assert(output_stream.str().find("Error: Invalid email format. Cannot send email.") != string::npos);

//     // Compose email to an unregistered email
//     output_stream.str("");  // Clear previous output
//     input = "unregistered@gmail.com\nSubject Text\nBody of email\nyes\n";
//     input_stream.str(input);
//     input_stream.clear();
//     cin.rdbuf(input_stream.rdbuf());
//     composeEmail();
//     assert(output_stream.str().find("Error: Email not registered. Cannot send email.") != string::npos);

//     // Compose email to a valid user
//     output_stream.str("");  // Clear previous output
//     input = "validUser2@gmail.com\nSubject Text\nBody of email\nyes\n";
//     input_stream.str(input);
//     input_stream.clear();
//     cin.rdbuf(input_stream.rdbuf());
//     composeEmail();
//     assert(output_stream.str().find("Email sent successfully.") != string::npos);
//     assert(inbox["validUser2"].size() == 1);

//     // Restore original cout
//     cout.rdbuf(old_cout);

//     cout << "All tests passed!" << endl;
// }

// int main() {
//     emailSent();
//     return 0;
// }




// // Test cases
// void testRegistrationValidation() {
//   stringstream output_stream;
//   streambuf *old_cout = cout.rdbuf(output_stream.rdbuf());

//   // Test invalid username
//   string input = "AB\nvalid@example.com\nValid@123";
//   istringstream input_stream(input);
//   cin.rdbuf(input_stream.rdbuf());
//   registerUser();
//   assert(output_stream.str().find("Username must be at least 3 characters long.") != string::npos);

//   // Test invalid email
//   output_stream.str(""); // Clear previous output
//   input = "ValidUser\ninvalid-email\nValid@123";
//   input_stream.str(input);
//   input_stream.clear();
//   cin.rdbuf(input_stream.rdbuf());
//   registerUser();
//   assert(output_stream.str().find("Invalid email format.") != string::npos);

//   // Test invalid password
//   output_stream.str(""); // Clear previous output
//   input = "ValidUser\nvalid@example.com\npassword";
//   input_stream.str(input);
//   input_stream.clear();
//   cin.rdbuf(input_stream.rdbuf());
//   registerUser();
//   assert(output_stream.str().find("Password must be at least 8 characters long and include at least one special character.") != string::npos);

//   // Test valid registration
//   output_stream.str(""); // Clear previous output
//   input = "NewUser\nnewuser@example.com\nValid@1234";
//   input_stream.str(input);
//   input_stream.clear();
//   cin.rdbuf(input_stream.rdbuf());
//   registerUser();
//   assert(output_stream.str().find("Registration successful. You can now login.") != string::npos);
//   assert(users.find("NewUser") != users.end());
//   assert(emails.find("NewUser") != emails.end());

//   // Restore original cout
//   cout.rdbuf(old_cout);

//   cout << "All tests passed!" << endl;
// }

// int main() {
//   testRegistrationValidation();
//   return 0;
// }
