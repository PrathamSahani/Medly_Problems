const assert = require("assert");

const { describe, test, expect } = require('@jest/globals');
const { addComment,viewMyComplaints, markAsSpam, generateID,workerPerformance , exportComplaintsToCSV, deleteComplaint, searchComplaints, updateComplaint, updateProfile,giveFeedback, assignComplaint,  generateReport, viewComplaintsSorted,  fileComplaint,upvoteComplaint,  register, login, sessions, users, complaints } = require("./main");


describe('CliAnimator', () => {

test('should view my complaints', async () => {
    let user = await register("John Doe", "john@example.com", "password123", "1234567890", "New York", "User");
    let loginData = await login("john@example.com", "password123");
    let sessionID = loginData.sessionID;

    let complaint1 = await fileComplaint(sessionID, "Downtown", "Plastic Waste", "High", "image1.jpg");
    let complaint2 = await fileComplaint(sessionID, "Uptown", "Organic Waste", "Medium", "image2.jpg");

    let myComplaints = await viewMyComplaints(sessionID);
    expect(myComplaints).toContain("Downtown - Received (Severity: High)");
    expect(myComplaints).toContain("Uptown - Received (Severity: Medium)");

    console.log("✅ testViewMyComplaints passed");
});

test('should mark complaint as spam', async () => {
    let user = await register("Jane Doe", "jane@example.com", "password123", "1234567890", "Los Angeles", "Municipal Staff");
    let loginData = await login("jane@example.com", "password123");
    let sessionID = loginData.sessionID;

    let reporter = await register("Reporter", "reporter@example.com", "password123", "1234567890", "Downtown", "User");
    let reporterLogin = await login("reporter@example.com", "password123");
    let reporterSessionID = reporterLogin.sessionID;

    let complaint = await fileComplaint(reporterSessionID, "Downtown", "E-Waste", "High", "image3.jpg");

    let complaintID = complaints[0].id;

    let spamResult = await markAsSpam(sessionID, complaintID);
    expect(spamResult).toBe(`Complaint ${complaintID} marked as spam.`);

    console.log("✅ testMarkAsSpam passed");
});

test('should view feedback', async () => {
    let user = await register("Mike Smith", "mike@example.com", "password123", "1234567890", "Chicago", "User");
    let loginData = await login("mike@example.com", "password123");
    let sessionID = loginData.sessionID;

    let complaint = await fileComplaint(sessionID, "Downtown", "Metal Waste", "Low", "image4.jpg");
    let complaintID = complaints[0].id;

    complaints[0].status = "Resolved";

    let feedback = await giveFeedback(sessionID, complaintID, 5, "Great work!");
    expect(feedback).toBe(`Thank you for your feedback on Complaint ${complaintID}!`);

    console.log("✅ testViewFeedback passed");
});

test('should register and login users and handle complaints correctly', async () => {
    global.users = [];
    global.complaints = [];
    global.leaderboard = {};
    global.sessions = {};

    await expect(() => register("Admin", "admin@example.com", "admin123", "9876543210", "HQ", "municipal staff")).not.toThrow();
    let adminLogin = await login("admin@example.com", "admin123");
    let adminSessionID = adminLogin.sessionID;

    await expect(() => register("Worker1", "worker1@example.com", "pass123", "9876543211", "Zone A", "cleanup worker")).not.toThrow();
    let workerLogin = await login("worker1@example.com", "pass123");
    let workerSessionID = workerLogin.sessionID;

    await expect(() => register("User1", "user1@example.com", "userpass", "9876543212", "Area 51", "user")).not.toThrow();
    let userLogin = await login("user1@example.com", "userpass");
    let userSessionID = userLogin.sessionID;

    let complaintMessage = await fileComplaint(userSessionID, "Area 51", "Plastic Waste", "High", "image1.jpg");
    let complaintID = complaintMessage.match(/Complaint ID: (\w+)/)[1];

    let assignMsg = await assignComplaint(adminSessionID, complaintID, "Worker1");
    await expect(() => assert.strictEqual(assignMsg, `Complaint ${complaintID} assigned to Worker1.`)).not.toThrow();

    let updateMsg = await updateComplaint(workerSessionID, complaintID, "Resolved", "before.jpg,after.jpg");
    await expect(() => assert.strictEqual(updateMsg, `Complaint ${complaintID} updated to 'Resolved'.`)).not.toThrow();

    let performanceReport = await workerPerformance(adminSessionID, "Worker1");
    await expect(() => assert.ok(performanceReport.includes("Assigned Complaints: 1"))).not.toThrow();
    await expect(() => assert.ok(performanceReport.includes("Resolved Complaints: 1"))).not.toThrow();

    let csvData = await exportComplaintsToCSV(adminSessionID);
    await expect(() => assert.ok(csvData.includes("ID,Reporter,Location,Waste Type,Severity,Status,Assigned To"))).not.toThrow();
    await expect(() => assert.ok(csvData.includes(`${complaintID},User1,Area 51,Plastic Waste,High,Resolved,Worker1`))).not.toThrow();

    console.log("All tests passed successfully!");
});

test('should support deleteComplaint and searchComplaints', async () => {
    // Setup
    let registerMsg = await register("John Doe", "joh@example.com", "password123", "1234567890", "New York", "municipal staff");
    expect(registerMsg).toBe("Registration successful! Please log in.");

    let loginRes = await login("joh@example.com", "password123");
    let sessionID = loginRes.sessionID;
    expect(sessionID).toBeDefined();

    let complaintMsg = await fileComplaint(sessionID, "New York", "Plastic Waste", "High", "image.jpg");
    expect(complaintMsg.startsWith("Complaint filed successfully! Complaint ID:")).toBeTruthy();

    let complaintID = complaintMsg.split(": ")[1];

    
    let deleteMsg = await deleteComplaint(sessionID, complaintID);
    expect(deleteMsg).toBe(`Complaint ${complaintID} deleted successfully.`);

    try {
        await deleteComplaint(sessionID, complaintID);
        fail("Deleting a non-existent complaint should throw an error");
    } catch (error) {
        expect(error.message).toBe("Complaint not found!");
    }

    await fileComplaint(sessionID, "Los Angeles", "Glass Waste", "Medium", "image1.jpg");
    await fileComplaint(sessionID, "New York", "Paper Waste", "Low", "image2.jpg");

    let searchResults = await searchComplaints("New York");
    expect(searchResults).toContain("New York");

    let emptySearch = await searchComplaints("NonExistentCity");
    expect(emptySearch).toBe("No matching complaints found.");

    console.log("All tests passed!");
});

test('should assign and unassign complaint', async () => {
    let sessionID;
    let complaintID;
    let workerName = "John Doe";
    
    await register("Admin", "admin11@example.com", "password", "1234567890", "City Hall", "municipal staff");
    
    await register(workerName, "worker22@example.com", "password", "0987654321", "Street 1", "cleanup worker");
    
    let loginResponse = await login("admin11@example.com", "password");
    sessionID = loginResponse.sessionID;
    
    let complaintResponse = await fileComplaint(sessionID, "Park", "Plastic Waste", "High", "image.jpg", false);
    complaintID = complaintResponse.split(': ')[1]; 
    
    let assignResponse = await assignComplaint(sessionID, complaintID, workerName);
    expect(assignResponse).toBe(`Complaint ${complaintID} assigned to ${workerName}.`);
    
    let unassignResponse = await assignComplaint(sessionID, complaintID, null);
    expect(unassignResponse).toBe(`Complaint ${complaintID} has been unassigned.`);
});

test('should give feedback for complaint', async () => {
    let sessionID = 'validSession';
    let complaintID = 'resolvedComplaint';
    let invalidComplaintID = 'invalidComplaint';
    
    complaints.push({ id: complaintID, status: "Resolved", feedback: null });
    sessions[sessionID] = { name: 'testUser' };
    
    let response = await giveFeedback(sessionID, complaintID, 5, "Great job!");
    expect(response).toBe(`Thank you for your feedback on Complaint ${complaintID}!`);
    expect(complaints.find(c => c.id === complaintID).feedback).toEqual({ rating: 5, message: "Great job!" });
    
    try {
        await giveFeedback(sessionID, invalidComplaintID, 4, "Good");
    } catch (error) {
        expect(error.message).toBe("Invalid Complaint ID!");
    }
});

test('should generate report for municipal staff', async () => {
    let sessionID = 'municipalSession';
    sessions[sessionID] = { role: 'municipal staff' };
    complaints.push({ status: "Resolved" }, { status: "In Progress" }, { status: "Urgent" });
    
    let report = await generateReport(sessionID);
    expect(report).toContain("Municipal Report:");
    expect(report).toContain("Total Complaints:");
    expect(report).toContain("Resolved:");
    expect(report).toContain("In Progress:");
    expect(report).toContain("Urgent Complaints:");
    
    let invalidSession = 'userSession';
    sessions[invalidSession] = { role: 'user' };
    try {
        await generateReport(invalidSession);
    } catch (error) {
        expect(error.message).toBe("Unauthorized action!");
    }
});

test('should view sorted complaints', async () => {
    complaints.length = 0;
    complaints.push(
        { id: "1", location: "Area A", status: "Urgent", severity: 5, upvotes: 10 },
        { id: "2", location: "Area B", status: "Received", severity: 3, upvotes: 5 },
        { id: "3", location: "Area C", status: "Received", severity: 4, upvotes: 15 }
    );
    
    let response = await viewComplaintsSorted();
    expect(response).toContain("1. Area A - Urgent");
    expect(response).toContain("3. Area C - Received");
    expect(response).toContain("2. Area B - Received");
});

test('should update complaint status correctly', async () => {
    let sessionID = generateID();
    const worker = { id: generateID(), name: "Worker1", email: "worker1@example.com", password: "pass", phone: "1234567890", location: "City Center", role: "cleanup worker" };
    users.push(worker);  
    sessions[sessionID] = worker;  

    let complaintID = generateID();
    complaints.push({ id: complaintID, reporter: "User1", location: "Park", wasteType: "Plastic", severity: "High", status: "In Progress", assignedTo: "Worker1", beforeAfterImages: [], upvotes: 0, upvoters: new Set(), comments: [], history: [] });

    expect(await updateComplaint(sessionID, complaintID, "Resolved", "image1.jpg,image2.jpg")).toBe(`Complaint ${complaintID} updated to 'Resolved'.`);
    expect(complaints[0].status).toBe("Urgent");
});
test('should update profile correctly', async () => {
    await register('John Doe', 'john22@example.com', 'password123', '1234567890', 'New York', 'user');
    let loginResponse = await login('john22@example.com', 'password123');
    let sessionID = loginResponse.sessionID;

    let result = await updateProfile(sessionID, '0987654321', 'Los Angeles');
    expect(result).toBe('Profile updated successfully!');

    await expect(updateProfile(sessionID, '12345', 'Los Angeles')).rejects.toThrow('Invalid phone number! Must be exactly 10 digits.');

    await expect(updateProfile(sessionID, '0987654321', '')).rejects.toThrow('Location cannot be empty.');

    result = await updateProfile(sessionID, '1122334455', undefined);
    expect(result).toBe('Profile updated successfully!');

    result = await updateProfile(sessionID, undefined, 'Chicago');
    expect(result).toBe('Profile updated successfully!');

    await expect(updateProfile('invalidSessionID', '1234567890', 'New York')).rejects.toThrow('Please log in!');

    console.log('All test cases passed!');
});
test('should add comment correctly', async () => {
    let sessionID, complaintID;

    await register("John Doe", "jo@example.com", "password", "1234567890", "New York", "user");
    let loginResponse = await login("jo@example.com", "password");
    sessionID = loginResponse.sessionID;
    
    let complaintResponse = await fileComplaint(sessionID, "Central Park", "Plastic Waste", "High", "image.jpg");
    complaintID = complaintResponse.split(": ")[1];
    
    await expect(addComment(sessionID, complaintID, "This needs urgent attention!"))
        .resolves.toEqual(`Comment added to Complaint ${complaintID}.`);
    
    await expect(addComment("invalidSession", complaintID, "Invalid session test"))
        .rejects.toThrowError(new Error("Please log in to comment!"));
    
        await expect(addComment(sessionID, "invalidComplaintID", "Non-existent complaint test"))
        .rejects.toThrowError(new Error("Invalid Complaint ID!"));
    
    console.log("All addComment tests passed!");
});

test('should support upvoting complaint', async () => {
    let sessionID1, sessionID2, complaintID;

    await register("User1", "user11@example.com", "password1", "1234567890", "Location1", "user");
    await register("User2", "user22@example.com", "password2", "0987654321", "Location2", "user");
    
    let login1 = await login("user11@example.com", "password1");
    let login2 = await login("user22@example.com", "password2");
    
    sessionID1 = login1.sessionID;
    sessionID2 = login2.sessionID;

    let complaintResponse = await fileComplaint(sessionID1, "Location1", "Plastic", "High", "image1.jpg");
    complaintID = complaintResponse.split(": ")[1];

    expect(async () => await upvoteComplaint(sessionID2, complaintID)).not.toThrow();
    expect(async () => await upvoteComplaint(sessionID1, complaintID)).rejects.toThrow("You cannot upvote your own complaint!");
    expect(async () => await upvoteComplaint(sessionID2, complaintID)).rejects.toThrow("You have already upvoted this complaint!");
    expect(async () => await upvoteComplaint(sessionID2, "invalidID")).rejects.toThrow("Invalid Complaint ID!");
    expect(async () => await upvoteComplaint("invalidSession", complaintID)).rejects.toThrow("Please log in to upvote!");

    console.log("All test cases passed for upvoteComplaint!");
});

test('should support file complaint functionality', async () => {
    users.length = 0;
    complaints.length = 0;
    Object.keys(sessions).forEach(key => delete sessions[key]);

    await register("John Doe", "john123@example.com", "password123", "1234567890", "New York", "user");

    let loginRes = await login("john123@example.com", "password123");
    let sessionID = loginRes.sessionID;
    
    let response = await fileComplaint(sessionID, "New York", "Plastic", "High", "image.jpg", false);
    expect(complaints.length).toBe(1);
    expect(complaints[0].reporter).toBe("John Doe");
    expect(complaints[0].location).toBe("New York");
    expect(complaints[0].wasteType).toBe("Plastic");
    expect(complaints[0].severity).toBe("High");
    expect(complaints[0].image).toBe("image.jpg");
    expect(complaints[0].status).toBe("Received");
    console.log("Test case 1 passed!");

    response = await fileComplaint(sessionID, "Los Angeles", "Metal", "Medium", "image2.jpg", true);
    expect(complaints.length).toBe(2);
    expect(complaints[1].status).toBe("Urgent");
    console.log("Test case 2 passed!");
    
    try {
        await fileComplaint("invalidSession", "Chicago", "Glass", "Low", "image3.jpg");
    } catch (error) {
        expect(error.message).toBe("Please log in to file a complaint!");
        console.log("Test case 3 passed!");
    }
});


});







