
const assert = require("assert");
const { BloodDonationApp } = require("./main");

// Test Case: Register one user and test login with valid and invalid credentials
function testRegisterLogin() {
    const app = new BloodDonationApp();

    // Mock inputs for registration and login
    const mockInputs = [
        // User registration
        "user1", "user1@example.com", "A+", "1234567890", "Location1", "password1",
       
        // Invalid email
        "wrongemail@example.com", "password1",
        // Invalid password
        "user1@example.com", "wrongpassword",
        // Both email and password invalid
        "wrongemail@example.com", "wrongpassword",
         // Valid login
         "user1@example.com", "password1",
    ];

    let inputIndex = 0;
    const mockPrompt = (message) => {
        const response = mockInputs[inputIndex];
        inputIndex++;
        return response;
    };

    // Register a user
    app.register(mockPrompt);

    // Assertions: User registered
    assert.strictEqual(app.users.length, 1, "One user should be registered.");

    // Attempt login with invalid email
    app.login(mockPrompt);
    assert.strictEqual(app.currentUser, null, "Login should fail with invalid email.");

    // Attempt login with invalid password
    app.login(mockPrompt);
    assert.strictEqual(app.currentUser, null, "Login should fail with invalid password.");

    // Attempt login with both invalid email and password
    app.login(mockPrompt);
    assert.strictEqual(app.currentUser, null, "Login should fail with both invalid email and password.");

    // Assertions: User should be logged in successfully with correct email
    app.loggedInMenu = () => app.viewAllRequests(mockPrompt); // Overriding loggedInMenu for testing
    app.login(mockPrompt);
    assert.strictEqual(app.currentUser.email, "user1@example.com", "User should be logged in with correct credentials.");
   

    console.log("Test passed: Register and login with valid/invalid credentials.");
}

// Run the test case
testRegisterLogin();


// ++++++++++++++++++

// const assert = require("assert");
// const { BloodDonationApp } = require("./main");
// const { ValidationInput } = require("./main");

// Test case for registering a user with all edge cases
function testRegisterUserValidation() {
    const app = new BloodDonationApp();

    // Mock inputs for different test scenarios
    const mockInputs = [
        // Valid user registration
        "validUser", "valid@example.com", "A+", "1234567890", "Valid Location", "password123",
        // Duplicate email
        "validUser", "valid@example.com", "B+", "9876543210", "Duplicate Location", "password456",
        // Invalid email
        "invalidEmailUser", "invalid-email", "O+", "1234567890", "Invalid Email Location", "password789",
    ];

    let inputIndex = 0;

    const mockPrompt = (message) => {
        const response = mockInputs[inputIndex];
        inputIndex++;
        return response;
    };

    // Test 1: Valid registration
    app.register(mockPrompt);
    assert.strictEqual(app.users.length, 1, "One user should be registered.");
    assert.strictEqual(app.users[0].email, "valid@example.com", "Registered user's email should match.");
    assert.strictEqual(app.users[0].bloodGroup, "A+", "Registered user's blood group should match.");
    assert.strictEqual(app.users[0].contact, "1234567890", "Registered user's contact number should match.");

    // Test 2: Duplicate email registration
    app.register(mockPrompt);
    assert.strictEqual(app.users.length, 1, "Duplicate registration should not add a new user.");

    // Test 3: Invalid email format
    app.register(mockPrompt);
    assert.strictEqual(app.users.length, 1, "Invalid email should not add a new user.");

    console.log("All test cases for user registration validation passed.");
}

// Run the test case
testRegisterUserValidation();



// +++++++++++++++++++++

// const assert = require("assert");
// const { BloodDonationApp } = require("./main");

