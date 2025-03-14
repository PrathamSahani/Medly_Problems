const assert = require("assert");
const {  UserManager, BlogManager, BlogApp, InputValidator} = require("./main")

function testUserRegistrationLoginCreateViewProfile() {
    console.log("Running test: ViewProfile Method");

    const app = new BlogApp();
    const mockInputs = [
        "JohnDoe",           
        "john@example.com",  
        "R@1endra",           
        "JohnDoe",           
        "R@1endra",

        "Private Blog Title", 
        "Tech",               
        "This is a private blog description.", 
        "yes",                
                         
        "Public Blog Title",  
        "Lifestyle",          
        "This is a public blog description.", 
        "no",                 

        "1", 
    ];

    let inputIndex = 0;
    const mockPrompt = (message) => {
        const response = mockInputs[inputIndex];
        inputIndex++;
        return response;
    };

    console.log("\nUser Registration...");
    app.register(mockPrompt);

    console.log("\nUser Login...");
    app.login(mockPrompt);

    console.log("\nCreating private and public blogs...");
    app.createBlog(mockPrompt);  
    app.createBlog(mockPrompt);  

    console.log("\nViewing profile...");
    app.viewProfile(mockPrompt);

    console.log("\nChecking profile details...");
    const userProfile = UserManager.users.get(UserManager.getLoggedInUser());
    const userPrivateBlogs = BlogManager.getPrivateBlogs(UserManager.getLoggedInUser());
    const userPublicBlogs = BlogManager.getPublicBlogs().filter(blog => blog.createdBy === UserManager.getLoggedInUser());

    console.log(`Profile of ${userProfile.username}:`);
    console.log("Email: " + userProfile.email);
    console.log("Private Blogs: ", userPrivateBlogs.map(b => b.metadata.blogTitle)); 
    console.log("Public Blogs: ", userPublicBlogs.map(b => b.metadata.blogTitle));   

    assert.strictEqual(userProfile.username, "JohnDoe", "Username should be correct.");
    assert.strictEqual(userProfile.email, "john@example.com", "Email should be correct.");
    assert.strictEqual(userPrivateBlogs.length, 1, "There should be one private blog.");
    assert.strictEqual(userPublicBlogs.length, 1, "There should be one public blog.");
    assert.strictEqual(userPrivateBlogs[0].metadata.blogTitle, "Private Blog Title", "Private blog title should be correct.");
    assert.strictEqual(userPublicBlogs[0].metadata.blogTitle, "Public Blog Title", "Public blog title should be correct.");
}

testUserRegistrationLoginCreateViewProfile();
function testUserRegistrationLoginCreateViewProfile() {
    console.log("Running test: ViewProfile Method");

    const app = new BlogApp();
    const mockInputs = [
        "JohnDoe",           // Username
        "john@example.com",  // Email
        "R@1endra",           // Password
        "JohnDoe",           // Login Username
        "R@1endra",           // Login Password

        "Private Blog Title", // Blog 1 Title
        "Tech",               // Blog 1 Type
        "This is a private blog description.", // Blog 1 Description
        "yes",                // Blog 1 Private
                         
        "Public Blog Title",  // Blog 2 Title
        "Lifestyle",          // Blog 2 Type
        "This is a public blog description.", // Blog 2 Description
        "no",                 // Blog 2 Public

        "1", // Option to View Profile
    ];

    let inputIndex = 0;
    const mockPrompt = (message) => {
        const response = mockInputs[inputIndex];
        inputIndex++;
        return response;
    };

    console.log("\nUser Registration...");
    app.register(mockPrompt);

    console.log("\nUser Login...");
    app.login(mockPrompt);

    console.log("\nCreating private and public blogs...");
    app.createBlog(mockPrompt);  
    app.createBlog(mockPrompt);  

    console.log("\nViewing profile...");
    app.viewProfile(mockPrompt);

    console.log("\nChecking profile details...");
    const userProfile = UserManager.users.get(UserManager.getLoggedInUser());
    const userPrivateBlogs = BlogManager.getPrivateBlogs(UserManager.getLoggedInUser());
    const userPublicBlogs = BlogManager.getPublicBlogs().filter(blog => blog.createdBy === UserManager.getLoggedInUser());

    console.log(`Profile of ${userProfile.username}:`);
    console.log("Email: " + userProfile.email);
    console.log("Private Blogs: ", userPrivateBlogs.map(b => b.metadata.blogTitle)); // Expecting Private Blog Title
    console.log("Public Blogs: ", userPublicBlogs.map(b => b.metadata.blogTitle));   // Expecting Public Blog Title

    assert.strictEqual(userProfile.username, "JohnDoe", "Username should be correct.");
    assert.strictEqual(userProfile.email, "john@example.com", "Email should be correct.");
    assert.strictEqual(userPrivateBlogs.length, 1, "There should be one private blog.");
    assert.strictEqual(userPublicBlogs.length, 1, "There should be one public blog.");
    assert.strictEqual(userPrivateBlogs[0].metadata.blogTitle, "Private Blog Title", "Private blog title should be correct.");
    assert.strictEqual(userPublicBlogs[0].metadata.blogTitle, "Public Blog Title", "Public blog title should be correct.");
}

