async function testEditProfile() {
    await register("Alice", "alice@example.com", "1234567890", "123 Street", "aliceuser", "password123", "Job Seeker");
    await login("aliceuser", "password123");

    // Valid case
    let result = await editProfile("alice.new@example.com", "0987654321", "456 Avenue");
    assert.strictEqual(result, "Profile updated successfully!", "Valid profile update failed!");

    // Case: Invalid email format
    result = await editProfile("invalid-email", "0987654321", "456 Avenue");
    assert.strictEqual(result, "Invalid email format.", "Invalid email format not detected!");

    // Case: Invalid phone number format
    result = await editProfile("alice.new@example.com", "12345", "456 Avenue");
    assert.strictEqual(result, "Invalid phone number. Must be 10 digits.", "Invalid phone number not detected!");

    // Case: Email already exists
    await register("Bob", "bob@example.com", "1112223333", "789 Boulevard", "bobuser", "password123", "Job Seeker");
    result = await editProfile("bob@example.com", "0987654321", "456 Avenue");
    assert.strictEqual(result, "Email already registered. Try another one.", "Duplicate email not detected!");

    // Case: Phone number already exists
    result = await editProfile("alice.new@example.com", "1112223333", "456 Avenue");
    assert.strictEqual(result, "Phone number already registered. Try another one.", "Duplicate phone number not detected!");

    // Case: No user logged in
    logout();
    result = await editProfile("alice.new@example.com", "0987654321", "456 Avenue");
    assert.strictEqual(result, "No user logged in.", "Profile edit should fail when no user is logged in!");

    console.log("All editProfile test cases passed!");
}

testEditProfile();




async function testUserRegistration() {
    // Valid registration
    assert.strictEqual(
        await register("Alice Doe", "alice@example.com", "1234567890", "789 Street", "alice", "password123", "Job Seeker"),
        "Registration successful!",
        "Valid user registration failed!"
    );

    // Duplicate username
    assert.strictEqual(
        await register("Bob Smith", "bob@example.com", "0987654321", "123 Lane", "alice", "password123", "Employer"),
        "Username already exists. Try again.",
        "Duplicate username allowed!"
    );

    // Duplicate email
    assert.strictEqual(
        await register("Bob Smith", "alice@example.com", "0987654321", "123 Lane", "bob", "password123", "Employer"),
        "Email already registered. Try another one.",
        "Duplicate email allowed!"
    );

    // Duplicate phone number
    assert.strictEqual(
        await register("Charlie Brown", "charlie@example.com", "1234567890", "321 Road", "charlie", "password123", "Job Seeker"),
        "Phone number already registered. Try another one.",
        "Duplicate phone number allowed!"
    );

    // Invalid email format
    assert.strictEqual(
        await register("David Smith", "invalid-email", "5556667777", "456 Street", "david", "password123", "Employer"),
        "Invalid email format. Try again.",
        "Invalid email format accepted!"
    );

    // Invalid phone number format (not 10 digits)
    assert.strictEqual(
        await register("Eva Green", "eva@example.com", "12345", "555 Road", "eva", "password123", "Job Seeker"),
        "Invalid phone number. Must be 10 digits.",
        "Invalid phone number accepted!"
    );

    // Weak password (less than 8 characters)
    assert.strictEqual(
        await register("Frank West", "frank@example.com", "9876543210", "789 Lane", "frank", "pass", "Employer"),
        "Password must be at least 8 characters long.",
        "Weak password accepted!"
    );

    // Invalid role
    assert.strictEqual(
        await register("Grace Hill", "grace@example.com", "1112223333", "234 Street", "grace", "password123", "Manager"),
        "Invalid role. Choose 'Job Seeker' or 'Employer'.",
        "Invalid role accepted!"
    );
}

testUserRegistration();





async function testJobSeekerCanOnlyApplyAfterUploadingResume() {
    await register("John Doe", "john@example.com", "1234567890", "123 Street", "johndoe", "password123", "Job Seeker");
    await register("Jane Employer", "jane@example.com", "0987654321", "456 Avenue", "janeemployer", "password123", "Employer");

    await login("janeemployer", "password123");
    addJob("Software Engineer", "Develop apps", ["JavaScript"], "100k", "NYC", "2 years");
    logout();

    await login("johndoe", "password123");
    let applyWithoutResume = await applyJob(0);
    assert.strictEqual(applyWithoutResume, "You must upload your resume before applying for jobs.", "Job Seeker was able to apply without uploading a resume!");
    
    await uploadResume("John's Resume.pdf");
    let applyWithResume = await applyJob(0);
    assert.strictEqual(applyWithResume, "Application submitted!", "Job Seeker was unable to apply after uploading a resume!");
    
    logout();
}

testJobSeekerCanOnlyApplyAfterUploadingResume();



