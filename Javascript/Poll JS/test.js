const assert = require("assert");
const { PollApp, Poll, User } = require("./main");

function testCreatePollWithEmptyInputs() {
    console.log("Running test: Creating a Poll with Empty Inputs");

    const app = new PollApp();
    const mockInputs = [
        "JohnDoe",            
        "john@example.com",   
        "SecurePass123",      

        "JohnDoe",            
        "SecurePass123",      

        "",                   
        "What is Python?",
        "0",                  
        "",                  
        "0",
        "1" ,                
        "", 
        
        "What is Python?",
        "0",
        "1",
        "language",
        "no",
        "yes",
    ];

    let inputIndex = 0;
    const mockPrompt = (message) => {
        const response = mockInputs[inputIndex];
        inputIndex++;
        console.log(message + response);
        return response;
    };

    console.log("\nUser Registration...");
    app.register(mockPrompt);

    console.log("\nUser Login...");
    app.login(mockPrompt);

    console.log("\nCreating a Poll with Empty Inputs...");
    app.createPoll(mockPrompt);
    console.log("\nCreating a Poll with Empty Inputs...");
    app.createPoll(mockPrompt);
    console.log("\nCreating a Poll with Empty Inputs...");
    app.createPoll(mockPrompt);

    assert(app.output.includes("question cannot be empty!"), "Expected 'question cannot be empty!' message.");
    assert(app.output.includes("The number of options must be greater than zero."), "Expected 'The number of options must be greater than zero.' message.");
    assert(app.output.includes("option cannot be empty!"), "Expected 'option cannot be empty!' message.");
    assert(app.output.includes("Poll created successfully!"), "Poll should be created successfully after retry.");

}

testCreatePollWithEmptyInputs();




function testCreatePollWithZeroOptions() {
    console.log("Running test: Creating a Poll with Zero Options");

    const app = new PollApp();
    const mockInputs = [
        "JaneDoe",            // Username for registration
        "jane@example.com",   // Email for registration
        "SecurePass123",      // Password for registration

        "JaneDoe",            // Username for login
        "SecurePass123",      // Password for login

        "What is your favorite language?",  // Poll question
        "5",                             // Poll duration (5 seconds)
        "0",                             // Number of options (edge case)
        "1",
        "Option 1",                            // Not a private poll
        "no",
        "yes"                           // Confirm poll creation
    ];

    let inputIndex = 0;
    const mockPrompt = (message) => {
        const response = mockInputs[inputIndex];
        inputIndex++;
        console.log(message + response);
        return response;
    };

    console.log("\nUser Registration...");
    app.register(mockPrompt);

    console.log("\nUser Login...");
    app.login(mockPrompt);

    console.log("\nCreating a Poll...");
    app.createPoll(mockPrompt);

    // Ensure poll creation is rejected when there are zero options
    const userPolls = app.userPolls.get("JaneDoe");
    const createdPoll = userPolls[0];
    
    assert(createdPoll.options.length > 0, "Poll should not be created with zero options.");
    assert(app.output.includes("The number of options must be greater than zero."));
}

testCreatePollWithZeroOptions();




function testPollVotingRestrictions() {
    console.log("Running test: Voting Restrictions on Polls");

    const app = new PollApp();
    const mockInputs = [
        "JohnDoe",            // Username for registration
        "john@example.com",   // Email for registration
        "SecurePass123",      // Password for registration

        "JohnDoe",            // Username for login
        "SecurePass123",      // Password for login

        "Favorite Color?",    // Poll question
        "0",                 // Poll duration (10 seconds)
        "3",                  // Number of options
        "Red",                // Option 1
        "Blue",               // Option 2
        "Green",              // Option 3
        "no",                 // Not a private poll
        "yes",                // Confirm poll creation

        "1",
        "yes",                // Vote anonymously
        "2",                  // Vote for Option 2 (Blue)
        "no",                 // Don't comment

        "1",

    ];

    let inputIndex = 0;
    const mockPrompt = (message) => {
        const response = mockInputs[inputIndex];
        inputIndex++;
        console.log(message + response);
        return response;
    };

    console.log("\nUser Registration...");
    app.register(mockPrompt);
    console.log("\nUser Login...");
    app.login(mockPrompt);
    console.log("\nCreating a Poll...");
    app.createPoll(mockPrompt);
    console.log("\nVoting anonymously as JohnDoe...");
    app.viewAllPolls(mockPrompt); // JohnDoe voting anonymously
    assert(app.output.includes("Vote recorded!"), "JohnDoe should be able to vote anonymously.");
    // again try to voting 
    app.viewAllPolls(mockPrompt); // JohnDoe voting anonymously
    assert(app.output.includes("You have already voted!"), "JaneDoe should not be allowed to vote again.");
}

