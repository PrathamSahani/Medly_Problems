const assert = require("assert");
const { ZomotaoApp, User, Validation } = require("./zomatoApp");

// Test case: User registration with edge cases
function testUserRegistration() {
    console.log("Running test: User Registration Edge Cases");

    // Arrange
    const app = new ZomotaoApp();
    const mockInputs = [
        // Valid registration input
        "JohnDoe",         // Username
        "john@example.com", // Email
        "password123",      // Password

        // Invalid username (too short)
        "Jo",               // Username
        "invalid@example.com", // Email
        "password123",      // Password

        // Invalid email (incorrect format)
        "JaneDoe",          // Username
        "invalid-email",    // Email
        "password123",      // Password

        // Invalid password (too short)
        "Alice",            // Username
        "alice@example.com", // Email
        "123",              // Password

        // Duplicate email (already registered)
        "Robert",           // Username
        "john@example.com", // Email (duplicate)
        "strongpassword",   // Password

        // Valid registration input again after previous invalid inputs
        "Robert",           // Username
        "robert@example.com", // Email
        "strongpassword",   // Password
    ];

    let inputIndex = 0;
    const mockPrompt = (message) => {
        const response = mockInputs[inputIndex];
        inputIndex++;
        return response;
    };

    // Act
    // Attempt to register a user with valid input
    console.log("\nAttempting valid registration...");
    app.registerUser(mockPrompt);

    // Attempt registration with invalid username (too short)
    console.log("\nAttempting registration with invalid username...");
    app.registerUser(mockPrompt);

    // Attempt registration with invalid email
    console.log("\nAttempting registration with invalid email...");
    app.registerUser(mockPrompt);

    // Attempt registration with invalid password (too short)
    console.log("\nAttempting registration with invalid password...");
    app.registerUser(mockPrompt);

    // Attempt duplicate registration (same email)
    console.log("\nAttempting duplicate registration with already registered email...");
    app.registerUser(mockPrompt);

    // Attempt valid registration again
    console.log("\nAttempting valid registration again...");
    app.registerUser(mockPrompt);

    // Assert
    console.log("\nChecking user registration results...");

    // Check the number of registered users (should be 2, one user with a duplicate email is rejected)
    assert.strictEqual(app.users.length, 2, "Expected 2 users to be registered.");

    // Check that the first registered user has the correct username and email
    assert.strictEqual(app.users[0].username, "JohnDoe", "First user's username should be JohnDoe.");
    assert.strictEqual(app.users[0].email, "john@example.com", "First user's email should be john@example.com.");

    // Check that the second registered user has the correct username and email
    assert.strictEqual(app.users[1].username, "Robert", "Second user's username should be Robert.");
    assert.strictEqual(app.users[1].email, "robert@example.com", "Second user's email should be robert@example.com.");

    console.log("Test passed: User Registration Edge Cases works as expected.");
}

// Run the test
testUserRegistration();



// const assert = require("assert");
// const { ZomotaoApp, User } = require("./zomatoApp");

// // Test case: User registration, login, invalid login scenarios, and logout
// function testUserRegistrationAndLoginFlow() {
//     console.log("Running test: User Registration and Login Flow");

//     // Arrange
//     const app = new ZomotaoApp();
//     const mockInputs = [
//         // User registration inputs
//         "JohnDoe",      // Username
//         "john@example.com", // Email
//         "password123",  // Password
        
//         // User login inputs
//         // "john@example.com", // Valid Email
//         // "password123",  // Valid Password
        
//         // Invalid login inputs
//         "john@example.com", // valid Email
//         "wrongpassword",    // Invalid Password
        
//         "wrong@example.com", // Invalid Email
//         "password123",  // Valid Password
        
//         // Valid login after failed attempts
//         "john@example.com", // Valid Email
//         "password123",  // Valid Password
//         "5"
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     // Act
//     // Step 1: Register user
//     app.registerUser(mockPrompt); // User registers