testUserRegistrationLoginCreateViewProfile();


// function testLoginWhileAlreadyLoggedIn() {
//     console.log("Running test: Login While Already Logged In");

//     const app = new BlogApp();
//     const mockInputs = [
//         "JohnDoe",           
//         "john@example.com",  
//         "R@1endra",           
//         "JohnDoe",           
//         "R@1endra",           

//         "1", // Trying to login again while logged in
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     console.log("\nUser Registration...");
//     app.register(mockPrompt);
//     console.log("\nUser Login...");
//     app.login(mockPrompt); 

//     console.log("\nTrying to log in again while already logged in...");
//     const result = app.login(mockPrompt);
    
//     // Simulating the expected behavior when login is attempted while logged in
//     if (UserManager.getLoggedInUser() !== null) {
//         console.log("Already logged in. Please log out before attempting to login again.");
//     } else {
//         console.log("Login failed. Please try again.");
//     }

//     console.log("\nChecking if the login status is correct...");
//     assert.strictEqual(UserManager.getLoggedInUser(), "JohnDoe", "User should already be logged in.");
// }

// testLoginWhileAlreadyLoggedIn();

// function testUserRegistrationLoginCreateDeleteBlogs() {
//     console.log("Running test: DeleteBlog Method");

//     const app = new BlogApp();
//     const mockInputs = [
//         "JohnDoe",           
//         "john@example.com",  
//         "R@1endra",  

//         "JaneDoe",           
//         "jane@example.com",  
//         "J@neD@123",

//         "JohnDoe",           
//         "R@1endra",          

//         "Private Blog Title",
//         "Tech",              
//         "This is a private blog description.", 
//         "yes",               
                         
//         "Public Blog Title", 
//         "Lifestyle",         
//         "This is a public blog description.", 
//         "no",                

//         "1",
//         "1",

//         "JaneDoe",            
//         "J@neD@123",

//         "2", "1", 

//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     console.log("\nUser 1 Registration...");
//     app.register(mockPrompt);
//     console.log("\nUser 2 Registration...");
//     app.register(mockPrompt);
//     console.log("\nUser 1 Login...");
//     app.login(mockPrompt);

//     console.log("\nCreating private blog...");
//     app.createBlog(mockPrompt);  
//     app.createBlog(mockPrompt);  

//     console.log("\nDeleting private blog...");
//     app.deleteBlog(mockPrompt);  

//     console.log("\nLogging out User 1...");
//     app.logout();

//     console.log("\nUser 2 Login...");
//     app.login(mockPrompt);

//     console.log("\nUser 2 tries to delete User 1's public blog...");
//     app.deleteBlog(mockPrompt);  

//     console.log("\nChecking blog deletion...");
//     assert.strictEqual(BlogManager.getPrivateBlogs(UserManager.getLoggedInUser()).length, 0, "Private blog should be deleted.");
//     assert.strictEqual(BlogManager.getPublicBlogs().filter(blog => blog.createdBy === "JohnDoe").length, 1, "User 2 should not delete User 1's public blog.");
// }

// testUserRegistrationLoginCreateDeleteBlogs();





// function testCreateBlog() {
//     console.log("Running test: CreateBlog Method");

//     const app = new BlogApp();
//     const mockInputs = [
//         "john",
//         "john@gmail.com",
//         "john@1endra",

//         "john",
//         "john@1endra",