testPollVotingRestrictions();


function testEditExpiredPoll() {
    console.log("Running test: Editing an Expired Poll");

    const app = new PollApp();
    const mockInputs = [
        "JohnDoe",            // Username for registration
        "john@example.com",   // Email for registration
        "SecurePass123",      // Password for registration

        "JohnDoe",            // Username for login
        "SecurePass123",      // Password for login

        "Favorite Color?",    // Poll question
        "1",                  // Poll duration (5 seconds)
        "3",                  // Number of options
        "Red",                // Option 1
        "Blue",               // Option 2
        "Green",              // Option 3
        "no",                 // Not a private poll
        "yes",                // Confirm poll creation

        "6",                  // Wait and attempt to edit the poll
    ];

    let inputIndex = 0;
    const mockPrompt = (message) => {
        const response = mockInputs[inputIndex];
        inputIndex++;
        console.log(message + response);
        return response;
    };

    console.log("\nUser Registration...");
    app.register(mockPrompt);

    console.log("\nUser Login...");
    app.login(mockPrompt);

    console.log("\nCreating a Poll...");
    app.createPoll(mockPrompt);

    console.log("\nWaiting for the poll to expire...");
    setTimeout(() => {
        const userPolls = app.userPolls.get("JohnDoe");
        const expiredPoll = userPolls[0];


        // Capture console output
        let originalConsole = console.log;
        let consoleOutput = "";
        console.log = (message) => { consoleOutput += message + "\n"; };

        expiredPoll.editPoll();

        // Restore console.log
        console.log = originalConsole;

        assert(expiredPoll.isExpired(), "Poll should be expired.");
        assert(consoleOutput.includes("Poll has expired, cannot edit."), "Expected message not found: Poll has expired, cannot edit.");
    }, 3000); // Wait for poll to expire (5 seconds + 1 buffer)
}

testEditExpiredPoll();




// function testEditExpiredPoll() {
//     console.log("Running test: Editing Expired Poll");

//     const app = new PollApp();
//     const mockInputs = [
//         "JohnDoe",             // username for registration
//         "john@example.com",    // email for registration
//         "SecurePass",          // password for registration

//         "JohnDoe",             // username for login
//         "SecurePass",          // password for login

//         "Best programming language?", // Poll question
//         "2",                   // Poll duration (5 seconds for test)
//         "3",                   // Number of options
//         "Python",              // Option 1
//         "JavaScript",          // Option 2
//         "C++",                 // Option 3
//         "no",                  // Not a private poll
//         "yes",                 // Confirm poll creation

//         "6",                   // Wait for expiration (simulate time passing)
//         "3",
//         "5",
//         "1"                  // Attempt to edit poll (expired)
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         console.log(message + response); 
//         return response;
//     };

//     console.log("\nUser Registration...");
//     app.register(mockPrompt);

//     console.log("\nUser Login...");
//     app.login(mockPrompt);

//     console.log("\nCreating a Poll...");
//     app.createPoll(mockPrompt);
  

//     console.log("\nWaiting for poll to expire (Simulating time lapse)...");
//     const createdPoll = app.userPolls.get("JohnDoe")[0];
//     createdPoll.expiryTime = Date.now() - 1000; // Force expiration

//     console.log("\nAttempting to Edit Expired Poll...");
//     app.editPoll(mockPrompt);
//     console.log("\nAttempting to Edit Expired Poll...");
//     app.editPoll(mockPrompt);
//     console.log("\nAttempting to Edit Expired Poll...");
//     app.editPoll(mockPrompt);
//     console.log("\nAttempting to Edit Expired Poll...");
//     app.editPoll(mockPrompt);

