const assert = require('assert');
const { createFile,viewFiles,sharedFiles,viewLogs, deleteFile,  receiveFiles, shareFile,  updateFile,  register, viewProfile, login,User,  logout, logs, loggedInUser,logAction,  users, userFiles } = require('./sec'); // Adjust the import as needed

async function testCreateFile() {
    console.log("Running createFile test cases...");

    // Setup - Register and Login a user
    await register("testUser", "test@example.com", "password123");
    await login("testUser", "password123");

    // Test Case 1: Successful file creation (Public)
    let result = await createFile("MyFile", "txt", "This is a test file.", false);
    assert.strictEqual(result, "File Created!");
    assert.strictEqual(userFiles["testUser"].length, 1);
    
    // Test Case 2: Successful file creation (Private with Password)
    result = await createFile("SecureFile", "pdf", "Sensitive data.", true, "secure123");
    assert.strictEqual(result, "File Created!");
    assert.strictEqual(userFiles["testUser"].length, 2);
    
    // Test Case 3: Missing Title
    result = await createFile("", "txt", "Description", false);
    assert.strictEqual(result, "All file fields must be filled.");

    // Test Case 4: Missing Type
    result = await createFile("Title", "", "Description", false);
    assert.strictEqual(result, "All file fields must be filled.");

    // Test Case 5: Missing Description
    result = await createFile("Title", "txt", "", false);
    assert.strictEqual(result, "All file fields must be filled.");

    // Test Case 6: Private file without password
    result = await createFile("PrivateFile", "doc", "Confidential", true);
    assert.strictEqual(result, "Password is required for private files.");

    // Test Case 7: Attempting to create a file without logging in
    await logout();
    result = await createFile("OrphanFile", "txt", "No owner.", false);
    assert.strictEqual(result, "No user logged in.");
    
    console.log("All test cases for createFile passed successfully!");
}

testCreateFile();



async function testRegister() {

 // Clear users before tests
 users.length = 0; 

 // Test: Missing fields
 assert.strictEqual(await register("", "test@example.com", "password123"), "All fields are required.");
 assert.strictEqual(await register("testUser", "", "password123"), "All fields are required.");
 assert.strictEqual(await register("testUser", "test@example.com", ""), "All fields are required.");

 // Test: Invalid email format
 assert.strictEqual(await register("testUser", "invalid-email", "password123"), "Invalid email format.");

 // Test: Successful registration
 assert.strictEqual(await register("testUser", "test@example.com", "password123"), "Registration Successful!");

 // Test: Duplicate email
 assert.strictEqual(await register("anotherUser", "test@example.com", "password456"), "Email already exists.");

 console.log("All test cases passed!");


}
testRegister();


function testLogAction() {
    // Clear logs before tests
    logs.length = 0;

    // Test: Log an action when no user is logged in
    logAction("System maintenance");
    assert.strictEqual(logs.length, 1, "Log entry should be added.");
    assert.strictEqual(logs[0].user, "System", "Action should be logged under 'System'.");
    assert.strictEqual(logs[0].action, "System maintenance", "Action should match.");

    // Simulate a logged-in user
    let loggedInUser = null;
    loggedInUser = new User("testUser", "test@example.com", "password123");
    console.log("New loggedInUser:", loggedInUser);  // Debugging Line

    // Test: Log an action by a logged-in user
    logAction("User updated profile");
    console.log("Logs after action:", logs);  // Debugging Line

    assert.strictEqual(logs.length, 2, "Log entry should be added.");
    assert.strictEqual(logs[1].action, "User updated profile", "Action should match.");

    console.log("All logAction test cases passed!");
}

testLogAction();


async function testViewProfile() {
    // Clear users before tests
    users.length = 0;
    let loggedInUser = null;

    // Test: No user logged in
    assert.strictEqual(await viewProfile(), "No user logged in.");

    // Register and log in a test user
    await register("testUser", "test@example.com", "password123");
    await login("testUser", "password123");

    // Test: View profile details
    assert.strictEqual(await viewProfile(), "Username: testUser, Email: test@example.com, Role: user");

    // Test: Edit email - invalid format
    assert.strictEqual(await viewProfile("invalid-email"), "Invalid email format.");

    // Test: Edit email - duplicate email
    await register("anotherUser", "duplicate@example.com", "password456");
    assert.strictEqual(await viewProfile("duplicate@example.com"), "Email already exists.");

    // Test: Edit email - successful update
    assert.strictEqual(await viewProfile("newemail@example.com"), "Profile Updated!");
    assert.strictEqual(await viewProfile(), "Username: testUser, Email: newemail@example.com, Role: user");

    // Test: Delete profile - successful deletion
    assert.strictEqual(await viewProfile(null, true), "Profile Deleted!");
    assert.strictEqual(await viewProfile(), "No user logged in.");

    console.log("All test cases for viewProfile passed!");
}