//         "My First Blog",   // blog title
//         "Tech",            // blog type
//         "This is a tech blog.", // blog description
//         "no",             // isPrivate

//         "",   // blog title
//         "Tech",            // blog type
//         "This is a tech blog.", // blog description
//         "yes",   

//         "Title",   // blog title
//         "",            // blog type
//         "This is a tech blog.", // blog description
//         "yes",   

        
//         "Title",   // blog title
//         "op",            // blog type
//         "", // blog description
//         "yes",
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     console.log("\nUser Registration...");
//     app.register(mockPrompt);
    
//     console.log("\nUser Login...");
//     app.login(mockPrompt);

//     console.log("\nCreating a valid blog...");
//     app.createBlog(mockPrompt);

//     console.log("\nCreating a blog with empty title...");
//     mockInputs[0] = "";  // empty blog title
//     app.createBlog(mockPrompt);

//     console.log("\nCreating a blog with empty type...");
//     mockInputs[1] = "";  // empty blog type
//     app.createBlog(mockPrompt);

//     console.log("\nCreating a blog with empty description...");
//     mockInputs[2] = "";  // empty blog description
//     app.createBlog(mockPrompt);

//     console.log("\nCreating a blog with invalid type...");
//     mockInputs[1] = "Invalid Type!";  // invalid blog type
    
    
//     // Validate if a blog was created successfully
//     assert.strictEqual(BlogManager.getPublicBlogs().length, 1, "There should be one public blog.");
    
//     // Check if empty strings are handled properly
//     assert.strictEqual(BlogManager.getPublicBlogs()[0].metadata.blogTitle, "My First Blog", "Blog title should not be empty.");
//     assert.strictEqual(BlogManager.getPublicBlogs()[0].metadata.blogType, "Tech", "Blog type should not be empty.");
//     assert.strictEqual(BlogManager.getPublicBlogs()[0].metadata.blogDescription, "This is a tech blog.", "Blog description should not be empty.");
// }

// testCreateBlog();



// function testUserRegistrationLoginAndProfileDeletion() {
//     console.log("Running test: DeleteProfile Method");

//     const app = new BlogApp();
//     const mockInputs = [
//         "JohnDoe",             // Username for registration
//         "john@example.com",    // Email for registration
//         "Pass123!",            // Password for registration

//         "JohnDoe",             // Username for login
//         "Pass123!",            // Password for login

//         "no",                  // User does not want to edit profile
//         "yes",                 // User wants to delete profile
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };
//     console.log("\nUser Registration...");
//     app.register(mockPrompt);
    
//     console.log("\nUser Login...");
//     app.login(mockPrompt);

//     console.log("\nUser Viewing Profile...");
//     app.viewProfile(mockPrompt);
    
//     console.log("\nChecking user registration, login, and profile deletion...");
//     assert.strictEqual(UserManager.users.size, 0, "User should be deleted after profile deletion.");

//     // Verify blogs are also deleted
//     const userBlogs = BlogManager.getPublicBlogs().filter(blog => blog.createdBy === "JohnDoe");
//     const userPrivateBlogs = BlogManager.getPrivateBlogs("JohnDoe");

//     assert.strictEqual(userBlogs.length, 0, "User's public blogs should be deleted after profile deletion.");
//     assert.strictEqual(userPrivateBlogs.length, 0, "User's private blogs should be deleted after profile deletion.");
// }

// testUserRegistrationLoginAndProfileDeletion();



// function testUpdateBlogCreatorAndDeleteAllUserBlogs() {
//     console.log("Running test: updateBlogCreator and deleteAllUserBlogs Methods");

//     const app = new BlogApp();
//     const mockInputs = [
//         "Alice",           
//         "alice@example.com",  
//         "SecurePass123",     

//         "Alice",           
//         "SecurePass123",     

//         "Tech Blog",        
//         "Technology",      
//         "A blog about tech.", 
//         "no",               
//         "Bob",               
//         "bob@example.com",  

//         "Bob",               
//         "bob@example.com",  
//     ];

//     let inputIndex = 0;
//     let outputStream = [];

//     const mockPrompt = (message) => {
//         outputStream.push(message);

//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     console.log("\nUser Registration...");
//     app.register(mockPrompt);
//     console.log("\nUser Login...");
//     app.login(mockPrompt);
//     console.log("\nCreating Blog...");
//     app.createBlog(mockPrompt);
//     console.log("\nChanging Blog Creator...");
//     UserManager.updateProfile("Alice", "Bob", "bob@example.com");