//     console.log("\nResults:");
//     assert(app.output.includes("Poll has expired, cannot edit."), "Output should include 'Poll has expired, cannot edit.' when trying to edit an expired poll.");
// }

// testEditExpiredPoll();



// function testPollVoteAnonymously() {
//     console.log("Running test: Poll Voting Anonymously and Comments");

//     const app = new PollApp();
//     const mockInputs = [
//         "JaneDoe",             // username for registration
//         "jane@example.com",    // email for registration
//         "S3cretPass",          // password for registration
        
//         "JaneDoe",             // username for login
//         "S3cretPass",          // password for login

//         "1",                   // Poll creation: question
//         "10",                  // Poll duration
//         "2",                   // Number of options
//         "Option A",            // Option 1
//         "Option B",            // Option 2
//         "no",                  // Not a private poll
//         "yes",                 // Confirm poll creation

//         "1",                   // Choose poll to vote (public poll)
//         "yes",                 // Vote anonymously
//         "1",                   // Choose option 1
//         "yes",                 // Want to comment
//         "This is great!",      // Comment text

//         "1",                   // Attempt to vote again (should be denied)
//         "no",                  // No comment this time
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         console.log(message + response); 
//         return response;
//     };

//     console.log("\nUser Registration...");
//     app.register(mockPrompt);

//     console.log("\nUser Login...");
//     app.login(mockPrompt);

//     console.log("\nCreating a Poll...");
//     app.createPoll(mockPrompt);

//     console.log("\nVoting on the Poll as Anonymous...");
//     app.viewAllPolls(mockPrompt);

//     console.log("\nAttempting to Vote Again...");
//     app.viewAllPolls(mockPrompt);  // Try to vote again

//     const allPolls = [...app.userPolls.values()].flat();

//     const selectedPoll = allPolls[1];  


//     console.log("Results:");
//     selectedPoll.displayResults(); 

//     assert.strictEqual(selectedPoll.comments.get("anonymously"), "This is great!", "Comment should be added by JaneDoe.");
//     assert(app.output.includes("Vote recorded!"), "Output should include 'Vote recorded!' after voting anonymously.");
//     assert(app.output.includes("Comment saved!"), "Output should include 'Comment saved!' after commenting.");
//     assert(app.output.includes("You have already voted!"), "Output should include 'You have already voted!' when trying to vote again.");
// }

// testPollVoteAnonymously();


// function testRegistration() {
//     console.log("Running test: User Registration Edge Cases");

//     const app = new PollApp();
//     const mockInputs = [
//         // Test cases for registration edge cases
        
//         // Valid input
//         "JohnDoe",                 // Valid username
//         "john@example.com",        // Valid email
//         "R@1endra",                // Valid password
        
//         // Edge case: empty username
//         "",                        // Invalid username (empty)
        
//         // Edge case: invalid email format
//         "JaneDoe",                 // Valid username
//         "janeexample.com",         // Invalid email
//                       // Valid password
        
//         // Edge case: email already taken
//         "JaneDoe",                 // Valid username
//         "john@example.com",        // Email already taken
       
//         // Edge case: short password
//         "ShortPass",               // Valid username
//         "short@example.com",       // Valid email
//         "12345",                   // Invalid password (too short)
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         console.log(message + response); 
//         return response;
//     };

//     console.log("\nRunning registration tests...");
    
//     // Valid registration
//     console.log("\nValid Registration...");
//     app.register(mockPrompt);
    
//     // Edge case: empty username
//     console.log("\nTesting empty username...");
//     app.register(mockPrompt);
    
//     // Edge case: invalid email format
//     console.log("\nTesting invalid email format...");
//     app.register(mockPrompt);
    
//     // Edge case: email already taken
//     console.log("\nTesting email already taken...");
//     app.register(mockPrompt);
    
//     // Edge case: short password
//     console.log("\nTesting short password...");
//     app.register(mockPrompt);