// Test Case: Register one user, login, and verify guidelines
function testRegisterLoginCheckGuidelines() {
    const app = new BloodDonationApp();

    // Mock inputs
    const mockInputs = [
        // User registration
        "testuser", "testuser@example.com", "O+", "9876543210", "TestCity", "password123",
        // User login
        "testuser@example.com", "password123",
        // View guidelines
    ];

    let inputIndex = 0;
    const mockPrompt = (message) => {
        const response = mockInputs[inputIndex];
        inputIndex++;
        return response;
    };

    // Simulate application flow
    // Register the user
    app.register(mockPrompt);

    // Assertions: One user registered
    assert.strictEqual(app.users.length, 1, "One user should be registered.");
    assert.strictEqual(app.users[0].username, "testuser", "Registered username should match.");
    assert.strictEqual(app.users[0].email, "testuser@example.com", "Registered email should match.");

    // User login
    app.loggedInMenu = () => app.viewGuidelines(mockPrompt); // Overriding loggedInMenu for testing
    app.login(mockPrompt);

    // Assertions: User logged in successfully
    assert.strictEqual(app.currentUser.email, "testuser@example.com", "User should be logged in.");

    // Capture console output for guidelines
    let consoleOutput = [];
    const originalConsoleLog = console.log;
    console.log = (message) => consoleOutput.push(message); // Mock console.log

    // View guidelines
    app.viewGuidelines(mockPrompt);

    // Restore original console.log
    console.log = originalConsoleLog;

    // Count guidelines listed in the output
    const guidelines = consoleOutput.filter((line) => line.startsWith("1.") || line.startsWith("2.") || line.startsWith("3.") || line.startsWith("4.") || line.startsWith("5.")) ;
    assert.strictEqual(guidelines.length, 5, "There should be exactly 5 guidelines listed.");

    console.log("Test passed: Register, login, and verify guidelines.");
}

// // Run the test case
// testRegisterLoginCheckGuidelines();






// +++++++++++++++++++++++++++
// 1)

// const assert = require("assert");
// const { BloodDonationApp } = require("./main");

// // Test Case: Register one user, login, create a blood request, create an event, and check the proper display in all requests and upcoming events.
// function testRegisterLoginRequestEventDisplay() {
//     const app = new BloodDonationApp();

//     // Mock inputs
//     const mockInputs = [
//         // User registration
//         "user1", "user1@example.com", "A+", "1234567890", "Location1", "password1",
//         // User login
//         "user1@example.com", "password1",
//         // Create a blood request
//         "request", "A+", "2", "high", "Location1",
//         // Create an event
//         "event", "Community Blood Drive", "2025-02-01", "Community Center", "A public blood donation event.",
//         // View all requests and verify the created request
//         "no", // View first request (user created request)
//         // View all upcoming events and verify the created event
//         "1", // View first event (user created event)
//         "yes"
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     // Simulate application flow
//     // Register one user
//     app.register(mockPrompt);

//     // Assertions: One user registered
//     assert.strictEqual(app.users.length, 1, "One user should be registered.");

//     // User login
//     app.loggedInMenu = (user) => app.makeRequest(mockPrompt); // Overriding loggedInMenu for testing
//     app.login(mockPrompt);

//     // Assertions: User logged in successfully
//     assert.strictEqual(app.currentUser.email, "user1@example.com", "User should be logged in.");

//     // Create an event
//     app.makeRequest(mockPrompt);

//     // Assertions: Blood request created
//     assert.strictEqual(app.bloodRequests.length, 1, "One blood request should be created.");
//     const createdRequest = app.bloodRequests[0];
//     assert.strictEqual(createdRequest.bloodGroup, "A+", "Blood group should match.");
//     // assert.strictEqual(createdRequest.quantity, 2, "Quantity should match.");
//     assert.strictEqual(createdRequest.urgency, "high", "Urgency should match.");
//     assert.strictEqual(createdRequest.location, "Location1", "Location should match.");


//     // Assertions: Event created
//     assert.strictEqual(app.events.length, 1, "One event should be created.");
//     const createdEvent = app.events[0];
//     assert.strictEqual(createdEvent.name, "Community Blood Drive", "Event name should match.");
//     assert.strictEqual(createdEvent.date, "2025-02-01", "Event date should match.");
//     assert.strictEqual(createdEvent.venue, "Community Center", "Event venue should match.");
//     assert.strictEqual(createdEvent.description, "A public blood donation event.", "Event description should match.");

