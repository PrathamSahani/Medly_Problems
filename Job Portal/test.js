
const assert = require("assert");
const { deleteProfile, register, allJobs, logout, deleteJob, editJob, viewAppliedJobs, login,applyJob, editProfile,  uploadResume, addJob } = require("./bugfree"); // Replace with the actual file name
const { glob } = require("fs");






async function testEmployerCannotEditJobAfterApplications() {
    await register("Jane Employer", "jane@example.com", "0987654321", "456 Avenue", "janeemployer", "password123", "Employer");
    await register("John Doe", "john@example.com", "1234567890", "123 Street", "johndoe", "password123", "Job Seeker");

    await login("janeemployer", "password123");
    addJob("Software Engineer", "Develop apps", ["JavaScript"], "100k", "NYC", "2 years");
    logout();

    await login("johndoe", "password123");
    await uploadResume("John's Resume.pdf");
    await applyJob(0);
    logout();

    await login("janeemployer", "password123");
    let editResponse = await editJob(0, "New job description");
    assert.strictEqual(editResponse, "Cannot edit job details after applicants have applied.", "Employer was able to edit job after applications!");

    logout();
}


testEmployerCannotEditJobAfterApplications();
    console.log("All tests passed successfully!");





async function testEmployerCanOnlyEditOwnJobs() {
    await register("David", "david@example.com", "2233445566", "999 Lane", "david", "password123", "Employer");
    await register("Eve", "eve@example.com", "3344556677", "111 Street", "eve", "password123", "Employer");
    
    await login("david", "password123");
    await addJob("Data Analyst", "Analyze data", ["Python", "SQL"], "90000", "San Francisco", "3 years");
    await logout();
    
    await login("eve", "password123");
    let result = await editJob(0, "New description");
    assert(result === "Invalid job selection.", "Test Failed: Employers should only be able to edit their own jobs");
    await logout();
}

testEmployerCanOnlyEditOwnJobs();

async function testAddJob() {
    // Register and login as Job Seeker
    await register("Alice", "alice@example.com", "1234567890", "Address", "alice123", "password123", "Job Seeker");
    await login("alice123", "password123");
    
    // Attempt to add a job as a Job Seeker
    let result = addJob("Software Engineer", "Develop web applications", "JavaScript, React", "$80,000", "New York", "2 years");
    assert.strictEqual(result, "Only employers can add jobs.");
    
    // Logout job seeker
    logout();
    
    // Register and login as Employer
    await register("Bob", "bob@example.com", "0987654321", "Company Address", "bob123", "password123", "Employer");
    await login("bob123", "password123");
    
    // Attempt to add a job as an Employer
    result = addJob("Software Engineer", "Develop web applications", "JavaScript, React", "$80,000", "New York", "2 years");
    assert.strictEqual(result, "Job added successfully!");
    
    console.log("All test cases passed for addJob()");
}

testAddJob().catch(console.error);