//     // Assert
//     console.log("Checking if user was registered...");
//     assert.strictEqual(app.users.length, 1, "Expected 1 user to be registered.");
//     assert.strictEqual(app.users[0].username, "JohnDoe", "User's username should be JohnDoe.");
//     assert.strictEqual(app.users[0].email, "john@example.com", "User's email should be john@example.com.");

//     // Act: Test invalid login with wrong password
//     console.log("Attempting login with incorrect password...");
//     app.userLogin(mockPrompt); // Try to login with incorrect password

//     // Act: Test invalid login with wrong email
//     console.log("Attempting login with incorrect email...");
//     app.userLogin(mockPrompt); // Try to login with incorrect email

//     // Test passed
//     console.log("Test passed: User registration, login, invalid login scenarios, and logout flow works as expected.");
// }

// // Run the test
// testUserRegistrationAndLoginFlow();



// ++++++++++++++++++


// const assert = require("assert");
// const { ZomotaoApp, User, Validation } = require("./zomatoApp");

// // Test case: User registration with edge cases
// function testUserRegistration() {
//     console.log("Running test: User Registration Edge Cases");

//     // Arrange
//     const app = new ZomotaoApp();
//     const mockInputs = [
//         // Valid registration input
//         "JohnDoe",         // Username
//         "john@example.com", // Email
//         "password123",      // Password

//         // Invalid username (too short)
//         "Jo",               // Username
//         "invalid@example.com", // Email
//         "password123",      // Password

//         // Invalid email (incorrect format)
//         "JaneDoe",          // Username
//         "invalid-email",    // Email
//         "password123",      // Password

//         // Invalid password (too short)
//         "Alice",            // Username
//         "alice@example.com", // Email
//         "123",              // Password

//         // Valid registration input again after previous invalid inputs
//         "Robert",           // Username
//         "robert@example.com", // Email
//         "strongpassword",   // Password
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     // Act
//     // Attempt to register a user with valid input
//     console.log("\nAttempting valid registration...");
//     app.registerUser(mockPrompt);

//     // Attempt registration with invalid username (too short)
//     console.log("\nAttempting registration with invalid username...");
//     app.registerUser(mockPrompt);

//     // Attempt registration with invalid email
//     console.log("\nAttempting registration with invalid email...");
//     app.registerUser(mockPrompt);

//     // Attempt registration with invalid password (too short)
//     console.log("\nAttempting registration with invalid password...");
//     app.registerUser(mockPrompt);

//     // Attempt valid registration again
//     console.log("\nAttempting valid registration again...");
//     app.registerUser(mockPrompt);

//     // Assert
//     console.log("\nChecking user registration results...");

//     // Check the number of registered users (should be 2, since one email is invalid)
//     assert.strictEqual(app.users.length, 2, "Expected 2 users to be registered.");

//     // Check that the first registered user has the correct username and email
//     assert.strictEqual(app.users[0].username, "JohnDoe", "First user's username should be JohnDoe.");
//     assert.strictEqual(app.users[0].email, "john@example.com", "First user's email should be john@example.com.");

//     // Check that the second registered user has the correct username and email
//     assert.strictEqual(app.users[1].username, "Robert", "Second user's username should be Robert.");
//     assert.strictEqual(app.users[1].email, "robert@example.com", "Second user's email should be robert@example.com.");

//     console.log("Test passed: User Registration Edge Cases works as expected.");
// }

// // Run the test
// testUserRegistration();


// +++++++++++++++++++++

// const assert = require("assert");
// const { ZomotaoApp } = require("./zomatoApp");

// // Test case: User registers, logs in, and edits profile successfully
// function testUserProfileEditFlow() {
//     console.log("Running test: User Profile Edit Flow");

//     // Arrange
//     const app = new ZomotaoApp();
//     const mockInputs = [
//         // User registration inputs
//         "JohnDoe",      // Username
//         "john@example.com", // Email
//         "password123",  // Password