//     // View all blood requests
//     app.viewAllRequests(mockPrompt);
//     app.handleOwnRequest(createdRequest, mockPrompt);

//     // Assertions: Viewing request details
//     assert.strictEqual(app.bloodRequests.length, 1, "One blood request should be listed.");
//     assert.strictEqual(createdRequest.username, "user1", "Request username should match.");

//     // View all events
//     app.displayEventDetails(createdEvent, mockPrompt);

//     // Assertions: Viewing event details
//     assert.strictEqual(app.events.length, 1, "One event should be listed.");
//     assert.strictEqual(createdEvent.name, "Community Blood Drive", "Event name should match.");

//     console.log("Test passed: Register, login, create request, create event, and check display.");
// }

// // Run the test case
// testRegisterLoginRequestEventDisplay();



// ++++++++++++++++++++++++++++++
// 2)

// const assert = require("assert");
// const { BloodDonationApp } = require("./main");

// // Test Case: Register one user, login, update user profile, and check if the profile is updated correctly
// function testRegisterLoginUpdateProfile() {
//     const app = new BloodDonationApp();

//     // Mock inputs
//     const mockInputs = [
//         // User registration
//         "user1", "user1@example.com", "A+", "1234567890", "Location1", "password1",
//         // User login
//         "user1@example.com", "password1",
//         // User decides to update profile
//         "yes", "B-", "0987654321", "NewLocation",
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     // Simulate application flow
//     // Register one user
//     app.register(mockPrompt);

//     // Assertions: One user registered
//     assert.strictEqual(app.users.length, 1, "One user should be registered.");

//     // User login
//     app.loggedInMenu = (user) => app.viewProfile(mockPrompt); // Overriding loggedInMenu for testing
//     app.login(mockPrompt);

//     // Assertions: User should be logged in
//     assert.strictEqual(app.currentUser.email, "user1@example.com", "User should be logged in.");

//     // User views and updates profile
//     app.viewProfile(mockPrompt);

//     // Assertions: Profile should be updated correctly
//     assert.strictEqual(app.currentUser.bloodGroup, "B-", "User's blood group should be updated.");
//     assert.strictEqual(app.currentUser.contact, "0987654321", "User's contact number should be updated.");
//     assert.strictEqual(app.currentUser.location, "NewLocation", "User's location should be updated.");

//     console.log("Test passed: Register, login, update profile, and check profile update.");
// }

// // Run the test case
// testRegisterLoginUpdateProfile();



// ++++++++++++++++++
// 3)

// const assert = require("assert");
// const { BloodDonationApp } = require("./main");

// // Test Case: Register two users, login, and perform chat between them
// function testRegisterLoginChat() {
//     const app = new BloodDonationApp();

//     // Mock inputs
//     const mockInputs = [
//         // User 1 registration
//         "user1", "user1@example.com", "A+", "1234567890", "Location1", "password1",
//         // User 2 registration
//         "user2", "user2@example.com", "B+", "0987654321", "Location2", "password2",
//         // User 1 login
//         "user1@example.com", "password1",
//         // Start chat with User 2
//         "Hello, User2!", // User 1's first message
//         "How are you?", // User 1's second message
//         "exit", // Exit chat
//         // Logout User 1
//         // User 2 login
//         "user2@example.com", "password2",
//         // Start chat with User 1
//          // Select User 1 from the list
//         "Hi, User1! I'm good.", // User 2's first message
//         "Thanks for asking!", // User 2's second message
//         "exit", // Exit chat
//         // Logout User 2
//         "7",
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     // Simulate application flow
//     // Register two users
//     app.register(mockPrompt);
//     app.register(mockPrompt);

//     // Assertions: Two users registered
//     assert.strictEqual(app.users.length, 2, "Two users should be registered.");

//     // User 1 login and perform chat
//     const chatKey = ["user1@example.com", "user2@example.com"].sort().join("-");
//     const chatHistory1 = app.chatManager.startChat(chatKey[0], chatKey[1]); // start chat with User 2

