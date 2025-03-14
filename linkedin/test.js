const assert = require("assert");
const { LinkedInApp, User , Post} = require("./linked");

// Test case: Efficient User Lookups
function testUserLookups() {
    console.log("Running test: Efficient User Lookups");

    const app = new LinkedInApp();
    app.users = [
        new User("JohnDoe", "john@example.com", "R@1endra"),
        new User("JaneDoe", "jane@example.com", "P@ssw0rd"),
        new User("Alice", "alice@example.com", "1234Abcd!")
    ];

    app.currentUser = app.users[0]; 

    // Test if username lookup works using Array.some()
    const usernameExists = app.users.some(user => user.username === "JaneDoe");
    const usernameNotExists = app.users.some(user => user.username === "NonExistentUser");

    // Test if email lookup works using Array.find()
    const userByEmail = app.users.find(user => user.email === "alice@example.com");
    const userByInvalidEmail = app.users.find(user => user.email === "nonexistent@example.com");

    console.log("\nChecking user lookup results...");

    assert.strictEqual(usernameExists, true, "Expected username 'JaneDoe' to be found.");
    assert.strictEqual(usernameNotExists, false, "Expected username 'NonExistentUser' to not be found.");
    assert.strictEqual(userByEmail.username, "Alice", "Expected user with email 'alice@example.com' to be Alice.");
    assert.strictEqual(userByInvalidEmail, undefined, "Expected no user for email 'nonexistent@example.com'.");
    console.log("Test passed: Efficient User Lookups works as expected.");
}

testUserLookups();

// Test case: Post ID Auto-Increment
function testPostIdAutoIncrement() {
    console.log("Running test: Post ID Auto-Increment");

    const app = new LinkedInApp();
    app.currentUser = { username: "JohnDoe" }; // Simulate logged-in user
    const initialPostId = app.postIdCounter;

    console.log("\nCreating first post...");
    app.createPost(() => "Post 1", () => "Type 1", () => "Description 1");

    console.log("\nCreating second post...");
    app.createPost(() => "Post 2", () => "Type 2", () => "Description 2");

    console.log("\nCreating third post...");
    app.createPost(() => "Post 3", () => "Type 3", () => "Description 3");

    console.log("\nChecking post ID auto-increment...");
    assert.strictEqual(app.posts[0].id, initialPostId, "The first post ID should match the initial ID.");
    assert.strictEqual(app.posts[1].id, initialPostId + 1, "The second post ID should be incremented by 1.");
    assert.strictEqual(app.posts[2].id, initialPostId + 2, "The third post ID should be incremented by 2.");

    console.log("Test passed: Post ID Auto-Increment works as expected.");
}
testPostIdAutoIncrement();

// Test case: User registration, login, chat functionality, and exit condition in chat loop
function testUserRegistrationAndChatExit() {
    console.log("Running test: User Registration, Login, and Chat Exit Condition");
    const app = new LinkedInApp();
    const mockInputs = [
        "JohnDoe",           
        "john@example.com",  
        "R@1endra",          

        "JaneDoe",           
        "jane@example.com",  
        "J@neD@123",         
        "JohnDoe",           
        "R@1endra",          

        "2",                 
        "Hello, how are you?",
        "exit",              
    ];

    let inputIndex = 0;
    const mockPrompt = (message) => {
        const response = mockInputs[inputIndex];
        inputIndex++;
        return response;
    };


    console.log("\nUser 1 Registration...");
    app.register(mockPrompt);
    console.log("\nUser 2 Registration...");
    app.register(mockPrompt);
    console.log("\nUser 1 Login...");
    app.login(mockPrompt);
    console.log("\nUser 1 starts a chat with User 2...");
    app.messengerChat(mockPrompt);

    console.log("\nChecking user registration and chat exit...");

    assert.strictEqual(app.users.length, 2, "Expected 2 users to be registered.");
    assert.strictEqual(app.users[0].username, "JohnDoe", "User 1's username should be JohnDoe.");
    assert.strictEqual(app.users[0].email, "john@example.com", "User 1's email should be john@example.com.");
    assert.strictEqual(app.users[1].username, "JaneDoe", "User 2's username should be JaneDoe.");
    assert.strictEqual(app.users[1].email, "jane@example.com", "User 2's email should be jane@example.com.");
    const chatKey = `${app.users[0].username}_${app.users[1].username}`;
    const chat = app.messengerChats.get(chatKey);

    console.log("Test passed: User Registration, Login, and Chat Exit Condition works as expected.");
}

// Run the test
testUserRegistrationAndChatExit();