//         // User login inputs
//         "john@example.com", // Email
//         "password123",  // Password

//         // Profile edit inputs
//         "yes",
//         "JohnSmith",    // New username
//         "newpassword456" // New password
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     // Act
//     app.registerUser(mockPrompt); // User registers
//     app.userDashboard = (user) => app.viewProfile(user, mockPrompt); // Mock dashboard to go directly to viewDishes
//     app.userLogin(mockPrompt); // User logs in

//     // Act: Editing the profile
//     app.userDashboard(app.users[0]);

//     // Assert
//     const user = app.users[0];

//     console.log("Checking if user profile was updated...");
//     assert.strictEqual(user.username, "JohnSmith", "User's username should be updated to JohnSmith.");
//     assert.strictEqual(user.password, "newpassword456", "User's password should be updated to newpassword456.");

//     console.log("Test passed: User profile was edited successfully.");
// }

// // Run the test
// testUserProfileEditFlow();



// +++++++++++++++++++++++++

// const assert = require("assert");
// const { ZomotaoApp } = require("./zomatoApp");

// // Test case: Admin adds dishes, user registers, orders a dish, cancels the order, and admin sees cancellation
// function testAdminUserOrderCancellation() {
//     console.log("Running test: Admin User Order Cancellation Flow");

//     // Arrange
//     const app = new ZomotaoApp();
//     const mockInputs = [
//         // Dish creation inputs (Admin adds dishes)
//         "veg",       // Dish type
//         "Paneer",    // Dish name
//         "200",       // Dish price
//         "yes",       // Add another dish
//         "non-veg",   // Dish type
//         "Chicken",   // Dish name
//         "300",       // Dish price
//         "no",        // Stop adding dishes

//         // User registration inputs
//         "JohnDoe",      // Username
//         "john@example.com", // Email
//         "password123",  // Password

//         // User login inputs
//         "john@example.com", // Email
//         "password123",      // Password

//         // Dish ordering inputs
//         "veg",          // No filtering
//         "1",            // Select veg dish (Paneer)
//         "1",            // Quantity: 1
//         "yes",          // Confirm order

//         // User cancels the order
//         "1",            // Choose the first order (Paneer)
//         "yes",          // Confirm cancellation
//         "Change of mind", // Reason for cancellation

//         // Admin checks order status
//         "john@example.com", // Admin enters user email
//         "1",                // Admin chooses the first order (to see status)
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     // Act
//     // Step 1: Admin adds a dish
//     app.adminDashboard = () => app.createMenu(mockPrompt); // Mock admin dashboard to only add menu
//     app.adminDashboard();

//     // Step 2: User registers
//     app.registerUser(mockPrompt); // User registers

//     // Step 3: User logs in and orders a dish
//     app.userDashboard = (user) => app.viewDishes(user, mockPrompt); // Mock dashboard to go directly to viewDishes
//     app.userLogin(mockPrompt);

//     // Step 4: User cancels the order
//     const user = app.users[0]; // Retrieve the registered user
//     app.viewHistory(user, mockPrompt); // User views history and cancels order
    
//     // Step 5: Admin checks the cancellation
//     app.adminDashboard = () => {
//         app.viewAllHistory(mockPrompt);
//     }; // Mock Admin dashboard to view history
//     app.adminDashboard();

//     // Assert
//     console.log("Checking if dishes were added by admin...");
//     assert.strictEqual(app.dishes.length, 2, "Expected 2 dishes to be added to the menu.");
//     assert.strictEqual(app.dishes[0].name, "Paneer", "First dish should be Paneer.");
//     assert.strictEqual(app.dishes[1].name, "Chicken", "Second dish should be Chicken.");

//     console.log("Checking if user was registered...");
//     assert.strictEqual(app.users.length, 1, "Expected 1 user to be registered.");
//     assert.strictEqual(app.users[0].username, "JohnDoe", "User's username should be JohnDoe.");
//     assert.strictEqual(app.users[0].email, "john@example.com", "User's email should be john@example.com.");