//     console.log("\nDeleting All User Blogs...");
//     BlogManager.deleteAllUserBlogs("Bob");

//     console.log("\nChecking blog creator update and blog deletion...");
//     assert.strictEqual(BlogManager.getPublicBlogs().length, 0, "All public blogs should be deleted.");
//     const privateBlogs = BlogManager.getPrivateBlogs("Bob");
//     assert.strictEqual(privateBlogs.length, 0, "All private blogs should be deleted.");
//     assert.strictEqual(BlogManager.privateBlogs.has("Bob"), false, "Bob should have no private blogs.");
// }

// testUpdateBlogCreatorAndDeleteAllUserBlogs();



// function testUserRegistrationLoginAndBlogPrivacyChange() {
//     console.log("Running test: moveToPublic and moveToPrivate Methods");

//     const app = new BlogApp();
//     const mockInputs = [
//         "JohnDoe",           // Username for registration
//         "john@example.com",  // Email for registration
//         "SecurePass123",     // Password for registration

//         "JohnDoe",           // Username for login
//         "SecurePass123",     // Password for login

//                       // Creating private blog (yes for private)
//         "Private Blog Title", 
//         "Private Blog Type", 
//         "This is a private blog", 
//         "yes",
//         "yes",

//         "yes",               // Move the blog to public
//         "yes",               // Move the blog back to private
//     ];

//     let inputIndex = 0;
//     let outputStream = [];

//     const mockPrompt = (message) => {
//         outputStream.push(message);
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     console.log("\nUser Registration...");
//     app.register(mockPrompt);
//     console.log("\nUser Login...");
//     app.login(mockPrompt);

//     console.log("\nCreating Private Blog...");
//     app.createBlog(mockPrompt);

//     console.log("\nMoving Blog to Public...");
//     const userPrivateBlogs = BlogManager.getPrivateBlogs(UserManager.getLoggedInUser());
//     const blog = userPrivateBlogs[0]; // Assuming the first private blog is the one we created

//     BlogManager.moveToPublic(blog);
//     console.log("\nChecking Blog Privacy After Moving to Public...");
//     assert.strictEqual(blog.flags.isPrivate, false, "Blog should be public now.");
//     assert.strictEqual(BlogManager.getPublicBlogs().length, 1, "Blog should be in public blogs.");

//     console.log("\nMoving Blog Back to Private...");
//     BlogManager.moveToPrivate(blog);
//     console.log("\nChecking Blog Privacy After Moving Back to Private...");
//     assert.strictEqual(blog.flags.isPrivate, true, "Blog should be private again.");
//     assert.strictEqual(BlogManager.getPrivateBlogs(UserManager.getLoggedInUser()).length, 1, "Blog should be in private blogs.");
// }

// testUserRegistrationLoginAndBlogPrivacyChange();


// function testUserRegistrationLoginAndProfileEdit() {
//     console.log("Running test: EditProfile Method");

//     const app = new BlogApp();
//     const mockInputs = [
//         "JohnDoe",           // First user - username
//         "john@example.com",  // First user - email
//         "SecurePass123",     // First user - password

//         "JaneDoe",           // Second user - username
//         "jane@example.com",  // Second user - email
//         "AnotherPass456",    // Second user - password

//         "JohnDoe",           // Login with first user's username
//         "SecurePass123",     // Login with first user's password

//         // Profile edit attempts:
//         "yes",               // Do you want to edit your profile?
//         "JD",                // Invalid username (too short)
//          "john@gmail.com",

//          "yes",               // Do you want to edit your profile?
//         "John",                // Invalid username (too short)
//          "johncom",

//                 // Invalid email
//         "yes",               // Try to update with existing username
//         "JaneDoe",           // New valid username
//         "jane@example.com",
        
//           "yes",
//           "krishna",
//           "krishna@gmail.com"  // New valid email
//     ];

//     let inputIndex = 0;
//     let outputStream = [];

//     const mockPrompt = (message) => {
//         outputStream.push(message);
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     console.log("\nUser Registration...");
//     app.register(mockPrompt); // Register first user
//     app.register(mockPrompt); // Register second user