//     app.loggedInMenu = () => app.chatLoop(chatHistory1, mockPrompt); // Override loggedInMenu to handle chat directly
//     app.login(mockPrompt);

//     // Assertions: Chat history for User 1
//     assert.strictEqual(chatHistory1.length, 2, "Chat should contain 2 messages from User 1.");
//     assert.deepStrictEqual(
//         chatHistory1[0],
//         { sender: "user1", message: "Hello, User2!" },
//         "First message from User 1 should match."
//     );
//     assert.deepStrictEqual(
//         chatHistory1[1],
//         { sender: "user1", message: "How are you?" },
//         "Second message from User 1 should match."
//     );

//     // User 2 login and perform chat
//     const chatHistory2 = app.chatManager.startChat(app.currentUser, app.users[0]); // start chat with User 1

//     app.loggedInMenu = () => app.chatLoop(chatHistory2, mockPrompt); // Override loggedInMenu to handle chat directly
//     app.login(mockPrompt);

//     // Assertions: Chat history for User 2
//     assert.strictEqual(chatHistory2.length, 2, "Chat should contain 4 messages in total.");
//     assert.deepStrictEqual(
//         chatHistory2[0],
//         { sender: "user2", message: "Hi, User1! I'm good." },
//         "First message from User 2 should match."
//     );
//     assert.deepStrictEqual(
//         chatHistory2[1],
//         { sender: "user2", message: "Thanks for asking!" },
//         "Second message from User 2 should match."
//     );

//     console.log("Test passed: Register, login, and perform chat between two users.");
// }

// // Run the test case
// testRegisterLoginChat();






// +++++++++++++++++++++++++++++++++++++++++++++
// 4)

// const assert = require("assert");
// const { BloodDonationApp } = require("./main");

// // Test Case: Register two users, User1 creates a blood request, User2 contributes, and User1 fulfills it
// function testRegisterBloodRequestContributionsAndFulfill() {
//     const app = new BloodDonationApp();

//     // Mock inputs
//     const mockInputs = [
//         // User 1 registration
//         "user1", "user1@example.com", "A+", "1234567890", "Location1", "password1",
//         // User 2 registration
//         "user2", "user2@example.com", "B+", "0987654321", "Location2", "password2",
//         // User 1 login
//         "user1@example.com", "password1",
//         // User 1 creates a blood request
//         "request", "B+", "2", "high", "Location1",
//         // User 1 logs out
//         // User 2 login
//         "user2@example.com", "password2",
//         // User 2 views blood requests and contributes to User 1's request
//         "yes",
//         // User 1 login
//         "user1@example.com", "password1",
//         // User 1 views their request details and marks it as fulfilled
//         "yes",
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     // Simulate application flow
//     // Register two users
//     app.register(mockPrompt);
//     app.register(mockPrompt);

//     // Assertions: Two users registered
//     assert.strictEqual(app.users.length, 2, "Two users should be registered.");

//     // User 1 login and create a blood request
//     app.loggedInMenu = (user) => app.makeRequest(mockPrompt); // Override for testing
//     app.login(mockPrompt);

//     // Assertions: User 1 logged in and created a blood request
//     assert.strictEqual(app.currentUser.email, "user1@example.com", "User 1 should be logged in.");
//     assert.strictEqual(app.bloodRequests.length, 1, "One blood request should be created.");

//     const bloodRequest = app.bloodRequests[0];
//     assert.strictEqual(bloodRequest.username, "user1", "Request should belong to User 1.");
//     assert.strictEqual(bloodRequest.bloodGroup, "B+", "Blood group should match.");
//     assert.strictEqual(bloodRequest.quantity, "2", "Quantity should match.");
//     assert.strictEqual(bloodRequest.urgency, "high", "Urgency level should match.");
//     assert.strictEqual(bloodRequest.contributions.length, 0, "No contributions yet.");
//     assert.strictEqual(bloodRequest.fulfilled, false, "Request should not be fulfilled initially.");

//     // User 1 logs out
//     app.currentUser = null;

//     // User 2 login and contribute to the blood request
//     app.loggedInMenu = (user) => app.handleOtherRequest(bloodRequest, mockPrompt); // Override for testing
//     app.login(mockPrompt);

    