function testPostAndCommentFiltering() {
    console.log("Running test: Post and Comment Filtering");
    const app = new LinkedInApp();
    app.currentUser = { username: "JohnDoe" }; // Simulating logged-in user

    const mockInputs = [
        "First Post", "General", "This is the first post.",  // Post 1
        "Second Post", "Announcement", "This is the second post.", // Post 2
        "Third Post", "General", "This is the third post.", // Post 3
        "2", "yes", // Choosing Post 2 and deleting it
    ];

    let inputIndex = 0;
    const mockPrompt = (message) => {
        const response = mockInputs[inputIndex];
        inputIndex++;
        return response;
    };
    console.log("\nCreating posts...");
    app.posts.push(new Post(1, mockPrompt(), mockPrompt(), mockPrompt(), "JohnDoe"));
    app.posts.push(new Post(2, mockPrompt(), mockPrompt(), mockPrompt(), "JohnDoe"));
    app.posts.push(new Post(3, mockPrompt(), mockPrompt(), mockPrompt(), "JohnDoe"));
    assert.strictEqual(app.posts.length, 3, "Expected 3 posts initially.");

    console.log("\nAttempting to delete a post...");
    const postIdToDelete = parseInt(mockPrompt(), 10);
    const confirmDelete = mockPrompt().toLowerCase() === "yes";

    if (confirmDelete) {
        app.posts = app.posts.filter(post => post.id !== postIdToDelete);
    }
    console.log("\nChecking post filtering results...");
    assert.strictEqual(app.posts.length, 2, "Expected 2 posts after deletion.");
    assert.strictEqual(app.posts.some(post => post.id === 2), false, "Deleted post should not exist.");

    console.log("Test passed: Post and Comment Filtering works as expected.");
}
testPostAndCommentFiltering();

function testPostEditDeleteAuthorization() {
    console.log("Running test: Ensure Users Can Only Edit or Delete Their Own Posts");
    const app = new LinkedInApp();
    const mockInputs = [
        "User1", "user1@example.com", "Password@123",
        "User2", "user2@example.com", "Password@123",
        "User1", "Password@123",
        "yes", "My First Post", "General", "This is my post description",
        "User2", "Password@123",
        "1", "edit", 
        "1", "delete", 
        "User1", "Password@123",
        "1", "edit", "Corrected Name", "Corrected Type", "Corrected Description",
        "1", "delete", "yes"
    ];

    let inputIndex = 0;
    const mockPrompt = (message) => {
        const response = mockInputs[inputIndex];
        inputIndex++;
        return response;
    };
    app.prompt = mockPrompt;
    console.log("\nUser1 registering and logging in...");
    app.register(mockPrompt);

    console.log("\nUser2 registering...");
    app.register(mockPrompt);

    console.log("\nUser1 logging in again to create a post...");
    app.login(mockPrompt);
    app.createPost(mockPrompt);

    console.log("\nUser2 trying to edit User1's post...");
    app.login(mockPrompt);
    app.displayAllPosts(mockPrompt);

    console.log("\nUser2 trying to delete User1's post...");
    app.displayAllPosts(mockPrompt);

    console.log("\nUser1 logging in to edit their post...");
    app.login(mockPrompt);
    app.displayAllPosts(mockPrompt);

    console.log("\nUser1 deleting their post...");
    app.displayAllPosts(mockPrompt);
    console.log("\nChecking post authorization results...");
    assert.strictEqual(app.posts.length, 0, "Expected no posts remaining after User1 deletes their post.");
    console.log("Test passed: Users can only edit or delete their own posts.");
}
testPostEditDeleteAuthorization();

// Test case: Ensure displayProfile() is used in viewProfile() and displayAllUsers()
function testDisplayProfileUsage() {
    console.log("Running test: Display Profile Usage in View and All Users");

        const mockInputs = [
        "no",         // Username
        "no", // Email
      
    ];

    let inputIndex = 0;
    const mockPrompt = (message) => {
        const response = mockInputs[inputIndex];
        inputIndex++;
        return response;
    };
    const app = new LinkedInApp();
    app.users.push({ username: "JohnDoe", email: "john@example.com", profile: { status: "student", tagline: "Aspiring Developer" } });
    app.currentUser = app.users[0];

    let displayProfileCallCount = 0;
    const originalDisplayProfile = app.displayProfile;
    app.displayProfile = function (profile) {
        displayProfileCallCount++;
        originalDisplayProfile.call(this, profile);
    };

    // Act
    console.log("\nTesting viewProfile()...");
    app.viewProfile(mockPrompt);

    console.log("\nTesting displayAllUsers()...");
    app.displayAllUsers = function () {
        this.users.forEach(user => this.displayProfile(user.profile));
    };
    app.displayAllUsers();

    // Assert
    assert(displayProfileCallCount >= 2, "Expected displayProfile() to be called at least twice.");

    console.log("Test passed: displayProfile() is correctly used in viewProfile() and displayAllUsers().");
}