//     console.log("\nUser Login...");
//     app.login(mockPrompt);    // Login as first user

//     console.log("\nUser Editing Profile...");
//     app.viewProfile(mockPrompt); // Start editing profile
//     app.viewProfile(mockPrompt);
//     app.viewProfile(mockPrompt);
//     app.viewProfile(mockPrompt);


//     console.log("\nChecking user registration, login, and profile edit...");

//     // Test: Ensure 2 users are registered
//     assert.strictEqual(UserManager.users.size, 2, "Expected 2 users to be registered.");

//     // Test: Ensure logged in user is "JohnDoe" initially
//     assert.strictEqual(UserManager.getLoggedInUser(), "krishna", "Logged in user should be JohnDoe.");

//     // Test: Ensure the username is updated to "JaneDoe" after valid edit
//     const updatedUser = UserManager.users.get("krishna");
//     assert.strictEqual(updatedUser.email, "krishna@gmail.com", "Email should be updated.");

//     console.log("Test Passed: User registration, login, and profile edit successfully verified.");
// }

// testUserRegistrationLoginAndProfileEdit();



// function testInputValidatorAndUserActions() {
//     console.log("Running test: InputValidator Class ");

//     const mockInputs = [
//         "JohnDoe",           
//         "john@example.com",  
//         "Password123",       

//         "JaneDoe",           
//         "jane@example.com",  
//         "Jane@123",          

//         "JohnDoe",           
//         "Password123",       

//         "6",                
//         "no",               
//         "no"                
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     console.log("\nTesting InputValidator...");
//     assert.strictEqual(InputValidator.validateUsername("John"), true, "Valid username failed.");
//     assert.strictEqual(InputValidator.validateUsername("Jo"), false, "Invalid username passed.");
//     assert.strictEqual(InputValidator.validateEmail("john@example.com"), true, "Valid email failed.");
//     assert.strictEqual(InputValidator.validateEmail("john.com"), false, "Invalid email passed.");
//     assert.strictEqual(InputValidator.validatePassword("Pass123"), true, "Valid password failed.");
//     assert.strictEqual(InputValidator.validatePassword("12345"), false, "Invalid password passed.");
//     assert.strictEqual(InputValidator.isNotEmpty("Valid Input"), true, "Non-empty input failed.");
//     assert.strictEqual(InputValidator.isNotEmpty(""), false, "Empty input passed.");

//     console.log("\nTesting User Registration...");
//     assert.strictEqual(UserManager.register(mockPrompt(), mockPrompt(), mockPrompt()), true, "User 1 Registration failed.");
//     assert.strictEqual(UserManager.register(mockPrompt(), mockPrompt(), mockPrompt()), true, "User 2 Registration failed.");
    
//     console.log("\nTesting Duplicate Registration (Username)...");
//     assert.strictEqual(UserManager.register("JohnDoe", "newemail@example.com", "Password123"), false, "Duplicate username registration passed.");
    
//     console.log("\nTesting Duplicate Registration (Email)...");
//     assert.strictEqual(UserManager.register("NewUser", "john@example.com", "Password123"), false, "Duplicate email registration passed.");

//     console.log("\nTesting User Login...");
//     assert.strictEqual(UserManager.login(mockPrompt(), mockPrompt()), true, "User 1 Login failed.");
//     assert.strictEqual(UserManager.getLoggedInUser(), "JohnDoe", "Logged in user mismatch.");

//     console.log("\nTesting View Profile...");
//     const userProfile = UserManager.users.get(UserManager.getLoggedInUser());
//     assert.strictEqual(userProfile.username, "JohnDoe", "User profile username mismatch.");
//     assert.strictEqual(userProfile.email, "john@example.com", "User profile email mismatch.");
// }

// testInputValidatorAndUserActions();



// function testBlogApp() {
//     console.log("Running test: EditProfile Method");

//     const app = new BlogApp();
//     const mockInputs = [
//         "JohnDoe",
//         "john@example.com",  
//         "R@1endra",           

//         "JaneDoe",           
//         "jane@example.com",  
//         "J@neD@123",         

//         "JohnDoe",           
//         "R@1endra",          
        
//         "Private Blog",      
//         "Tech",
//         "Private blog about tech",  
//         "yes",               

//         "1","1",
//         "Updated Private Blog", 
//         "Tech",               
//         "Updated content",
        