//     // Assert correct outputs for each case
//     assert(app.output.includes("Registration successful!"), "Registration should succeed for valid input.");
//     assert(app.output.includes("Username cannot be empty!"), "Should show error for empty username.");
//     assert(app.output.includes("Invalid email format!"), "Should show error for invalid email format.");
//     assert(app.output.includes("Email is already registered!"), "Should show error for email already taken.");
//     assert(app.output.includes("Password should be at least 6 characters long!"), "Should show error for short password.");

//     const user = app.users.get("JohnDoe");
//     assert(user, "User 'JohnDoe' should be registered.");
//     assert.strictEqual(user.email, "john@example.com", "User email should be correctly saved.");
//     assert.strictEqual(user.passwordHash, user.simpleHash("R@1endra"), "User password should be correctly hashed.");

//     console.log("Registration test passed!");
// }

// testRegistration();

// function testDeletePoll() {
//     console.log("Running test: Delete Poll Edge Cases");

//     const app = new PollApp();
//     const mockInputs = [
//         "JohnDoe",           
//         "john@example.com",  
//         "R@1endra",          
        
//         "JohnDoe",           
//         "R@1endra",          

//         "1",
//         "0",
//         "2",
//         "Option 1",
//         "Option 2",
//         "no",
//         "yes",

//         "2",                 
                       
//         "1",                 
//         "no",                

//         "1",                 
//         "yes",
                        
//          "1",
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         console.log(message + response); 
//         return response;
//     };

//     console.log("\nUser Registration...");
//     app.register(mockPrompt);

//     console.log("\nUser Login...");
//     app.login(mockPrompt);

//     console.log("\nCreating a Poll...");
//     app.createPoll(mockPrompt);

//     console.log("\nAttempting to delete poll...");
//     app.deletePoll(mockPrompt);  

//     console.log("\nAttempting to delete an invalid poll...");
//     app.deletePoll(mockPrompt);  

//     console.log("\nAttempting to cancel deletion...");
//     app.deletePoll(mockPrompt);  
//     app.deletePoll(mockPrompt);  

//     assert(app.output.includes("Invalid choice!"), "Output should not include invalid choice after valid input.");
//     assert(app.output.includes("Poll deletion cancelled."), "Output should include cancellation message.");
//     assert(app.output.includes("Poll deleted!"), "Output should include confirmation of deletion.");
//     assert(app.output.includes("No polls created by you!"), "Output should indicate no polls available when none are created.");

//     const userPolls = app.userPolls.get(app.loggedInUser.username);
//     assert.strictEqual(userPolls.length, 0, "Poll list should be empty after deletion.");
// }

// testDeletePoll();

// function testViewAllPolls() {
//     console.log("Running test: View All Polls Edge Cases");

//     const app = new PollApp();
//     const mockInputs = [
//         "JohnDoe",           
//         "john@example.com",  
//         "R@1endra",          

//         "JohnDoe",           
//         "R@1endra",          

//         "Poll question 1",  
//         "0", 
//         "2",                 
//         "Option 1",          
//         "Option 2",          
//         "no",                
//         "yes",               

//         "Poll question 2", 
//         "0",  
//         "3",                 
//         "Option A",          
//         "Option B",          
//         "Option C",          
//         "yes",               
//         "1",                 
//         "JohnDoe",           
//         "yes",

//         "2",
//         "no",               
//         "1",                 
//         "yes",                
//         "Great poll!", 
                        
//         "1",    
//         "no",               
//         "1",                 
//         "yes",                
//         "Great poll!",           
               
//          "3", 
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

//     console.log("\nCreating Polls...");
//     app.createPoll(mockPrompt);  
//     app.createPoll(mockPrompt);  

//     console.log("\nViewing all polls...");
//     app.viewAllPolls(mockPrompt);  

//     console.log("\nChecking poll results...");
//     const allPolls = [...app.userPolls.values()].flat();
//     const selectedPoll = allPolls[1];  

//     console.log(`Poll Question: ${selectedPoll.question}`);
//     console.log("Results:");
//     selectedPoll.displayResults();  