testViewProfile();



async function testUpdateFile() {
    // Clear users and files before tests
    users.length = 0;
    Object.keys(userFiles).forEach(key => delete userFiles[key]);
    let loggedInUser = null;

    // Register and log in a user
    await register("testUser", "test@example.com", "password123");
    await login("testUser", "password123");

    // Test: No user logged in
    await logout();
    assert.strictEqual(await updateFile(0, "Updated Description"), "No user logged in.");
    await login("testUser", "password123");

    // Test: No files available
    assert.strictEqual(await updateFile(0, "Updated Description"), "Invalid file index.");

    // Create a file for testing
    await createFile("Test File", "txt", "Original Description", false);
    
    // Test: Invalid file index
    assert.strictEqual(await updateFile(-1, "New Description"), "Invalid file index.");
    assert.strictEqual(await updateFile(5, "New Description"), "Invalid file index.");

    // Test: Successful file update
    assert.strictEqual(await updateFile(0, "Updated Description"), "File Updated!");
    
    // Verify the update
    const updatedFile = userFiles["testUser"][0];
    assert.strictEqual(updatedFile.description, "Updated Description");
    assert.strictEqual(updatedFile.version, 2);
    assert.strictEqual(updatedFile.history.length, 1);
    assert.strictEqual(updatedFile.history[0].description, "Original Description");

    console.log("All test cases passed!");
}

testUpdateFile();


async function testViewFiles() {
    // Clear users and files before tests
    users.length = 0;
    userFiles.length = 0;
    sharedFiles.length = 0;
    let loggedInUser = null;

    // Register and log in a test user
    await register("testUser", "test@example.com", "password123");
    await login("testUser", "password123");

    // Test: No files available
    assert.strictEqual(await viewFiles(0), "No files available.");

    // Create public and private files
    await createFile("Public File", "txt", "This is a public file.", false);
    await createFile("Private File", "doc", "This is a private file.", true, "secret123");

    // Test: Invalid file index
    assert.strictEqual(await viewFiles(-1), "Invalid file index.");
    assert.strictEqual(await viewFiles(10), "Invalid file index.");

    // Test: View public file
    assert.strictEqual(await viewFiles(0), "Title: Public File, Type: txt, Description: This is a public file., Version: 1");

    // Test: View private file without password
    assert.strictEqual(await viewFiles(1), "Incorrect Password.");

    // Test: View private file with incorrect password
    assert.strictEqual(await viewFiles(1, "wrongpassword"), "Incorrect Password.");

    // Test: View private file with correct password
    assert.strictEqual(await viewFiles(1, "secret123"), "Title: Private File, Type: doc, Description: This is a private file., Version: 1");

    console.log("All test cases for viewFiles passed!");
}

testViewFiles();





async function testShareFile() {

    // Clear users and files before tests
    users.length = 0;
    Object.keys(userFiles).forEach(key => delete userFiles[key]);
    Object.keys(sharedFiles).forEach(key => delete sharedFiles[key]);

    // Register users
    await register("user1", "user1@example.com", "password123");
    await register("user2", "user2@example.com", "password456");

    // Login as user1
    await login("user1", "password123");

    // Test: Sharing without files
    assert.strictEqual(await shareFile(0, "user2"), "Invalid file index.");

    // Create a file
    await createFile("Test File", "txt", "This is a test file.", false);

    // Test: Sharing with an invalid index
    assert.strictEqual(await shareFile(1, "user2"), "Invalid file index.");

    // Test: Sharing with a non-existent user
    assert.strictEqual(await shareFile(0, "nonExistentUser"), "Receiver not found.");

    // Test: Successful file sharing
    assert.strictEqual(await shareFile(0, "user2"), "File Shared Successfully!");

    // Logout user1 and login as user2
    await logout();
    await login("user2", "password456");

    // Test: Check received files
    assert.strictEqual(await receiveFiles(), "Received Files: Test File");

    console.log("All test cases passed!");

}
testShareFile();