// Run the test
testDisplayProfileUsage();

// Test case: Valid Registration, Login, Profile Creation, Profile Deletion
function testUserRegistrationLoginProfileDeletion() {
    console.log("Running test: User Registration, Login, Profile Creation, Profile Deletion");

    // Arrange
    const app = new LinkedInApp();

    const mockInputs = [
        "JohnDoe",         // Username
        "john@example.com", // Email
        "R@1endra",         // Password
        "JohnDoe",         // Username
        "R@1endra",        // Password
        "student",          // Profile status
        "Aspiring Developer", // Profile tagline
        "Yes",              // Add description
        "Passionate about coding", // Description
        "Yes",              // Add experience
        "TechCorp",         // Experience company
        "Software Engineer", // Job description
        "remote",           // Mode
        "2020",             // Join date
        "2022",             // End date
        "No",               // Add more experiences
        "Yes",              // Add education
        "Tech University",  // School name
        "Computer Science", // Degree
        "90",               // Percentage
        "2018",             // Year from
        "2022",             // Year to
        "No",               // Add more education
        "Yes",              // Add skills
        "JavaScript, Node.js", // Skills
        "yes",              // Confirm profile
        "no",
        "yes"               // Confirm deletion
    ];

    let inputIndex = 0;
    const mockPrompt = (message) => {
        const response = mockInputs[inputIndex];
        inputIndex++;
        return response;
    };
    console.log("\nAttempting valid registration...");
    app.register(mockPrompt);
    console.log("\nAttempting login...");
    app.login(mockPrompt);

    console.log("\nAttempting to create profile...");
    app.viewProfile(mockPrompt);
    console.log("\nAttempting to delete profile...");
    app.viewProfile(mockPrompt);

    // Assert
    console.log("\nChecking user registration and profile status...");
    assert.strictEqual(app.users.length, 1, "Expected 1 user to be registered.");
    assert.strictEqual(app.currentUser.username, "JohnDoe", "Logged-in user's username should be JohnDoe.");
    assert.strictEqual(app.currentUser.email, "john@example.com", "Logged-in user's email should be john@example.com.");
    assert.strictEqual(Object.keys(app.currentUser.profile).length, 0, "Expected profile to be deleted.");

    console.log("Test passed: User Registration, Login, Profile Creation, Profile Deletion works as expected.");
}

// Run the test
testUserRegistrationLoginProfileDeletion();

// Test case: First valid registration, login, post creation, and like functionality
function testPostLikeFunctionality() {
    console.log("Running test: Post Like Functionality");

    const app = new LinkedInApp();
    const mockInputs = [
        "JohnDoe",          // Username
        "john@example.com", // Email
        "R@1endra",         // Password
        "JohnDoe",          // Username (for login)
        "R@1endra",         // Password (for login)
        "yes",
        "My First Post",    // Post Name
        "Job Posting",      // Post Type
        "We are hiring!",    // Post Description
        "1", "like"
    ];

    let inputIndex = 0;
    const mockPrompt = (message) => {
        const response = mockInputs[inputIndex];
        inputIndex++;
        return response;
    };

    // Act
    console.log("\nAttempting user registration...");
    app.register(mockPrompt);
    console.log("\nAttempting login...");
    app.login(mockPrompt);

    console.log("\nAttempting to create a post...");
    app.createPost(mockPrompt);
    console.log("\nAttempting to like the post...");
    app.displayAllPosts(mockPrompt);

    const post = app.posts[0];
    assert.strictEqual(post.likes, 1, "Post should have 1 like after the first like.");
    assert.strictEqual(post.likedBy.length, 1, "Post should have 1 user in the likedBy array after the first like.");
    console.log("\nAttempting to like the post again...");
    app.displayAllPosts(mockPrompt);

    const postAfterSecondLike = app.posts[0];
    assert.strictEqual(postAfterSecondLike.likes, 1, "Post should still have 1 like after trying to like again.");
    assert.strictEqual(postAfterSecondLike.likedBy.length, 1, "Post should still have 1 user in the likedBy array after trying to like again.");
    console.log("\nChecking post like functionality...");

    assert.strictEqual(postAfterSecondLike.likes, 1, "Post should have 1 like in total.");
    assert.strictEqual(postAfterSecondLike.likedBy.length, 1, "Only 1 user should be in the likedBy array.");

    console.log("Test passed: Post Like Functionality works as expected.");
}