//     assert.strictEqual(selectedPoll.votes[0], 1, "Option 1 vote count should be 1.");
//     assert.strictEqual(selectedPoll.comments.size, 1, "There should be one comment.");
//     assert.strictEqual(selectedPoll.comments.get("JohnDoe"), "Great poll!", "Comment should be saved correctly.");
//     assert.strictEqual(selectedPoll.isExpired(), false, "Poll should not be expired yet.");

//     console.log("\nAttempting to vote again on the same poll...");
//     app.viewAllPolls(mockPrompt);  
//     const firstPoll = allPolls[0];
//     console.log(`Poll Question: ${firstPoll.question}`);
//     firstPoll.displayResults();
//     assert.strictEqual(firstPoll.votes[0], 1, "Option 1 vote count should be 1 for the first poll.");

//     console.log("\nAttempting to vote on an invalid poll...");
//     app.viewAllPolls(mockPrompt);  
    
//     assert(app.output.includes("Invalid choice!"), "Invalid selection should be handled.");
// }

// testViewAllPolls();

// function testViewYourPolls() {
//     console.log("Running test: ViewYourPolls with Result Display Verification");

//     const app = new PollApp();

//     const mockInputs = [
//         "JohnDoe",
//         "john@example.com",
//         "SecureP@ss1",
//         "JohnDoe",
//         "SecureP@ss1",
//         "Favorite Programming Language?",  
//         "0",  
//         "3",  
//         "JavaScript",
//         "Python",
//         "C++",
//         "no", 
//         "yes", 
//         "Best Web Framework?",
//         "0",
//         "3",
//         "Django",
//         "Flask",
//         "Express",
//         "no",
//         "yes",
//         "1", 
//         "2", 
//         "3", 
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     console.log("\nUser Registration...");
//     app.register(mockPrompt);
//     assert.strictEqual(app.users.has("JohnDoe"), true, "User should be registered.");

//     console.log("\nUser Login...");
//     app.login(mockPrompt);
//     assert.strictEqual(app.loggedInUser.username, "JohnDoe", "User should be logged in.");

//     console.log("\nCreating first poll...");
//     app.createPoll(mockPrompt);
//     assert.strictEqual(app.userPolls.has("JohnDoe"), true, "User should have polls.");
//     assert.strictEqual(app.userPolls.get("JohnDoe").length, 1, "User should have one poll.");

//     console.log("\nCreating second poll...");
//     app.createPoll(mockPrompt);
//     assert.strictEqual(app.userPolls.get("JohnDoe").length, 2, "User should have two polls.");

//     console.log("\nViewing user's polls...");
    
//     app.viewYourPolls(mockPrompt);
//     app.viewYourPolls(mockPrompt);

//     app.viewYourPolls(mockPrompt);
//     const userPolls = app.userPolls.get("JohnDoe");
//     assert.strictEqual(userPolls.length, 2, "User should have exactly 2 polls.");
//     assert.strictEqual(userPolls[0].question, "Favorite Programming Language?", "First poll question should be correct.");
//     assert.strictEqual(userPolls[1].question, "Best Web Framework?", "Second poll question should be correct.");

//     assert(app.output.includes("Invalid choice"), "Invalid selection should be handled.");

//     console.log("All test cases for viewYourPolls() with result display passed successfully!");
// }
// testViewYourPolls();


// function testCreatePoll() {
//     console.log("Running test: Create Poll and Voting Edge Cases");

//     const app = new PollApp();
//     const mockInputs = [
//         "JohnDoe", "john@example.com", "John123",    
//         "JaneDoe", "jane@example.com", "Jane123",    
//         "JackDoe", "jack@example.com", "Jack123",    
//         "JohnDoe", "John123",                      
//         "What is your favorite color?", "30", "3", "Red", "Blue", "Green", "yes", "1", "JDoe", "JaneDoe", "yes", 
//         "JaneDoe", "Jane123",
//         "1", "yes","1", "no",
//         "JackDoe","Jack123",
//          "1", "yes",                              
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         console.log(`${message} ${response}`);
//         inputIndex++;
//         return response;
//     };