//     // Assertions: User 2 logged in and contributed to User 1's request
//     assert.strictEqual(app.currentUser.email, "user2@example.com", "User 2 should be logged in.");
//     assert.strictEqual(bloodRequest.contributions.length, 1, "One contribution should be made.");
//     assert.deepStrictEqual(
//         bloodRequest.contributions[0],
//         { helper: "user2", contact: "0987654321" },
//         "Contribution details should match."
//     );

//     // User 2 logs out
//     app.currentUser = null;

//     // User 1 login, view request details, and mark it as fulfilled
//     app.loggedInMenu = (user) => app.handleOwnRequest( bloodRequest, mockPrompt); // Override for testing
//     app.login(mockPrompt);

//     // Assertions: User 1 marked the request as fulfilled
//     assert.strictEqual(app.currentUser.email, "user1@example.com", "User 1 should be logged in again.");
//     assert.strictEqual(bloodRequest.fulfilled, true, "Request should be marked as fulfilled.");

//     console.log("Test passed: Register, create blood request, contribute, and fulfill.");
// }

// // Run the test case
// testRegisterBloodRequestContributionsAndFulfill();


// ++++++++++++++++++++++++++++++++++++++++
// 5)

// const assert = require("assert");
// const { BloodDonationApp } = require("./main");

// // Test Case: Register two users, login, create an event, and mark attendance
// function testRegisterLoginEventAttendance() {
//     const app = new BloodDonationApp();

//     // Mock inputs
//     const mockInputs = [
//         // User 1 registration
//         "user1", "user1@example.com", "A+", "1234567890", "Location1", "password1",
//         // User 2 registration
//         "user2", "user2@example.com", "B+", "0987654321", "Location2", "password2",
//         // User 1 login
//         "user1@example.com", "password1",
//         // Create an event
//         "event", "Community Blood Drive", "2025-02-01", "Community Center", "A public blood donation event.",
//         // Mark User 1 as attending
//         "yes",

//         // User 2 login
//         "user2@example.com", "password2",
//         // View events and mark User 2 as attending
//         "yes",
//         // Logout
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     // Simulate application flow
//     // Register two users
//     app.register(mockPrompt);
//     app.register(mockPrompt);

//     // Assertions: Two users registered
//     assert.strictEqual(app.users.length, 2, "Two users should be registered.");

//     // User 1 login
//     app.loggedInMenu = (user) => app.makeRequest(mockPrompt); // Overriding loggedInMenu for testing
//     app.login(mockPrompt);

//     // Assertions: User 1 logged in successfully
//     assert.strictEqual(app.currentUser.email, "user1@example.com", "User 1 should be logged in.");

//     // Event creation
//     const createdEvent = app.events[0];

//      app.displayEventDetails(createdEvent, mockPrompt);
//     assert.strictEqual(app.events.length, 1, "One event should be created.");
//     assert.strictEqual(createdEvent.name, "Community Blood Drive", "Event name should match.");
//     assert.strictEqual(createdEvent.members, 1, "Event members count should be 1 after User 1 joins.");
//     assert.deepStrictEqual(createdEvent.attendees, ["user1"], "User 1 should be in the attendee list.");

//     // User 1 logout
//     app.currentUser = null;

//     // User 2 login
//     app.loggedInMenu = (user) => app.displayEventDetails(createdEvent, mockPrompt); // Overriding loggedInMenu for testing

//     app.login(mockPrompt);

//     // Assertions: User 2 logged in successfully
//     assert.strictEqual(app.currentUser.email, "user2@example.com", "User 2 should be logged in.");
//     assert.strictEqual(createdEvent.members, 2, "Event members count should be 2 after User 2 joins.");
//     assert.deepStrictEqual(
//         createdEvent.attendees,
//         ["user1", "user2"],
//         "Both users should be in the attendee list."
//     );

//     console.log("Test passed: Register, login, create event, and mark attendance.");
// }

// // Run the test case
// testRegisterLoginEventAttendance();
