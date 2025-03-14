
function testInputValidatorAndUserActions() {
    console.log("Running test: InputValidator Class ");

    const mockInputs = [
        "JohnDoe",           
        "john@example.com",  
        "Password123",       

        "JaneDoe",           
        "jane@example.com",  
        "Jane@123",          

        "JohnDoe",           
        "Password123",       

        "6",                
        "no",               
        "no"                
    ];

    let inputIndex = 0;
    const mockPrompt = (message) => {
        const response = mockInputs[inputIndex];
        inputIndex++;
        return response;
    };

    console.log("\nTesting InputValidator...");
    assert.strictEqual(InputValidator.validateUsername("John"), true, "Valid username failed.");
    assert.strictEqual(InputValidator.validateUsername("Jo"), false, "Invalid username passed.");
    assert.strictEqual(InputValidator.validateEmail("john@example.com"), true, "Valid email failed.");
    assert.strictEqual(InputValidator.validateEmail("john.com"), false, "Invalid email passed.");
    assert.strictEqual(InputValidator.validatePassword("Pass123"), true, "Valid password failed.");
    assert.strictEqual(InputValidator.validatePassword("12345"), false, "Invalid password passed.");
    assert.strictEqual(InputValidator.isNotEmpty("Valid Input"), true, "Non-empty input failed.");
    assert.strictEqual(InputValidator.isNotEmpty(""), false, "Empty input passed.");

    console.log("\nTesting User Registration...");
    assert.strictEqual(UserManager.register(mockPrompt(), mockPrompt(), mockPrompt()), true, "User 1 Registration failed.");
    assert.strictEqual(UserManager.register(mockPrompt(), mockPrompt(), mockPrompt()), true, "User 2 Registration failed.");
    
    console.log("\nTesting Duplicate Registration (Username)...");
    assert.strictEqual(UserManager.register("JohnDoe", "newemail@example.com", "Password123"), false, "Duplicate username registration passed.");
    
    console.log("\nTesting Duplicate Registration (Email)...");
    assert.strictEqual(UserManager.register("NewUser", "john@example.com", "Password123"), false, "Duplicate email registration passed.");

    console.log("\nTesting User Login...");
    assert.strictEqual(UserManager.login(mockPrompt(), mockPrompt()), true, "User 1 Login failed.");
    assert.strictEqual(UserManager.getLoggedInUser(), "JohnDoe", "Logged in user mismatch.");

    console.log("\nTesting View Profile...");
    const userProfile = UserManager.users.get(UserManager.getLoggedInUser());
    assert.strictEqual(userProfile.username, "JohnDoe", "User profile username mismatch.");
    assert.strictEqual(userProfile.email, "john@example.com", "User profile email mismatch.");
}

testInputValidatorAndUserActions();


function testUserRegistrationLoginAndProfileEdit() {
    console.log("Running test: EditProfile Method");

    const app = new BlogApp();
    const mockInputs = [
        "JohnDoe",           
        "john@example.com",  
        "SecurePass123",     

        "JaneDoe",           
        "jane@example.com",  
        "AnotherPass456",    

        "JohnDoe",           
        "SecurePass123",     
        "yes",               
        "JD",                
         "john@gmail.com",

         "yes",               
        "John",                
         "johncom",
        "yes",               
        "JaneDoe",           
        "jane@example.com",
        
          "yes",
          "krishna",
          "krishna@gmail.com"  
    ];

    let inputIndex = 0;
    let outputStream = [];

    const mockPrompt = (message) => {
        outputStream.push(message);
        const response = mockInputs[inputIndex];
        inputIndex++;
        return response;
    };

    console.log("\nUser Registration...");
    app.register(mockPrompt); 
    app.register(mockPrompt); 

    console.log("\nUser Login...");
    app.login(mockPrompt);    

    console.log("\nUser Editing Profile...");
    app.viewProfile(mockPrompt); 
    app.viewProfile(mockPrompt);
    app.viewProfile(mockPrompt);
    app.viewProfile(mockPrompt);


    console.log("\nChecking user registration, login, and profile edit...");
    assert.strictEqual(UserManager.users.size, 2, "Expected 2 users to be registered.");

    assert.strictEqual(UserManager.getLoggedInUser(), "krishna", "Logged in user should be JohnDoe.");
    const updatedUser = UserManager.users.get("krishna");
    assert.strictEqual(updatedUser.email, "krishna@gmail.com", "Email should be updated.");

    console.log("Test Passed: User registration, login, and profile edit successfully verified.");
}