//     console.log("Checking if user placed an order...");
//     const userOrders = app.users[0].orders;
//     assert.strictEqual(userOrders.length, 1, "Expected 1 order to be placed.");
//     assert.strictEqual(userOrders[0].dish, "Paneer", "First order should be for Paneer.");
//     assert.strictEqual(userOrders[0].price, "200", "First order price should be 200.");
//     assert.strictEqual(userOrders[0].status, "cancelled", "Order should be cancelled.");
//     assert.strictEqual(userOrders[0].info, "Change of mind", "Cancellation reason should be 'Change of mind'.");

//     console.log("Checking if admin sees the cancelled order...");
//     assert.strictEqual(app.dishes.length, 2, "Expected 2 dishes in the admin portal.");
//     assert.strictEqual(userOrders[0].status, "cancelled", "Admin should see the cancelled order.");

//     console.log("Test passed: Admin User Order Cancellation Flow works as expected.");
// }

// // Run the test
// testAdminUserOrderCancellation();



// +++++++++++++++++++++++++

// const assert = require("assert");
// const { ZomotaoApp } = require("./zomatoApp");

// // Test case: Register user, login, chat with admin, then check admin chat
// function testUserAndAdminChatFlow() {
//     console.log("Running test: User and Admin Chat Flow");

//     // Arrange
//     const app = new ZomotaoApp();
//     const mockInputs = [
//         // User registration inputs
//         "JohnDoe",           // Username
//         "john@example.com",  // Email
//         "password123",       // Password

//         // User login inputs
//         "john@example.com",  // Email
//         "password123",       // Password

//         // User chatting with admin
//         "Hello Admin!",      // User message 1
//         "I need help with my order.", // User message 2
//         "exit",              // Exit chat


//         // Admin chatting with user
//         "1",
//         "Hi John, how can I assist you?", // Admin message 1
//         "Please provide your order details.", // Admin message 2
//         "exit",              // Exit chat
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     // Act
//     app.registerUser(mockPrompt); // Register user
//     app.userDashboard = (user) => app.chatWithAdmin(user, mockPrompt);
//     app.userLogin(mockPrompt);    // User logs in and chats with admin

//     // app.adminLogin(mockPrompt);   // Admin logs in and chats with the user
//     app.adminDashboard = () => app.chatWithUsers(mockPrompt); // Mock admin dashboard to only add menu
//      app.adminDashboard();


//     // Assert
//     console.log("Checking if chat history is correct...");
//     assert.strictEqual(app.chatHistory.length, 4, "User chat history should have 2 messages.");
//     assert.strictEqual(app.chatHistory[0].message, "Hello Admin!", "First user message should be 'Hello Admin!'.");
//     assert.strictEqual(app.chatHistory[1].message, "I need help with my order.", "Second user message should be 'I need help with my order.'");
//     assert.strictEqual(app.chatHistory[2].message, "Hi John, how can I assist you?", "First admin message should be 'Hi John, how can I assist you?'.");
//     assert.strictEqual(app.chatHistory[3].message, "Please provide your order details.", "Second admin message should be 'Please provide your order details.'");

//     console.log("Test passed: User and Admin Chat Flow works as expected.");
// }

// // Run the test
// testUserAndAdminChatFlow();




// ++++++++++++++++++++

// const assert = require("assert");
// const { ZomotaoApp } = require("./zomatoApp");

// // Test case: Admin adds dish, user registers and logs in, orders a dish, admin marks it completed, and user provides feedback
// function testAdminUserFeedbackFlow() {
//     console.log("Running test: Admin-User Feedback Flow");

//     // Arrange
//     const app = new ZomotaoApp();
//     const mockInputs = [
//         // Admin login inputs
//         "admin",      // Admin username
//         "admin123",   // Admin password