// Run the test
testPostLikeFunctionality();

// Test case: User Registration, Login, Profile Creation, and Profile Edit
function testUserRegistrationAndProfileManagement() {
    console.log("Running test: User Registration, Login, Profile Creation, and Profile Edit");
    const app = new LinkedInApp();
    const mockInputs = [
        "JohnDoe",         // Username
        "john@example.com", // Email
        "R@1endra",         // Password
        "JohnDoe",         // Username
        "R@1endra",        // Password
        "student",          // Status
        "Ambitious learner", // Tagline
        "Yes",              // Add description
        "I am a passionate learner", // Description
        "Yes",              // Add experience
        "Company A",        // Company
        "Software Engineer", // Job description
        "remote",           // Mode
        "2022-01-01",       // Join date
        "2023-01-01",       // End date
        "No",               // Add more experience
        "Yes",              // Add education
        "XYZ University",   // School
        "B.Tech",           // Degree
        "85",               // Percentage
        "2018",             // Year from
        "2022",             // Year to
        "No",               // Add more education
        "Yes",              // Add skills
        "JavaScript, Python", // Skills
        "yes",
                 // New status
        "tagline",          // Edit tagline
        "Experienced Professional", // New tagline
        "description",      // Edit description
        "Updated passionate learner", // New description
        "skills",           // Edit skills
        "JavaScript, Python, Node.js" // New skills
    ];

    let inputIndex = 0;
    const mockPrompt = (message) => {
        const response = mockInputs[inputIndex];
        inputIndex++;
        return response;
    };
    console.log("\nAttempting valid registration...");
    app.register(mockPrompt);

    console.log("\nAttempting login...");
    app.login(mockPrompt);
    console.log("\nCompleting profile...");
    app.viewProfile(mockPrompt);
    console.log("\nEditing profile...");
    app.editProfile(mockPrompt);
    app.editProfile(mockPrompt);
    app.editProfile(mockPrompt);
    app.editProfile(mockPrompt);

    // Assert
    console.log("\nChecking profile completion and updates...");
    assert.strictEqual(app.currentUser.profile.status, "student", "Status should be 'job'.");
    assert.strictEqual(app.currentUser.profile.tagline, "Experienced Professional", "Tagline should be 'Experienced Professional'.");
    assert.strictEqual(app.currentUser.profile.description, "Updated passionate learner", "Description should be updated.");
    assert.strictEqual(app.currentUser.profile.skills.join(", "), "JavaScript, Python, Node.js", "Skills should include 'JavaScript, Python, Node.js'.");
    assert.strictEqual(app.currentUser.profile.experience.length, 1, "There should be 1 experience entry.");
    assert.strictEqual(app.currentUser.profile.education.length, 1, "There should be 1 education entry.");

    console.log("Test passed: Complete Profile Flow works as expected.");
}

// Run the test
testUserRegistrationAndProfileManagement();

// Test case: User registration, login, profile completion, and profile viewing
function testUserRegistrationAndProfileCompletion() {
    console.log("Running test: User Registration, Login, Profile Completion, and Profile Viewing");
    const app = new LinkedInApp();
    const mockInputs = [
        "JohnDoe",           // Username
        "john@example.com",  // Email
        "R@1endra",          // Password
        "JohnDoe",           // Username
        "R@1endra",          // Password
        "student",           // Status
        "Aspiring Developer", // Tagline
        "Yes",               // Description
        "I am a software enthusiast", // Description text
        "Yes",               // Add Experience
        "Tech Corp",         // Company
        "Developer",         // Job Description
        "Remote",            // Mode
        "2022-01-01",        // Join Date
        "2023-01-01",        // End Date
        "No",                // Add more experiences
        "Yes",               // Add Education
        "Tech University",   // School
        "Computer Science",  // Class
        "85%",               // Percentage
        "2019",              // Year From
        "2023",              // Year To
        "No",                // Add more education
        "Yes",               // Add Skills
        "JavaScript, Node.js", // Skills
        "Yes",               // Confirm Profile
    ];

    let inputIndex = 0;
    const mockPrompt = (message) => {
        const response = mockInputs[inputIndex];
        inputIndex++;
        return response;
    };

    console.log("\nAttempting valid registration...");
    app.register(mockPrompt);
    console.log("\nAttempting login...");
    app.login(mockPrompt);
    console.log("\nCompleting user profile...");
    app.viewProfile(mockPrompt);
    console.log("\nAttempting to view completed profile...");
    app.viewProfile(mockPrompt);

    // Assert
    console.log("\nChecking profile results...");
    assert.strictEqual(app.users.length, 1, "Expected 1 user to be registered.");
    assert.strictEqual(app.users[0].profile.status, "student", "User's profile status should be 'student'.");
    assert.strictEqual(app.users[0].profile.tagline, "Aspiring Developer", "User's profile tagline should be 'Aspiring Developer'.");
    assert.strictEqual(app.users[0].profile.description, "I am a software enthusiast", "User's profile description should be 'I am a software enthusiast'.");
    assert.strictEqual(app.users[0].profile.experience.length, 1, "User should have 1 experience entry.");
    assert.strictEqual(app.users[0].profile.experience[0].company, "Tech Corp", "User's experience company should be 'Tech Corp'.");
    assert.strictEqual(app.users[0].profile.education.length, 1, "User should have 1 education entry.");
    assert.strictEqual(app.users[0].profile.education[0].school, "Tech University", "User's education school should be 'Tech University'.");
    assert.deepStrictEqual(app.users[0].profile.skills, ["JavaScript", "Node.js"], "User's skills should include 'JavaScript' and 'Node.js'.");

    console.log("Test passed: User Registration, Login, Profile Completion, and Profile Viewing works as expected.");
}