async function testReceiveFiles() {

    // Clear previous data
    users.length = 0;
    Object.keys(sharedFiles).forEach(key => delete sharedFiles[key]);

    // Test: No user logged in
   let loggedInUser = null;
    assert.strictEqual(await receiveFiles(), "No user logged in.");

    // Setup users
    await register("sender", "sender@example.com", "password123");
    await register("receiver", "receiver@example.com", "password456");

    // Log in sender and create a file
    await login("sender", "password123");
    await createFile("Test File", "txt", "This is a test file.", false);

    // Log in receiver and check shared files (should be empty)
    await login("receiver", "password456");
    assert.strictEqual(await receiveFiles(), "No shared files available.");

    // Log in sender and share the file
    await login("sender", "password123");
    assert.strictEqual(await shareFile(0, "receiver"), "File Shared Successfully!");

    // Log in receiver and check shared files again
    await login("receiver", "password456");
    assert.strictEqual(await receiveFiles(), "Received Files: Test File");

    console.log("All test cases passed!");
}

testReceiveFiles();


async function testViewLogs() {
    // Clear logs and users before tests
    logs.length = 0;
    users.length = 0;
    let loggedInUser = null;

    // Test: Access denied for non-admin users
    await register("normalUser", "user@example.com", "password123", "user");
    await login("normalUser", "password123");
    assert.strictEqual(await viewLogs(), "Access Denied.");

    // Test: Access denied when no user is logged in
    await logout();
    assert.strictEqual(await viewLogs(), "Access Denied.");

    // Test: Admin can view logs
    await register("adminUser", "admin@example.com", "adminPass", "admin");
    await login("adminUser", "adminPass");
    await register("user1", "user1@example.com", "pass123");
    await login("user1", "pass123");
    await logout();
    await login("adminUser", "adminPass");

    const logsOutput = await viewLogs();
    assert(logsOutput.includes("User registered: adminUser"));
    assert(logsOutput.includes("User logged in."));
    assert(logsOutput.includes("User registered: user1"));
    assert(logsOutput.includes("User logged out."));

    console.log("All test cases for viewLogs passed!");
}

testViewLogs();



async function testDeleteFile() {

    // Clear users and files before tests
    users.length = 0;
    userFiles.length = 0;
    sharedFiles.length = 0;
    let loggedInUser = null;

    // Register and login a user
    await register("testUser", "test@example.com", "password123");
    await login("testUser", "password123");

    // Test: No files available to delete
    assert.strictEqual(await deleteFile(0), "Invalid file index.");

    // Create some files
    await createFile("File1", "txt", "This is file 1", false);
    await createFile("File2", "doc", "This is file 2", false);
    await createFile("File3", "pdf", "This is file 3", false);

    // Test: Invalid index (negative)
    assert.strictEqual(await deleteFile(-1), "Invalid file index.");

    // Test: Invalid index (out of range)
    assert.strictEqual(await deleteFile(5), "Invalid file index.");

    // Test: Successful file deletion
    assert.strictEqual(await deleteFile(1), "File Deleted!");

    // Ensure file list is updated correctly
    assert.strictEqual(userFiles["testUser"].length, 2); // Should have 2 files remaining

    // Test: Delete all remaining files
    assert.strictEqual(await deleteFile(0), "File Deleted!");
    assert.strictEqual(await deleteFile(0), "File Deleted!"); // Index 0 again because the list shifts

    // Test: No files left to delete
    assert.strictEqual(await deleteFile(0), "Invalid file index.");

    console.log("All deleteFile test cases passed!");
}

testDeleteFile();



async function testMFA() {
    const user = new User("testUser", "test@example.com", "password123");

    // Test: MFA not enabled, verifyMFA should return true (no check required)
    assert.strictEqual(await user.verifyMFA(123456), true, "MFA should return true when not enabled.");

    // Test: Enable MFA
    const enableMFAResponse = await user.enableMFA();
    assert.ok(enableMFAResponse.startsWith("MFA Enabled."), "MFA should be enabled successfully.");

    // Extract MFA code from the response
    const mfaCode = parseInt(enableMFAResponse.split(": ")[1]);

    // Test: Verify with correct MFA code
    assert.strictEqual(await user.verifyMFA(mfaCode), true, "MFA should be verified with the correct code.");

    // Test: Verify with incorrect MFA code
    assert.strictEqual(await user.verifyMFA(999999), false, "MFA should fail with an incorrect code.");

    // Test: Enabling MFA again should generate a new code
    const newEnableMFAResponse = await user.enableMFA();
    assert.ok(newEnableMFAResponse.startsWith("MFA Enabled."), "MFA should be enabled again.");
    
    const newMfaCode = parseInt(newEnableMFAResponse.split(": ")[1]);

    // Test: Old code should not work after enabling MFA again
    assert.strictEqual(await user.verifyMFA(mfaCode), false, "Old MFA code should not be valid after re-enabling MFA.");

    // Test: New MFA code should work
    assert.strictEqual(await user.verifyMFA(newMfaCode), true, "New MFA code should be valid after re-enabling MFA.");

    console.log("All MFA test cases passed!");
}

testMFA();