//         // Dish creation inputs
//         "veg",        // Dish type
//         "Paneer",     // Dish name
//         "200",        // Dish price
//         "no",         // Stop adding dishes

//         // User registration inputs
//         "JohnDoe",       // Username
//         "john@example.com", // Email
//         "password123",   // Password

//         // User login inputs
//         "john@example.com", // Email
//         "password123",   // Password

//         // Dish ordering inputs
//         "none",          // No filtering
//         "1",             // Select dish (Paneer)
//         "1",             // Quantity: 1
//         "yes",           // Confirm order

//         // Admin marks order completed
//         "john@example.com", // User email for order update
//         "1",                // Select first order
//         "completed",        // Mark status as completed
//         "Delivered on time", // Delivery info

//         // User provides feedback
//         "1",              // Select first order
//         "Amazing food!"   // Feedback
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     // Act
//     // Step 1: Admin adds a dish
//     app.adminDashboard = () => app.createMenu(mockPrompt);
//     app.adminLogin(mockPrompt);

//     // Step 2: User registers and logs in
//     app.registerUser(mockPrompt);
//     app.userDashboard = (user) => app.viewDishes(user, mockPrompt);
//     app.userLogin(mockPrompt);

//     // Step 3: Admin updates order status
//     app.adminDashboard = () => app.viewAllHistory(mockPrompt);
//     app.adminDashboard();

//     // Step 4: User provides feedback
//     app.userDashboard = (user) => app.viewHistory(user, mockPrompt);
//     // app.userDashboard();

//     // Assert
//     console.log("Checking if dish was added by admin...");
//     assert.strictEqual(app.dishes.length, 1, "Expected 1 dish to be added to the menu.");
//     assert.strictEqual(app.dishes[0].name, "Paneer", "Dish name should be Paneer.");

//     console.log("Checking if user was registered...");
//     assert.strictEqual(app.users.length, 1, "Expected 1 user to be registered.");
//     assert.strictEqual(app.users[0].username, "JohnDoe", "User's username should be JohnDoe.");
//     assert.strictEqual(app.users[0].email, "john@example.com", "User's email should be john@example.com.");

//     console.log("Checking if user placed an order...");
//     const userOrders = app.users[0].orders;
//     assert.strictEqual(userOrders.length, 1, "Expected 1 order to be placed.");
//     assert.strictEqual(userOrders[0].dish, "Paneer", "Ordered dish should be Paneer.");
//     assert.strictEqual(userOrders[0].status, "completed", "Order status should be completed.");
//     assert.strictEqual(userOrders[0].info, "Delivered on time", "Order info should be 'Delivered on time'.");

//     console.log("Test passed: Admin-User Feedback Flow works as expected.");
// }

// // Run the test
// testAdminUserFeedbackFlow();




// +++++++++++++++++++++++++++

// const { ZomotaoApp } = require("./zomatoApp");

// // Test case: Admin adds a dish, user registers, logs in, orders a dish, and admin updates order status
// function testFullOrderFlow() {
//     console.log("Running test: Full Order Flow");

//     // Arrange
//     const app = new ZomotaoApp();
//     const mockInputs = [
//         // Admin Adds Dishes
//         "veg",         // Dish type
//         "Pasta",       // Dish name
//         "250",         // Dish price
//         "no",          // Stop adding dishes
//         // User Registration
//         "JohnDoe",     // Username
//         "john@example.com", // Email
//         "password123", // Password
//         // User Login
//         "john@example.com", // User email
//         "password123", // User password
//         // User Orders a Dish
//         "none",        // No filter
//         "1",           // Select the first dish (Pasta)
//         "2",           // Quantity
//         "yes",         // Confirm the order
//         // Admin Updates Order Status
//         "john@example.com", // Select user email
//         "1",           // Select the first order
//         "in progress", // New status
//         "Preparing your order" // Additional info
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     // Act
//     app.adminDashboard = () => app.createMenu(mockPrompt); // Mock admin dashboard to only add menu
//          app.adminDashboard();
//     app.registerUser(mockPrompt); // User registers
//        app.userDashboard = (user) => app.viewDishes(user, mockPrompt); // Mock dashboard to go directly to viewDishes
//     app.userLogin(mockPrompt);