testUserRegistrationLoginAndProfileEdit();




function testUserRegistrationLoginAndBlogPrivacyChange() {
    console.log("Running test: moveToPublic and moveToPrivate Methods");

    const app = new BlogApp();
    const mockInputs = [
        "JohnDoe",           
        "john@example.com",  
        "SecurePass123",     

        "JohnDoe",           
        "SecurePass123",     
        "Private Blog Title", 
        "Private Blog Type", 
        "This is a private blog", 
        "yes",
        "yes",

        "yes",               
        "yes",               
    ];

    let inputIndex = 0;
    let outputStream = [];

    const mockPrompt = (message) => {
        outputStream.push(message);
        const response = mockInputs[inputIndex];
        inputIndex++;
        return response;
    };

    console.log("\nUser Registration...");
    app.register(mockPrompt);
    console.log("\nUser Login...");
    app.login(mockPrompt);

    console.log("\nCreating Private Blog...");
    app.createBlog(mockPrompt);

    console.log("\nMoving Blog to Public...");
    const userPrivateBlogs = BlogManager.getPrivateBlogs(UserManager.getLoggedInUser());
    const blog = userPrivateBlogs[0]; 

    BlogManager.moveToPublic(blog);
    console.log("\nChecking Blog Privacy After Moving to Public...");
    assert.strictEqual(blog.flags.isPrivate, false, "Blog should be public now.");
    assert.strictEqual(BlogManager.getPublicBlogs().length, 1, "Blog should be in public blogs.");

    console.log("\nMoving Blog Back to Private...");
    BlogManager.moveToPrivate(blog);
    console.log("\nChecking Blog Privacy After Moving Back to Private...");
    assert.strictEqual(blog.flags.isPrivate, true, "Blog should be private again.");
    assert.strictEqual(BlogManager.getPrivateBlogs(UserManager.getLoggedInUser()).length, 1, "Blog should be in private blogs.");
}

testUserRegistrationLoginAndBlogPrivacyChange();



function testUpdateBlogCreatorAndDeleteAllUserBlogs() {
    console.log("Running test: updateBlogCreator and deleteAllUserBlogs Methods");

    const app = new BlogApp();
    const mockInputs = [
        "Alice",           
        "alice@example.com",  
        "SecurePass123",     

        "Alice",           
        "SecurePass123",     

        "Tech Blog",        
        "Technology",      
        "A blog about tech.", 
        "no",               
        "Bob",               
        "bob@example.com",  

        "Bob",               
        "bob@example.com",  
    ];

    let inputIndex = 0;
    let outputStream = [];

    const mockPrompt = (message) => {
        outputStream.push(message);

        const response = mockInputs[inputIndex];
        inputIndex++;
        return response;
    };

    console.log("\nUser Registration...");
    app.register(mockPrompt);
    console.log("\nUser Login...");
    app.login(mockPrompt);
    console.log("\nCreating Blog...");
    app.createBlog(mockPrompt);
    console.log("\nChanging Blog Creator...");
    UserManager.updateProfile("Alice", "Bob", "bob@example.com");

    console.log("\nDeleting All User Blogs...");
    BlogManager.deleteAllUserBlogs("Bob");

    console.log("\nChecking blog creator update and blog deletion...");
    assert.strictEqual(BlogManager.getPublicBlogs().length, 0, "All public blogs should be deleted.");
    const privateBlogs = BlogManager.getPrivateBlogs("Bob");
    assert.strictEqual(privateBlogs.length, 0, "All private blogs should be deleted.");
    assert.strictEqual(BlogManager.privateBlogs.has("Bob"), false, "Bob should have no private blogs.");
}

testUpdateBlogCreatorAndDeleteAllUserBlogs();



