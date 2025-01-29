const assert = require("assert");
const { ZomotaoApp } = require("./zomatoApp");

// Test case: Register user, login, chat with admin, then check admin chat
function testUserAndAdminChatFlow() {
    console.log("Running test: User and Admin Chat Flow");

    // Arrange
    const app = new ZomotaoApp();
    const mockInputs = [
        // User registration inputs
        "JohnDoe",           // Username
        "john@example.com",  // Email
        "password123",       // Password

        // User login inputs
        "john@example.com",  // Email
        "password123",       // Password

        // User chatting with admin
        "Hello Admin!",      // User message 1
        "I need help with my order.", // User message 2
        "exit",              // Exit chat


        // Admin chatting with user
        "1",
        "Hi John, how can I assist you?", // Admin message 1
        "Please provide your order details.", // Admin message 2
        "exit",              // Exit chat
    ];

    let inputIndex = 0;
    const mockPrompt = (message) => {
        const response = mockInputs[inputIndex];
        inputIndex++;
        return response;
    };

    // Act
    app.registerUser(mockPrompt); // Register user
    app.userDashboard = (user) => app.chatWithAdmin(user, mockPrompt);
    app.userLogin(mockPrompt);    // User logs in and chats with admin

    // app.adminLogin(mockPrompt);   // Admin logs in and chats with the user
    app.adminDashboard = () => app.chatWithUsers(mockPrompt); // Mock admin dashboard to only add menu
     app.adminDashboard();


    // Assert
    console.log("Checking if user chat history is correct...");
    const userChatHistory = app.chatHistory;
    assert.strictEqual(userChatHistory.length, 2, "User chat history should have 2 messages.");
    assert.strictEqual(userChatHistory[0].message, "Hello Admin!", "First user message should be 'Hello Admin!'.");
    assert.strictEqual(userChatHistory[1].message, "I need help with my order.", "Second user message should be 'I need help with my order.'");

    console.log("Checking if admin chat history is correct...");
    const adminChatHistory = app.chatHistory;
    assert.strictEqual(adminChatHistory.length, 4, "Admin chat history should have 4 messages (2 user + 2 admin).");
    assert.strictEqual(adminChatHistory[2].message, "Hi John, how can I assist you?", "First admin message should be 'Hi John, how can I assist you?'.");
    assert.strictEqual(adminChatHistory[3].message, "Please provide your order details.", "Second admin message should be 'Please provide your order details.'");

    console.log("Test passed: User and Admin Chat Flow works as expected.");
}

// Run the test
testUserAndAdminChatFlow();