async function testDeletingJobRemovesApplicantsRecords() {
    await register("John Doe", "john@example.com", "1234567890", "123 Street", "johndoe", "password123", "Job Seeker");
    await register("Jane Employer", "jane@example.com", "0987654321", "456 Avenue", "janeemployer", "password123", "Employer");

    await login("janeemployer", "password123");
    addJob("Software Engineer", "Develop apps", ["JavaScript"], "100k", "NYC", "2 years");
    logout();

    await login("johndoe", "password123");
    await uploadResume("John's Resume.pdf");
    await applyJob(0);
    logout();

    await login("janeemployer", "password123");
    await deleteJob(0);
    logout();

    await login("johndoe", "password123");
    let appliedJobs = await applyJob(0);
    assert.strictEqual(appliedJobs, "Invalid job selection.", "Deleted job still exists in applicant records!");

    logout();
}


testDeletingJobRemovesApplicantsRecords();



async function testConcurrentProfileEdits() {
    // Register and log in a user
    global.users = [];
    await register("John Doe", "john@example.com", "1234567890", "Old Address", "john_doe", "password123", "Job Seeker");
    await login("john_doe", "password123");

    // Simulate concurrent profile edits
    const edit1 = editProfile("john.new@example.com", "1112223333", "New Address 1");
    const edit2 = editProfile("john.updated@example.com", "4445556666", "New Address 2");

    // Wait for both to complete
    const results = await Promise.all([edit1, edit2]);

    // Ensure only one update succeeds, and the second one is blocked by the lock
    assert.ok(results.includes("Profile updated successfully!"), "One profile update should succeed.");
    assert.ok(results.includes("Another profile update is in progress. Try again later."), "Second profile update should be blocked.");

    // Logout
    logout();

    console.log("Test Passed: Concurrent profile edits are handled correctly.");
}

// Run the test
testConcurrentProfileEdits();



async function testRaceConditionDuringRegistration() {
    // Reset users array before test
    global.users = [];
    
    const username = "testuser";
    const email1 = "test1@example.com";
    const email2 = "test2@example.com";
    const phone1 = "1234567890";
    const phone2 = "0987654321";
    
    // Simulate two users registering with the same username at the same time
    const [res1, res2] = await Promise.all([
        register("User One", email1, phone1, "Address 1", username, "password123", "Job Seeker"),
        register("User Two", email2, phone2, "Address 2", username, "password123", "Job Seeker")
    ]);
    
    console.log("Result 1:", res1);
    console.log("Result 2:", res2);
    
    // One should succeed, the other should fail with "Username already exists"
    assert(
        (res1 === "Registration successful!" && res2 === "Username already exists. Try again.") ||
        (res2 === "Registration successful!" && res1 === "Username already exists. Try again."),
        "Race condition fix failed: Both registrations should not succeed."
    );
}

testRaceConditionDuringRegistration();



async function testConcurrentLogins() {
    await register("Alice", "alice@example.com", "1234567890", "123 St", "alice123", "password123", "Job Seeker");
    await register("Bob", "bob@example.com", "0987654321", "456 St", "bob123", "password456", "Job Seeker");
    
    const aliceLogin = login("alice123", "password123");
    const bobLogin = login("bob123", "password456");
    
    const [aliceResponse, bobResponse] = await Promise.all([aliceLogin, bobLogin]);
    
    assert.strictEqual(aliceResponse, "Welcome, Alice!");
    assert.strictEqual(bobResponse, "Welcome, Bob!");
}

async function testSessionIsolation() {
    await register("Charlie", "charlie@example.com", "1112223333", "789 St", "charlie123", "password789", "Job Seeker");
    await login("charlie123", "password789");
    
    const profileBeforeDelete = await deleteProfile();
    assert.strictEqual(profileBeforeDelete, "Profile deleted.");
    
    await register("David", "david@example.com", "4445556666", "321 St", "david123", "password321", "Job Seeker");
    await login("david123", "password321");
    
    const logoutResponse = logout();
    assert.strictEqual(logoutResponse, "Logged out.");
}

testConcurrentLogins();
testSessionIsolation();


async function testOnlyJobSeekerCanApply() {
    await register("Alice", "alice@example.com", "1234567890", "123 Street", "alice", "password123", "Job Seeker");
    await register("Bob", "bob@example.com", "0987654321", "456 Avenue", "bob", "password123", "Employer");
    
    await login("bob", "password123");
    await addJob("Software Engineer", "Develop software", ["JS", "React"], "100000", "New York", "2 years");
    await logout();
    
    await login("bob", "password123");
    let result = await applyJob(0);
    assert(result === "Only job seekers can apply for jobs.", "Test Failed: Employers should not be able to apply for jobs");
    await logout();
}
testOnlyJobSeekerCanApply();