//     app.viewAllHistory(mockPrompt); // Admin updates order status

//     // Assert
//     console.log("Checking admin added a dish...");
//     const dishes = app.dishes;
//     if (dishes.length !== 1 || dishes[0].name !== "Pasta") {
//         throw new Error("Dish addition failed. Expected Pasta.");
//     }

//     console.log("Checking user registered successfully...");
//     const users = app.users;
//     const user = users.find((u) => u.email === "john@example.com");
//     if (!user) {
//         throw new Error("User registration failed.");
//     }

//     console.log("Checking user placed an order...");
//     const orders = user.orders;

//     console.log("Checking admin updated the order status...");
//     const updatedOrder = orders[0];
//     if (updatedOrder.status !== "in progress" || updatedOrder.info !== "Preparing your order") {
//         throw new Error("Order status update failed.");
//     }

//     console.log("Test passed: Full Order Flow works as expected.");
// }

// // Run the test
// testFullOrderFlow();

// ++++++++++++++++++++

// const assert = require("assert");
// const { ZomotaoApp } = require("./zomatoApp");

// // Test case: Admin creates dishes, user registers, logs in, and orders dishes successfully
// function testAdminAndUserFlow() {
//     console.log("Running test: Admin and User Flow");

//     // Arrange
//     const app = new ZomotaoApp();
//     const mockInputs = [
       
//         // Dish creation inputs
//         "veg",     // Dish type
//         "Paneer",  // Dish name
//         "200",     // Dish price
//         "yes",     // Add another dish
//         "non-veg", // Dish type
//         "Chicken", // Dish name
//         "300",     // Dish price
//         "no",      // Stop adding dishes

//         // User registration inputs
//         "JohnDoe",      // Username
//         "john@example.com", // Email
//         "password123",  // Password

//         // User login inputs
//         "john@example.com", // Email
//         "password123",  // Password

//         // Dish ordering inputs
//         "veg",          // No filtering
//         "1",             // Select veg dish (Paneer)
//         "1",             // Quantity: 1
//         "yes",           // Confirm order

//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     // Act
//     // Step 2: Admin adds a dish
//      app.adminDashboard = () => app.createMenu(mockPrompt); // Mock admin dashboard to only add menu
//      app.adminDashboard();

//      app.registerUser(mockPrompt); // User registers

//     app.userDashboard = (user) => app.viewDishes(user, mockPrompt); // Mock dashboard to go directly to viewDishes
//     app.userLogin(mockPrompt);

//     // Assert
//     console.log("Checking if dishes were added by admin...");
//     assert.strictEqual(app.dishes.length, 2, "Expected 1 dishes to be added to the menu.");
//     assert.strictEqual(app.dishes[0].name, "Paneer", "First dish should be Paneer.");
//     assert.strictEqual(app.dishes[1].name, "Chicken", "Second dish should be Chicken.");

//     console.log("Checking if user was registered...");
//     assert.strictEqual(app.users.length, 1, "Expected 1 user to be registered.");
//     assert.strictEqual(app.users[0].username, "JohnDoe", "User's username should be JohnDoe.");
//     assert.strictEqual(app.users[0].email, "john@example.com", "User's email should be john@example.com.");

//     console.log("Checking if user placed orders...");
//     const userOrders = app.users[0].orders;
//     assert.strictEqual(userOrders.length, 1, "Expected 1 orders to be placed.");
//     assert.strictEqual(userOrders[0].dish, "Paneer", "First order should be for Paneer.");
//     assert.strictEqual(userOrders[0].price, "200", "First order price should be 200.");