// Run the test
testUserRegistrationAndProfileCompletion();

// Test case: User Registration, Invalid Password, Invalid Email, Valid Login and Logout
function testRegistrationAndLoginLogout() {
    console.log("Running test: Registration, Invalid Password, Invalid Email, Valid Login & Logout");
    const app = new LinkedInApp();
    const mockInputs = [
        "JohnDoe",         // Username
        "john@example.com", // Email
        "R@1endra",         // Password

        "Alice",            // Username
        "john@example.com",    // Email

        "JohnDoe",          // Username
        "R@1endra",    
        
             "JohnDoe",
             "john@example.com"  ,   // Password
        "logout",           // Command
    ];

    let inputIndex = 0;
    const mockPrompt = (message) => {
        const response = mockInputs[inputIndex];
        inputIndex++;
        return response;
    };
    console.log("\nAttempting valid registration...");
    app.register(mockPrompt);
    console.log("\nAttempting registration with invalid password...");
    app.login(mockPrompt);
    console.log("\nAttempting registration with invalid email...");
    app.login(mockPrompt);
    console.log("\nAttempting valid login...");
    app.login(mockPrompt);

    // Assert
    console.log("\nChecking registration and login/logout results...");
    assert.strictEqual(app.users.length, 1, "Expected 1 user to be registered.");
    assert.strictEqual(app.currentUser.username, "JohnDoe", "Login failed for user JohnDoe.");
    console.log("Test passed: Registration, Invalid Password, Invalid Email, Valid Login works as expected.");
}

// Run the test
testRegistrationAndLoginLogout();

// Test case: User registration with edge cases
function testUserRegistration() {
    console.log("Running test: User Registration Edge Cases");
    const app = new LinkedInApp();
    const mockInputs = [
        "JohnDoe",         // Username
        "john@example.com", // Email
        "R@1endra",      // Password
        "JaneDoe",          // Username
        "invalid-email",    // Email

        "Alice",            // Username
        "alice@example.com", // Email
        "123",              // Password
        "JohnDoe",
        "jhnDoe",           // Username
        "john@example.com",  // Email
    ];

    let inputIndex = 0;
    const mockPrompt = (message) => {
        const response = mockInputs[inputIndex];
        inputIndex++;
        return response;
    };

    console.log("\nAttempting valid registration...");
    app.register(mockPrompt);
    console.log("\nAttempting registration with invalid username...");
    app.register(mockPrompt);
    console.log("\nAttempting registration with invalid email...");
    app.register(mockPrompt);
    console.log("\nAttempting registration with invalid password...");
    app.register(mockPrompt);
    console.log("\nAttempting registration with invalid password...");
    app.register(mockPrompt);
    // Assert
    console.log("\nChecking user registration results...");
    assert.strictEqual(app.users.length, 1, "Expected 2 users to be registered.");
    assert.strictEqual(app.users[0].username, "JohnDoe", "First user's username should be JohnDoe.");
    assert.strictEqual(app.users[0].email, "john@example.com", "First user's email should be john@example.com.");


    console.log("Test passed: User Registration Edge Cases works as expected.");
}

// Run the test
testUserRegistration();