function testUserRegistrationLoginAndProfileDeletion() {
    console.log("Running test: DeleteProfile Method");

    const app = new BlogApp();
    const mockInputs = [
        "JohnDoe",             
        "john@example.com",    
        "Pass123!",           

        "JohnDoe",             
        "Pass123!",            

        "no",                  
        "yes",                 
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

    console.log("\nUser Viewing Profile...");
    app.viewProfile(mockPrompt);
    
    console.log("\nChecking user registration, login, and profile deletion...");
    assert.strictEqual(UserManager.users.size, 0, "User should be deleted after profile deletion.");

    
    const userBlogs = BlogManager.getPublicBlogs().filter(blog => blog.createdBy === "JohnDoe");
    const userPrivateBlogs = BlogManager.getPrivateBlogs("JohnDoe");

    assert.strictEqual(userBlogs.length, 0, "User's public blogs should be deleted after profile deletion.");
    assert.strictEqual(userPrivateBlogs.length, 0, "User's private blogs should be deleted after profile deletion.");
}

testUserRegistrationLoginAndProfileDeletion();



function testCreateBlog() {
    console.log("Running test: CreateBlog Method");

    const app = new BlogApp();
    const mockInputs = [
        "john",
        "john@gmail.com",
        "john@1endra",

        "john",
        "john@1endra",

        "My First Blog",   
        "Tech",            
        "This is a tech blog.", 
        "no",             

        "",   
        "Tech",            
        "This is a tech blog.", 
        "yes",   

        "Title",   
        "",            
        "This is a tech blog.", 
        "yes",   

        
        "Title",
        "op",            
        "", 
        "yes",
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

    console.log("\nCreating a valid blog...");
    app.createBlog(mockPrompt);

    console.log("\nCreating a blog with empty title...");
    mockInputs[0] = "";  
    app.createBlog(mockPrompt);

    console.log("\nCreating a blog with empty type...");
    mockInputs[1] = "";  
    app.createBlog(mockPrompt);

    console.log("\nCreating a blog with empty description...");
    mockInputs[2] = "";  
    app.createBlog(mockPrompt);

    console.log("\nCreating a blog with invalid type...");
    mockInputs[1] = "Invalid Type!";  

    assert.strictEqual(BlogManager.getPublicBlogs().length, 1, "There should be one public blog.");
    assert.strictEqual(BlogManager.getPublicBlogs()[0].metadata.blogTitle, "My First Blog", "Blog title should not be empty.");
    assert.strictEqual(BlogManager.getPublicBlogs()[0].metadata.blogType, "Tech", "Blog type should not be empty.");
    assert.strictEqual(BlogManager.getPublicBlogs()[0].metadata.blogDescription, "This is a tech blog.", "Blog description should not be empty.");
}

testCreateBlog();

function testUserRegistrationLoginCreateDeleteBlogs() {
    console.log("Running test: DeleteBlog Method");

    const app = new BlogApp();
    const mockInputs = [
        "JohnDoe",           
        "john@example.com",  
        "R@1endra",  

        "JaneDoe",           
        "jane@example.com",  
        "J@neD@123",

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
        "1",

        "JaneDoe",            
        "J@neD@123",

        "2", "1", 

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

    console.log("\nCreating private blog...");
    app.createBlog(mockPrompt);  
    app.createBlog(mockPrompt);  

    console.log("\nDeleting private blog...");
    app.deleteBlog(mockPrompt);  

    console.log("\nLogging out User 1...");
    app.logout();

    console.log("\nUser 2 Login...");
    app.login(mockPrompt);

    console.log("\nUser 2 tries to delete User 1's public blog...");
    app.deleteBlog(mockPrompt);  

    console.log("\nChecking blog deletion...");
    assert.strictEqual(BlogManager.getPrivateBlogs(UserManager.getLoggedInUser()).length, 0, "Private blog should be deleted.");
    assert.strictEqual(BlogManager.getPublicBlogs().filter(blog => blog.createdBy === "JohnDoe").length, 1, "User 2 should not delete User 1's public blog.");
}

testUserRegistrationLoginCreateDeleteBlogs();


function testLoginWhileAlreadyLoggedIn() {
    console.log("Running test: Login While Already Logged In");

    const app = new BlogApp();
    const mockInputs = [
        "JohnDoe",           
        "john@example.com",  
        "R@1endra",           
        "JohnDoe",           
        "R@1endra",           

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

    console.log("\nTrying to log in again while already logged in...");
    const result = app.login(mockPrompt);
        if (UserManager.getLoggedInUser() !== null) {
        console.log("Already logged in. Please log out before attempting to login again.");
    } else {
        console.log("Login failed. Please try again.");
    }

    console.log("\nChecking if the login status is correct...");
    assert.strictEqual(UserManager.getLoggedInUser(), "JohnDoe", "User should already be logged in.");
}

testLoginWhileAlreadyLoggedIn();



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