//     console.log("Test passed: Admin and User Flow works as expected.");
// }

// // Run the test
// testAdminAndUserFlow();





// +++++++++++++++++++++

// const { ZomotaoApp } = require("./zomatoApp");

// // Test case: Register, Login, Add Dish, Order Dish with Quantity Confirmation
// function testUserOrderProcess() {
//     console.log("Running test: User Order Process");

//     // Arrange
//     const app = new ZomotaoApp();
//     const mockInputs = [


//         // Admin adding a dish
//         "veg",            // Dish type
//         "Paneer Butter Masala", // Dish name
//         "250",            // Dish price
//         "no",             // Do not add more dishes

//                 // Registration inputs
//                 "testuser",       // Username
//                 "testuser@mail.com", // Email
//                 "password123",    // Password

//         // User ordering a dish
//         "none",           // No filter for dishes
//         "1",              // Select first dish
//         "2",              // Quantity
//         "yes"             // Confirm order
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//      // Step 2: Admin adds a dish
//      app.adminDashboard = () => app.createMenu(mockPrompt); // Mock admin dashboard to only add menu
//      app.adminDashboard();

//     // Act
//     // Step 1: Register user
//     app.registerUser(mockPrompt);
   
//     // Step 3: User logs in and orders a dish
//     app.userLogin = () => {
//         const user = app.users[0]; // Directly use the registered user
//         app.userDashboard(user);
//     };
//     app.userDashboard = (user) => app.viewDishes(user, mockPrompt); // Mock dashboard to go directly to viewDishes
//     app.userLogin(mockPrompt);

//     // Assert
//     console.log("Checking if the user was registered correctly...");
//     if (app.users.length !== 1 || app.users[0].email !== "testuser@mail.com") {
//         throw new Error("User registration failed.");
//     }

//     console.log("Checking if the dish was added correctly...");
//     if (app.dishes.length !== 1 || app.dishes[0].name !== "Paneer Butter Masala") {
//         throw new Error("Dish addition failed.");
//     }

//     console.log("Checking if the order was placed correctly...");
//     const orders = app.users[0].orders;
//     if (orders.length !== 1) {
//         throw new Error("Order was not placed.");
//     }

//     const order = orders[0];
//     console.log("Test passed: User Order Process works as expected.");
// }

// // Run the test
// testUserOrderProcess();



// +++++++++++++++++++++++


// const { ZomotaoApp } = require("./zomatoApp");

// Test case: Verify admin is prompted to add a new dish after adding one
function testAdminCreateMenu() {
    console.log("Running test: Admin Create Menu");

    // Arrange
    const app = new ZomotaoApp();
    const mockInputs = [
        "veg",      // Dish type
        "Pasta",    // Dish name
        "250",      // Dish price
        "yes",
        "non-veg",
        "Gajar",
        "300",
        "no"        // Do not add more dishes
    ];

    let inputIndex = 0;
    const mockPrompt = (message) => {
        const response = mockInputs[inputIndex];
        inputIndex++;
        return response;
    };

    // Act
    app.createMenu(mockPrompt);

    // Assert
    console.log("Checking if the dish was added...");
    const dishes = app.dishes;
    if (dishes.length !== 2) {
        throw new Error("Expected exactly one dish to be added.");
    }

    console.log("Checking if the admin was prompted to add more dishes...");
    if (inputIndex !== mockInputs.length) {
        throw new Error("Admin was not prompted correctly to add more dishes.");
    }

    console.log("Test passed: Admin Create Menu works as expected.");
}

// Run the test
testAdminCreateMenu();


// ++++++++++++++++++++++++++++++++++


// const assert = require("assert");
// const { Validation, User } = require("./zomat"); // Adjust the path as needed

