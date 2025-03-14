unction testEditExpiredPoll() {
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