//     console.log("\nUser Registration...");
//     app.register(mockPrompt);
//     app.register(mockPrompt);
//     app.register(mockPrompt);

//     console.log("\nUser Login...");
//     app.login(mockPrompt);

//     console.log("\nCreating Poll...");
//     app.createPoll(mockPrompt); 
    
//     const userPolls = app.userPolls.get("JohnDoe");
//     assert.strictEqual(userPolls.length, 1, "Poll should be created successfully.");
//     const createdPoll = userPolls[0];
//     assert.strictEqual(createdPoll.question, "What is your favorite color?", "Poll question should be correct.");
//     assert.strictEqual(createdPoll.options.length, 3, "Poll should have 3 options.");
//     assert.strictEqual(createdPoll.isPrivate, true, "Poll should be private.");
//     assert.strictEqual(app.users.has("JaneDoe"), true, "JaneDoe should be registered.");
//     assert.strictEqual(app.users.has("JackDoe"), true, "JackDoe should be registered.");

//     console.log("\nUser Voting...");
//     app.login(mockPrompt);
//     app.viewAllPolls(mockPrompt); 
//     const johnsPoll = app.userPolls.get("JohnDoe")[0];
//     assert.strictEqual(johnsPoll.votes[0], 1, "Vote count for Red option should be 1.");
//     app.login(mockPrompt);
//     app.viewAllPolls(mockPrompt);
    
//     assert(app.output.includes("User not registered. Please enter a valid username."), "should not be allowed to add username.");
//     assert(app.output.includes("You are not allowed to vote on this private poll!"), "JackDoe should not be allowed to vote.");

//     console.log("\nTest completed successfully!");
// }

// testCreatePoll();


// function testCreatePoll() {
//     console.log("Running test: Create Poll with Public Access");

//     const app = new PollApp();
//     const mockInputs = [
//         "JohnDoe",           
//         "john@example.com",  
//         "Password123",       
        
//         "JaneDoe",           
//         "jane@example.com",  
//         "Password123",       

//         "JohnDoe",           
//         "Password123",

//         "What is your favorite color?", 
//         "0",
//         "3",                      
//         "Red", "Blue", "Green",
//         "no",                     
//         "yes",                    

//         "JaneDoe",               
//         "Password123",           
        
//         "1",                     
//         "no",                    
//         "1",                     

//         "yes",                    
//         "I like the color red",   

//         "2",                     
//         "no",                     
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

//     console.log("\nCreating a Public Poll...");
//     app.createPoll(mockPrompt);  

//     console.log("\nUser 2 Login...");
//     app.login(mockPrompt);

//     console.log("\nUser 2 Accessing All Polls...");
//     app.viewAllPolls(mockPrompt);  

//     const allPolls = app.userPolls.get("JohnDoe");
//     const selectedPoll = allPolls[0];

//     console.log("\nPoll Results...");
//     selectedPoll.displayResults();

//     assert.strictEqual(selectedPoll.votes[0], 1, "Red option should have 1 vote.");
//     assert.strictEqual(selectedPoll.votes[1], 0, "Blue option should have 0 votes.");
//     assert.strictEqual(selectedPoll.votes[2], 0, "Green option should have 0 votes.");
//     assert.strictEqual(selectedPoll.comments.size, 1, "There should be 1 comment.");
//     assert.strictEqual(selectedPoll.comments.get("JaneDoe"), "I like the color red", "Comment should be added by JaneDoe.");

//     console.log("\nTest complete: Poll creation and voting test passed.");
// }

// testCreatePoll();