//         "Public Blog",       
//         "Lifestyle",         
//         "Public blog about lifestyle", 
//         "no",                
//         "JaneDoe",           
//         "J@neD@123",         
//         "2", "1",
//         "Updated Public Blog", 
//         "Lifestyle",           
//         "Updated content for public blog" 

//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     console.log("\nUser 1 Registration...");
//     app.register(mockPrompt); 
//     console.log("\nUser 2 Registration...");
//     app.register(mockPrompt); 

//     console.log("\nUser 1 Login...");
//     app.login(mockPrompt); 

//     console.log("\nUser 1 creates a Private Blog...");
//     app.createBlog(mockPrompt); 

//     console.log("\nUser 1 edits the Private Blog...");
//     app.editBlog(mockPrompt); 

//     console.log("\nUser 1 creates a Public Blog...");
//     app.createBlog(mockPrompt); 

//     app.logout();

//     console.log("\nUser 2 logs in...");
//     app.login(mockPrompt); 

//     console.log("\nUser 2 edits User 1's Public Blog...");
//     app.editBlog(mockPrompt); 
//     assert.strictEqual(UserManager.users.size, 2, "Expected 2 users to be registered.");
//     assert.strictEqual(UserManager.getLoggedInUser(), "JaneDoe", "User 2 should be logged in.");
//     assert.strictEqual(BlogManager.publicBlogs.size, 1, "Expected 1 public blog.");
//     assert.strictEqual(BlogManager.privateBlogs.size, 1, "Expected 1 private blog.");
//     const privateBlog = BlogManager.getPrivateBlogs("JohnDoe")[0];
//     assert.strictEqual(privateBlog.metadata.blogTitle, "Updated Private Blog", "Private blog title should be updated.");
//     const publicBlog = BlogManager.getPublicBlogs()[0];
//     assert.strictEqual(publicBlog.metadata.blogTitle, "Updated Public Blog", "Public blog title should be updated.");
// }
// testBlogApp();

// function testViewPublicBlogs() {
//     console.log("Running test: View Public Blogs functionality");
//     const app = new BlogApp();
//     const mockInputs = [
//         "JohnDoe",          
//         "john@example.com", 
//         "R@1endra",         

//         "JaneDoe",          
//         "jane@example.com", 
//         "J@neD@123",        

//         "JohnDoe",          
//         "R@1endra",  
        
//         "Public Blog 1",
//         "Technology", 
//         "Description of Public Blog 1",
//         "no",

//         "2",                
//         "1",                
//         "exit",             
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };
//     console.log("\nUser 1 Registration...");
//     app.register(mockPrompt);

//     console.log("\nUser 2 Registration...");
//     app.register(mockPrompt);
//     console.log("\nUser 1 Login...");
//     app.login(mockPrompt);
//     console.log("\nUser 1 creates a public blog...");
//     app.createBlog(mockPrompt);
//     console.log("\nUser 1 viewing public blogs...");
//     app.viewPublicBlogs(mockPrompt);

//     console.log("\nChecking public blogs display and functionality...");
//     assert.strictEqual(UserManager.getLoggedInUser(), "JohnDoe", "User 1 should be logged in.");
//     const publicBlogs = BlogManager.getPublicBlogs();
//     assert.strictEqual(publicBlogs.length, 1, "There should be 1 public blog.");
//     assert.strictEqual(publicBlogs[0].metadata.blogTitle, "Public Blog 1", "The public blog title should match.");
//     assert.strictEqual(publicBlogs[0].metadata.blogType, "Technology", "The blog type should be Technology.");
//     assert.strictEqual(publicBlogs[0].metadata.blogDescription, "Description of Public Blog 1", "The blog description should match.");
// }

// // Run the test
// testViewPublicBlogs();

// function testUserRegistrationAndViewPrivateBlogs() {
//     console.log("Running test: viewPrivateBlogs Method");

//     const mockInputs = [
//         "JohnDoe",           
//         "john@example.com",  
//         "R@1endra",           

//         "JohnDoe",           
//         "R@1endra",          
//         "John's Private Blog", 
//         "Personal",          
//         "This is a private blog.", 
//         "yes",               
//         "2",                 
//         "1",                 
//         "exit",
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     const app = new BlogApp();

//     console.log("\nUser 1 Registration...");
//     app.register(mockPrompt); 