// // Test Case for User Registration Validation
//     // Valid Registration
//     const validUser = new User("JohnDoe", "john.doe@example.com", "securePass");
//     assert.strictEqual(validUser.username, "JohnDoe", "Valid username should pass.");
//     assert.strictEqual(validUser.email, "john.doe@example.com", "Valid email should pass.");
//     assert.strictEqual(validUser.password, "securePass", "Valid password should pass.");
//     console.log("✅ Valid registration passed!");

//     // Invalid Email Format
//     try {
//         new User("JohnDoe", "invalid-email", "securePass");
//     } catch (error) {
//         assert.strictEqual(error.message, "Invalid email format.", "Invalid email should throw an error.");
//         console.log("✅ Invalid email format test passed!");
//     }

//     // Invalid Username Format
//     try {
//         new User("Jo", "john.doe@example.com", "securePass");
//     } catch (error) {
//         assert.strictEqual(error.message, "Username must be at least 3 characters long.", "Invalid username should throw an error.");
//         console.log("✅ Invalid username format test passed!");
//     }

//     // Invalid Password Format
//     try {
//         new User("JohnDoe", "john.doe@example.com", "123");
//     } catch (error) {
//         assert.strictEqual(error.message, "Password must be at least 6 characters long.", "Invalid password should throw an error.");
//         console.log("✅ Invalid password format test passed!");
//     }


// const assert = require("assert");

// const { User, Admin, Dish, Order, ZomotaoApp } = require("./zomat"); // Assuming your app logic is in 'zomotao_app.js'.

// // Test Case Implementation
// (function testZomotaoApp() {
//     console.log("Running test cases...");

//     // Create app instance
//     const app = new ZomotaoApp();

//     // Register User
//     const username = "testuser";
//     const email = "testuser@example.com";
//     const password = "password123";
//     app.users.push(new User(username, email, password));
//     const registeredUser = app.users.find(user => user.email === email);
//     assert(registeredUser, "User registration failed.");
//     assert.strictEqual(registeredUser.username, username, "Username mismatch after registration.");
//     assert.strictEqual(registeredUser.email, email, "Email mismatch after registration.");

//     // Admin creates menu
//     const dishType = "veg";
//     const dishName = "Paneer Butter Masala";
//     const dishPrice = 250;
//     const adminDish = new Dish(dishType, dishName, dishPrice);
//     app.dishes.push(adminDish);
//     const menuDish = app.dishes.find(dish => dish.name === dishName);
//     assert(menuDish, "Menu creation by admin failed.");
//     assert.strictEqual(menuDish.type, dishType, "Dish type mismatch.");
//     assert.strictEqual(menuDish.price, dishPrice, "Dish price mismatch.");

//     // User login and order
//     const user = app.users.find(user => user.email === email && user.password === password);
//     assert(user, "User login failed.");
//     const orderQuantity = 2;
//     const order = new Order(menuDish.name, menuDish.price, new Date().toLocaleString());
//     user.orders.push(order);
//     assert(user.orders.length > 0, "Order creation failed.");
//     const userOrder = user.orders[0];
//     assert.strictEqual(userOrder.dish, menuDish.name, "Dish name mismatch in order.");
//     assert.strictEqual(userOrder.status, "pending", "Initial order status mismatch.");

//     // Admin updates order status to 'in-progress'
//     userOrder.status = "in-progress";
//     userOrder.info = "Preparing your food.";
//     const updatedOrder = user.orders[0];
//     assert.strictEqual(updatedOrder.status, "in-progress", "Order status update failed.");
//     assert.strictEqual(updatedOrder.info, "Preparing your food.", "Order info update mismatch.");

//     // Check order history on user profile
//     const historyOrder = user.orders.find(order => order.dish === menuDish.name);
//     assert(historyOrder, "Order not found in user profile history.");
//     assert.strictEqual(historyOrder.status, "in-progress", "Order status mismatch in history.");
//     assert.strictEqual(historyOrder.info, "Preparing your food.", "Order info mismatch in history.");

//     console.log("All test cases passed!");
// })();