function testViewProfileDelete() {
    console.log("Running test: ViewProfile Delete Edge Cases");
    const app = new PollApp();
    const mockInputs = [
        "JohnDoe", "john@example.com", "R@1endra",          
        "JohnDoe","R@1endra",          
        "no", "yes",               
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

    console.log("\nViewing profile...");
    app.viewProfile(mockPrompt);  

    console.log("\nAttempting to delete profile...");
    app.viewProfile(mockPrompt);  

    console.log("\nChecking if profile is deleted...");
    const userProfile = app.users.get("JohnDoe");
    const userPolls = app.userPolls.get("JohnDoe");
    assert.strictEqual(userProfile, undefined, "User profile should be deleted.");
    assert.strictEqual(userPolls, undefined, "User polls should be deleted.");
    console.log("Test completed: User profile successfully deleted.");
}

testViewProfileDelete();

// function testViewProfileUpdate() {
//     console.log("Running test: ViewProfile Update Edge Cases");

//     const app = new PollApp();
//     const mockInputs = [
//         "JohnDoe",           
//         "john@example.com",  
//         "R@1endra",
        
//         "JehnDoe",           
//         "jehn@example.com",  
//         "R@1endra",

//         "JohnDoe",           
//         "R@1endra",          

//         "yes",  
//         "invalid-email",

//         "yes",
//         "jehn@example.com",
//           "yes",
//         "john.new@example.com",  
//         "NewP@ssw0rd",       
      
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     console.log("\nUser Registration...");
//     app.register(mockPrompt);
//     app.register(mockPrompt);


//     console.log("\nUser Login...");
//     app.login(mockPrompt);

//     console.log("\nViewing profile and attempting to update...");
//     app.viewProfile(mockPrompt);  
//     app.viewProfile(mockPrompt);  

//     app.viewProfile(mockPrompt); 
//     console.log("\nChecking updated profile details...");
//     const userProfile = app.users.get(app.loggedInUser.username);

//     console.log(`Updated Profile of ${userProfile.username}:`);
//     console.log("Email: " + userProfile.email);

//     assert.strictEqual(userProfile.username, "JohnDoe", "Username should be correct.");
//     assert.strictEqual(userProfile.email, "john.new@example.com", "Email should be updated correctly.");
//     const updatedPasswordHash = userProfile.simpleHash("NewP@ssw0rd");
//     assert.strictEqual(userProfile.passwordHash, updatedPasswordHash, "Password should be updated correctly.");
//     console.log("\nAttempting to update email to an existing one...");
//     app.loggedInUser.email = "john.new@example.com";  
//     app.viewProfile(mockPrompt); 
// }

// testViewProfileUpdate();

// function testUserMethods() {
//     console.log("Running test: User Class Methods");
    
//     console.log("\nTesting simpleHash method...");
//     const user = new User("TestUser", "test@example.com", "Password123");
    
//     const expectedHash = user.simpleHash("Password123");
//     assert.strictEqual(user.passwordHash, expectedHash, "Password hash should be correctly generated.");
    
//     console.log("\nTesting isSessionExpired method...");
//     assert.strictEqual(user.isSessionExpired(), false, "Session should not be expired immediately after user creation.");
//     user.sessionStartTime -= (31 * 60 * 1000); 
//     assert.strictEqual(user.isSessionExpired(), true, "Session should be expired after 31 minutes.");
    
//     console.log("All User class method tests passed!");
// }

// testUserMethods();

// function testPollMethods() {
//     console.log("Running test: Poll Class Methods");
    
//     const mockInputs = [
//         "Updated Poll Question",   
//         "2",                        
//         "Option A",                 
//         "Option B"                   
//     ];
//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };
    
//     console.log("\nCreating poll...");
//     const poll = new Poll("Sample Poll", ["Option 1", "Option 2"], "JohnDoe", 2, false, new Set());
    
//     console.log("\nChecking isExpired method...");
//     assert.strictEqual(poll.isExpired(), false, "Poll should not be expired immediately after creation.");
    
//     console.log("\nWaiting for poll to expire...");
//     setTimeout(() => {
//         assert.strictEqual(poll.isExpired(), true, "Poll should be expired after duration.");
//         console.log("Poll expired correctly.");
//     }, 3000); 
    
//     console.log("\nDisplaying results...");
//     poll.displayResults();
//     console.log("Results displayed successfully.");
    
//     console.log("\nEditing poll...");
//     poll.editPoll(mockPrompt);
//     assert.strictEqual(poll.question, "Updated Poll Question", "Poll question should be updated.");
//     assert.deepStrictEqual(poll.options, ["Option A", "Option B"], "Poll options should be updated.");
    
//     console.log("Poll edited successfully.");
// }

// testPollMethods();