//     console.log("\nUser 1 Login...");
//     app.login(mockPrompt); 

//     console.log("\nCreating a private blog for User 1...");
//     app.createBlog(mockPrompt); 

//     console.log("\nUser 1 views private blogs...");
//     app.viewPrivateBlogs(mockPrompt); 

//     console.log("\nChecking user registration, private blogs, and exit condition...");

//     assert.strictEqual(UserManager.users.size, 1, "Expected 2 users to be registered.");
//     assert.strictEqual(UserManager.getLoggedInUser(), "JohnDoe", "User 1 should be logged in.");

//     const userPrivateBlogs = BlogManager.getPrivateBlogs("JohnDoe");
//     assert.strictEqual(userPrivateBlogs.length, 1, "User 1 should have 1 private blog.");
//     assert.strictEqual(userPrivateBlogs[0].metadata.blogTitle, "John's Private Blog", "Blog title should match.");
//     assert.strictEqual(userPrivateBlogs[0].flags.isPrivate, true, "Blog should be private.");
//     const expectedOutput = "Blog Title: John's Private Blog\nType: Personal\nDescription: This is a private blog.\nCreated By: JohnDoe";

//     console.log("Test passed: User Registration, Login, and View Private Blogs works as expected.");
// }

// // Run the test
// testUserRegistrationAndViewPrivateBlogs();

// function testBlogAppFunctions() {
//     console.log("Running test: Blog App Functions");
//     const app = new BlogApp();
//     const mockInputs = [
//         "JohnDoe",            
//         "john@example.com",   
//         "R@1endra",           
//         "JohnDoe",            
//         "R@1endra",           
//         "My First Blog",      
//         "Tech",
//         "This is a blog about tech.", 
//         "no",

//         "My Private Blog",
//         "Personal",           
//         "This is a private blog.", 
//         "yes",                
//         "no",
//         "no",                 

//         "exit",               
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     console.log("\nUser 1 Registration...");
//     app.register(mockPrompt);  
//     console.log("\nUser 1 Login...");
//     app.login(mockPrompt);     

//     console.log("\nUser 1 creates a public blog...");
//     app.createBlog(mockPrompt);  

//     console.log("\nUser 1 creates a private blog...");
//     app.createBlog(mockPrompt);  

//     console.log("\nChecking blog creation and profile...");
    
//     assert.strictEqual(UserManager.users.size, 1, "Expected 1 user to be registered.");
//     assert.strictEqual(UserManager.getLoggedInUser(), "JohnDoe", "User 1 should be logged in as JohnDoe.");
//     const publicBlogs = BlogManager.getPublicBlogs();
//     assert.strictEqual(publicBlogs.length, 1, "Expected 1 public blog to be created.");
//     assert.strictEqual(publicBlogs[0].metadata.blogTitle, "My First Blog", "Blog title should be 'My First Blog'.");

//     const privateBlogs = BlogManager.getPrivateBlogs("JohnDoe");
//     assert.strictEqual(privateBlogs.length, 1, "Expected 1 private blog to be created.");
//     assert.strictEqual(privateBlogs[0].metadata.blogTitle, "My Private Blog", "Blog title should be 'My Private Blog'.");

//     console.log("\nViewing Profile...");
//     app.viewProfile(mockPrompt);  
// }

// // Run the test
// testBlogAppFunctions();

// function testUserManagerFunctions() {
//     console.log("Running test: UserManager Class)");

//     // Simulate user input
//     const mockInputs = [
//         "JohnDoe",           
//         "john@example.com",  
//         "password123",       
//         "JaneDoe",           
//         "jane@example.com",  
//         "password456",
//         "JohnDoe",           
//         "password123",       
//         "JohnDoeUpdated",    
//         "johnupdated@example.com",  
//         "exit"               
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     console.log("\nUser 1 Registration...");
//     const isUser1Registered = UserManager.register(mockPrompt("Enter username: "), mockPrompt("Enter email: "), mockPrompt("Enter password: "));
//     assert.strictEqual(isUser1Registered, true, "User 1 should be registered successfully.");

//     console.log("\nUser 2 Registration...");
//     const isUser2Registered = UserManager.register(mockPrompt("Enter username: "), mockPrompt("Enter email: "), mockPrompt("Enter password: "));
//     assert.strictEqual(isUser2Registered, true, "User 2 should be registered successfully.");

//     console.log("\nUser 1 Login...");
//     const isLoginSuccessful = UserManager.login(mockPrompt("Enter username: "), mockPrompt("Enter password: "));
//     assert.strictEqual(isLoginSuccessful, true, "User 1 should be logged in successfully.");
//     assert.strictEqual(UserManager.getLoggedInUser(), "JohnDoe", "Logged-in user should be JohnDoe.");

//     console.log("\nUpdating User 1 Profile...");
//     const isProfileUpdated = UserManager.updateProfile("JohnDoe", mockPrompt("Enter new username: "), mockPrompt("Enter new email: "));
//     assert.strictEqual(isProfileUpdated, true, "User 1's profile should be updated successfully.");
//     assert.strictEqual(UserManager.users.has("JohnDoeUpdated"), true, "Updated username should exist.");
//     assert.strictEqual(UserManager.getLoggedInUser(), "JohnDoeUpdated", "Logged-in user should be updated to JohnDoeUpdated.");

//     console.log("\nLogout User 1...");
//     UserManager.logout();
//     assert.strictEqual(UserManager.getLoggedInUser(), null, "User 1 should be logged out.");
// }

// testUserManagerFunctions();

// function testBlogAppFunctions() {
//     console.log("Running test: BlogManager Class");

//     const mockInputs = [
//         "JohnDoe",
//         "john@example.com",  
//         "R@1endra",           

//         "JaneDoe",           
//         "jane@example.com",  
//         "J@neD@123",         

//         "JohnDoe",           
//         "R@1endra",          

//         "Blog1 Title",       
//         "Tech",              
//         "This is a tech blog.", 
//         "no",                

//         "2",
//         "exit",              
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     const app = new BlogApp();
//     console.log("\nUser 1 Registration...");
//     app.register(mockPrompt);
//     console.log("\nUser 2 Registration...");
//     app.register(mockPrompt);
//     console.log("\nUser 1 Login...");
//     app.login(mockPrompt);
//     console.log("\nUser 1 Creates a Blog...");
//     app.createBlog(mockPrompt);

//     console.log("\nViewing User 1 Profile...");
//     app.viewProfile(mockPrompt);

//     console.log("\nChecking blog creation and profile display...");
//     assert.strictEqual(UserManager.users.size, 2, "Expected 2 users to be registered.");
//     assert.strictEqual(UserManager.getLoggedInUser(), "JohnDoe", "User 1 should be logged in.");

//     const blogs = BlogManager.getPublicBlogs();
//     assert.strictEqual(blogs.length, 1, "Expected 1 public blog to be created.");
//     assert.strictEqual(blogs[0].metadata.blogTitle, "Blog1 Title", "Blog title should be 'Blog1 Title'.");
//     assert.strictEqual(blogs[0].metadata.blogType, "Tech", "Blog type should be 'Tech'.");
//     assert.strictEqual(blogs[0].metadata.blogDescription, "This is a tech blog.", "Blog description should match.");

//     const userProfile = UserManager.users.get(UserManager.getLoggedInUser());
//     assert.strictEqual(userProfile.username, "JohnDoe", "User 1's username should be JohnDoe.");
//     assert.strictEqual(userProfile.email, "john@example.com", "User 1's email should be john@example.com.");
//     assert.strictEqual(userProfile.password, "R@1endra", "User 1's password should be R@1endra.");
// }
// testBlogAppFunctions();


// function testUserRegistrationLoginAndProfileDeletion() {
//     console.log("Running test: DeleteProfile Method");

//     const app = new BlogApp();
//     const mockInputs = [
//         "JohnDoe",            
//         "john@example.com",   
//         "Pass123!",           

//         "JohnDoe",            
//         "Pass123!",           

//         "no",                 
//         "yes"                 
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };
//     console.log("\nUser Registration...");
//     app.register(mockPrompt);
    
//     console.log("\nUser Login...");
//     app.login(mockPrompt);

//     console.log("\nUser Viewing Profile...");
//     app.viewProfile(mockPrompt);
    
//     console.log("\nChecking user registration, login, and profile deletion...");
//     assert.strictEqual(UserManager.users.size, 0, "User should be deleted after profile deletion.");

// }

// testUserRegistrationLoginAndProfileDeletion();
