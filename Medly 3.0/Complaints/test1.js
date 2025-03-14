// const assert = require("assert");

// // const { describe, test, expect } = require('@jest/globals');
// const { addComment,viewMyComplaints, markAsSpam, viewFeedback, generateID,workerPerformance , exportComplaintsToCSV, deleteComplaint, searchComplaints, updateComplaint, showLeaderboard, updateProfile,giveFeedback, assignComplaint,  generateReport, viewComplaintsSorted,  fileComplaint,upvoteComplaint,  register, login, sessions, users, complaints } = require("./main");


// let sessionID1, sessionID2, complaintID;

// async function testUpvoteComplaint() {
//     // Register and login two users
//     await register("User1", "user1@example.com", "password1", "1234567890", "Location1", "user");
//     await register("User2", "user2@example.com", "password2", "0987654321", "Location2", "user");
    
//     let login1 = await login("user1@example.com", "password1");
//     let login2 = await login("user2@example.com", "password2");
    
//     sessionID1 = login1.sessionID;
//     sessionID2 = login2.sessionID;

//     // User1 files a complaint
//     let complaintResponse = await fileComplaint(sessionID1, "Location1", "Plastic", "High", "image1.jpg");
//     complaintID = complaintResponse.split(": ")[1];

//     // User2 upvotes the complaint
//     let upvoteResponse = await upvoteComplaint(sessionID2, complaintID);
//     assert.strictEqual(upvoteResponse, `Complaint ${complaintID} upvoted successfully!`);

//     // User1 tries to upvote their own complaint
//     try {
//         await upvoteComplaint(sessionID1, complaintID);
//         assert.fail("User should not be able to upvote their own complaint");
//     } catch (error) {
//         assert.strictEqual(error.message, "You cannot upvote your own complaint!");
//     }

//     // User2 tries to upvote again
//     try {
//         await upvoteComplaint(sessionID2, complaintID);
//         assert.fail("User should not be able to upvote the same complaint twice");
//     } catch (error) {
//         assert.strictEqual(error.message, "You have already upvoted this complaint!");
//     }

//     // Invalid complaint ID
//     try {
//         await upvoteComplaint(sessionID2, "invalidID");
//         assert.fail("Should throw an error for invalid complaint ID");
//     } catch (error) {
//         assert.strictEqual(error.message, "Invalid Complaint ID!");
//     }

//     // Upvote without login
//     try {
//         await upvoteComplaint("invalidSession", complaintID);
//         assert.fail("Should throw an error for invalid session ID");
//     } catch (error) {
//         assert.strictEqual(error.message, "Please log in to upvote!");
//     }

//     console.log("All test cases passed for upvoteComplaint!");
// }

// testUpvoteComplaint().catch(console.error);


// let sessionID1, sessionID2, complaintID;

// async function testUpvoteComplaint() {
//     // Register and login two users
//     await register("User1", "user1@example.com", "password1", "1234567890", "Location1", "user");
//     await register("User2", "user2@example.com", "password2", "0987654321", "Location2", "user");
    
//     let login1 = await login("user1@example.com", "password1");
//     let login2 = await login("user2@example.com", "password2");
    
//     sessionID1 = login1.sessionID;
//     sessionID2 = login2.sessionID;

//     // User1 files a complaint
//     let complaintResponse = await fileComplaint(sessionID1, "Location1", "Plastic", "High", "image1.jpg");
//     complaintID = complaintResponse.split(": ")[1];

//     // User2 upvotes the complaint
//     let upvoteResponse = await upvoteComplaint(sessionID2, complaintID);
//     assert.strictEqual(upvoteResponse, `Complaint ${complaintID} upvoted successfully!`);

//     // User1 tries to upvote their own complaint
//     try {
//         await upvoteComplaint(sessionID1, complaintID);
//         assert.fail("User should not be able to upvote their own complaint");
//     } catch (error) {
//         assert.strictEqual(error.message, "You cannot upvote your own complaint!");
//     }

//     // User2 tries to upvote again
//     try {
//         await upvoteComplaint(sessionID2, complaintID);
//         assert.fail("User should not be able to upvote the same complaint twice");
//     } catch (error) {
//         assert.strictEqual(error.message, "You have already upvoted this complaint!");
//     }

//     // Invalid complaint ID
//     try {
//         await upvoteComplaint(sessionID2, "invalidID");
//         assert.fail("Should throw an error for invalid complaint ID");
//     } catch (error) {
//         assert.strictEqual(error.message, "Invalid Complaint ID!");
//     }

//     // Upvote without login
//     try {
//         await upvoteComplaint("invalidSession", complaintID);
//         assert.fail("Should throw an error for invalid session ID");
//     } catch (error) {
//         assert.strictEqual(error.message, "Please log in to upvote!");
//     }

//     console.log("All test cases passed for upvoteComplaint!");
// }

// testUpvoteComplaint().catch(console.error);



// let sessionID;

// async function testUpdateProfile() {
//     // Register and login user
//     await register('John Doe', 'john@example.com', 'password123', '1234567890', 'New York', 'user');
//     let loginResponse = await login('john@example.com', 'password123');
//     sessionID = loginResponse.sessionID;

//     // Valid profile update
//     let result = await updateProfile(sessionID, '0987654321', 'Los Angeles');
//     assert.strictEqual(result, 'Profile updated successfully!');

//     // Invalid phone number
//     try {
//         await updateProfile(sessionID, '12345', 'Los Angeles');
//     } catch (error) {
//         assert.strictEqual(error.message, 'Invalid phone number! Must be exactly 10 digits.');
//     }

//     // Empty location
//     try {
//         await updateProfile(sessionID, '0987654321', '');
//     } catch (error) {
//         assert.strictEqual(error.message, 'Location cannot be empty.');
//     }

//     // Update only phone number
//     result = await updateProfile(sessionID, '1122334455', undefined);
//     assert.strictEqual(result, 'Profile updated successfully!');

//     // Update only location
//     result = await updateProfile(sessionID, undefined, 'Chicago');
//     assert.strictEqual(result, 'Profile updated successfully!');

//     // Invalid session ID
//     try {
//         await updateProfile('invalidSessionID', '1234567890', 'New York');
//     } catch (error) {
//         assert.strictEqual(error.message, 'Please log in!');
//     }

//     console.log('All test cases passed!');
// }

// testUpdateProfile();




// // testUpdateComplaint();
// // console.log("testUpdateComplaint passed!");
      




// // async function testAssignComplaint() {


// //         let sessionID;
// // let complaintID;
// // let workerName = "John Doe";
// //         await register("Admin", "admin@example.com", "password", "1234567890", "City Hall", "municipal staff");
        
// //         // Register cleanup worker
// //         await register(workerName, "worker@example.com", "password", "0987654321", "Street 1", "cleanup worker");
        
// //         // Municipal staff login
// //         let loginResponse = await login("admin@example.com", "password");
// //         sessionID = loginResponse.sessionID;
        
// //         // File a complaint
// //         let complaintResponse = await fileComplaint(sessionID, "Park", "Plastic Waste", "High", "image.jpg", false);
// //         complaintID = complaintResponse.split(': ')[1]; // Extract complaint ID
        
// //         // Assign complaint to worker
// //         let assignResponse = await assignComplaint(sessionID, complaintID, workerName);
// //         assert.strictEqual(assignResponse, `Complaint ${complaintID} assigned to ${workerName}.`);
        
// //         // Unassign complaint
// //         let unassignResponse = await assignComplaint(sessionID, complaintID, null);
// //         assert.strictEqual(unassignResponse, `Complaint ${complaintID} has been unassigned.`);

// //         console.log("All assignComplaint test cases passed!");
   
// // }
// // testAssignComplaint();


// // async function testGiveFeedback() {
// //     let sessionID = 'validSession';
// //     let complaintID = 'resolvedComplaint';
// //     let invalidComplaintID = 'invalidComplaint';
    
// //     complaints.push({ id: complaintID, status: "Resolved", feedback: null });
// //     sessions[sessionID] = { name: 'testUser' };
    
// //     let response = await giveFeedback(sessionID, complaintID, 5, "Great job!");
// //     assert.strictEqual(response, `Thank you for your feedback on Complaint ${complaintID}!`);
// //     assert.deepStrictEqual(complaints.find(c => c.id === complaintID).feedback, { rating: 5, message: "Great job!" });
    
// //     try {
// //         await giveFeedback(sessionID, invalidComplaintID, 4, "Good");
// //     } catch (error) {
// //         assert.strictEqual(error.message, "Invalid Complaint ID!");
// //     }
// // }

// // async function testGenerateReport() {
// //     let sessionID = 'municipalSession';
// //     sessions[sessionID] = { role: 'municipal staff' };
// //     complaints.push({ status: "Resolved" }, { status: "In Progress" }, { status: "Urgent" });
    
// //     let report = await generateReport(sessionID);
// //     assert.ok(report.includes("Municipal Report:"));
// //     assert.ok(report.includes("Total Complaints:"));
// //     assert.ok(report.includes("Resolved:"));
// //     assert.ok(report.includes("In Progress:"));
// //     assert.ok(report.includes("Urgent Complaints:"));
    
// //     let invalidSession = 'userSession';
// //     sessions[invalidSession] = { role: 'user' };
// //     try {
// //         await generateReport(invalidSession);
// //     } catch (error) {
// //         assert.strictEqual(error.message, "Unauthorized action!");
// //     }
// // }

// // async function testViewComplaintsSorted() {
// //     complaints.length = 0;
// //     complaints.push(
// //         { id: "1", location: "Area A", status: "Urgent", severity: 5, upvotes: 10 },
// //         { id: "2", location: "Area B", status: "Received", severity: 3, upvotes: 5 },
// //         { id: "3", location: "Area C", status: "Received", severity: 4, upvotes: 15 }
// //     );
    
// //     let response = await viewComplaintsSorted();
// //     assert.ok(response.includes("1. Area A - Urgent"));
// //     assert.ok(response.includes("3. Area C - Received"));
// //     assert.ok(response.includes("2. Area B - Received"));
// // }

// // (async () => {
// //     await testGiveFeedback();
// //     await testGenerateReport();
// //     await testViewComplaintsSorted();
// //     console.log("All tests passed!");
// // })();



// // async function testUpdateComplaint() {
// //     // Mock session and users
// //     let sessionID = generateID();
// //     users.push({ id: generateID(), name: "Worker1", email: "worker1@example.com", password: "pass", phone: "1234567890", location: "City Center", role: "cleanup worker" });
// //     sessions[sessionID] = users[0];
    
// //     // File a complaint and assign it to the worker
// //     let complaintID = generateID();
// //     complaints.push({ id: complaintID, reporter: "User1", location: "Park", wasteType: "Plastic", severity: "High", status: "In Progress", assignedTo: "Worker1", beforeAfterImages: [], upvotes: 0, upvoters: new Set(), comments: [], history: [] });
    
// //     // Test updating complaint status
// //     let result = await updateComplaint(sessionID, complaintID, "Resolved", "image1.jpg,image2.jpg");
// //     assert.strictEqual(result, `Complaint ${complaintID} updated to 'Resolved'.`);
// //     assert.strictEqual(complaints[0].status, "Resolved");
// //     assert.deepStrictEqual(complaints[0].beforeAfterImages, ["image1.jpg", "image2.jpg"]);
// // }
// // async function runTests() {
// //     console.log("Running tests for deleteComplaint and searchComplaints...");

// //     // Setup
// //     let registerMsg = await register("John Doe", "john@example.com", "password123", "1234567890", "New York", "municipal staff");
// //     assert.strictEqual(registerMsg, "Registration successful! Please log in.");

// //     let loginRes = await login("john@example.com", "password123");
// //     let sessionID = loginRes.sessionID;
// //     assert.ok(sessionID, "Login should return a session ID");

// //     let complaintMsg = await fileComplaint(sessionID, "New York", "Plastic Waste", "High", "image.jpg");
// //     assert.ok(complaintMsg.startsWith("Complaint filed successfully! Complaint ID:"));

// //     let complaintID = complaintMsg.split(": ")[1];

// //     // Test deleteComplaint
// //     let deleteMsg = await deleteComplaint(sessionID, complaintID);
// //     assert.strictEqual(deleteMsg, `Complaint ${complaintID} deleted successfully.`, "Complaint should be deleted successfully");

// //     try {
// //         await deleteComplaint(sessionID, complaintID);
// //         assert.fail("Deleting a non-existent complaint should throw an error");
// //     } catch (error) {
// //         assert.strictEqual(error.message, "Complaint not found!");
// //     }

// //     // Setup new complaints for search test
// //     await fileComplaint(sessionID, "Los Angeles", "Glass Waste", "Medium", "image1.jpg");
// //     await fileComplaint(sessionID, "New York", "Paper Waste", "Low", "image2.jpg");

// //     // Test searchComplaints
// //     let searchResults = await searchComplaints("New York");
// //     assert.ok(searchResults.includes("New York"), "Search should return complaints from New York");

// //     let emptySearch = await searchComplaints("NonExistentCity");
// //     assert.strictEqual(emptySearch, "No matching complaints found.", "Search should return no results for an unknown city");

// //     console.log("All tests passed!");
// // }

// // runTests().catch(error => console.error("Test failed:", error));


// // async function runTests() {

// //     // Mocking global variables
// // global.users = [];
// // global.complaints = [];
// // global.leaderboard = {};
// // global.sessions = {};

// //         // Register and login municipal staff
// //         await register("Admin", "admin@example.com", "admin123", "9876543210", "HQ", "municipal staff");
// //         let adminLogin = await login("admin@example.com", "admin123");
// //         let adminSessionID = adminLogin.sessionID;

// //         // Register and login cleanup worker
// //         await register("Worker1", "worker1@example.com", "pass123", "9876543211", "Zone A", "cleanup worker");
// //         let workerLogin = await login("worker1@example.com", "pass123");
// //         let workerSessionID = workerLogin.sessionID;

// //         // Register and login a user
// //         await register("User1", "user1@example.com", "userpass", "9876543212", "Area 51", "user");
// //         let userLogin = await login("user1@example.com", "userpass");
// //         let userSessionID = userLogin.sessionID;

// //         // User files a complaint
// //         let complaintMessage = await fileComplaint(userSessionID, "Area 51", "Plastic Waste", "High", "image1.jpg");
// //         let complaintID = complaintMessage.match(/Complaint ID: (\w+)/)[1];

// //         // Municipal staff assigns the complaint to Worker1
// //         let assignMsg = await assignComplaint(adminSessionID, complaintID, "Worker1");
// //         assert.strictEqual(assignMsg, `Complaint ${complaintID} assigned to Worker1.`);

// //         // Worker updates complaint status to Resolved
// //         let updateMsg = await updateComplaint(workerSessionID, complaintID, "Resolved", "before.jpg,after.jpg");
// //         assert.strictEqual(updateMsg, `Complaint ${complaintID} updated to 'Resolved'.`);

// //         // Municipal staff checks worker performance
// //         let performanceReport = await workerPerformance(adminSessionID, "Worker1");
// //         assert.ok(performanceReport.includes("Assigned Complaints: 1"));
// //         assert.ok(performanceReport.includes("Resolved Complaints: 1"));

// //         // Municipal staff exports complaints to CSV
// //         let csvData = await exportComplaintsToCSV(adminSessionID);
// //         assert.ok(csvData.includes("ID,Reporter,Location,Waste Type,Severity,Status,Assigned To"));
// //         assert.ok(csvData.includes(`${complaintID},User1,Area 51,Plastic Waste,High,Resolved,Worker1`));

// //         console.log("All tests passed successfully!");
  
// // }

// // runTests();





// // async function testViewMyComplaints() {
// //     let user = await register("John Doe", "john@example.com", "password123", "1234567890", "New York", "User");
// //     let loginData = await login("john@example.com", "password123");
// //     let sessionID = loginData.sessionID;
    
// //     let complaint1 = await fileComplaint(sessionID, "Downtown", "Plastic Waste", "High", "image1.jpg");
// //     let complaint2 = await fileComplaint(sessionID, "Uptown", "Organic Waste", "Medium", "image2.jpg");

// //     let myComplaints = await viewMyComplaints(sessionID);
// //     assert(myComplaints.includes("Downtown - Received (Severity: High)"));
// //     assert(myComplaints.includes("Uptown - Received (Severity: Medium)"));

// //     console.log("✅ testViewMyComplaints passed");
// // }

// // async function testMarkAsSpam() {
// //     let user = await register("Jane Doe", "jane@example.com", "password123", "1234567890", "Los Angeles", "Municipal Staff");
// //     let loginData = await login("jane@example.com", "password123");
// //     let sessionID = loginData.sessionID;

// //     let reporter = await register("Reporter", "reporter@example.com", "password123", "1234567890", "Downtown", "User");
// //     let reporterLogin = await login("reporter@example.com", "password123");
// //     let reporterSessionID = reporterLogin.sessionID;

// //     let complaint = await fileComplaint(reporterSessionID, "Downtown", "E-Waste", "High", "image3.jpg");

// //     let complaintID = complaints[0].id; 

// //     let spamResult = await markAsSpam(sessionID, complaintID);
// //     assert(spamResult === `Complaint ${complaintID} marked as spam.`);

// //     console.log("✅ testMarkAsSpam passed");
// // }

// // async function testViewFeedback() {
// //     let user = await register("Mike Smith", "mike@example.com", "password123", "1234567890", "Chicago", "User");
// //     let loginData = await login("mike@example.com", "password123");
// //     let sessionID = loginData.sessionID;

// //     let complaint = await fileComplaint(sessionID, "Downtown", "Metal Waste", "Low", "image4.jpg");
// //     let complaintID = complaints[0].id; 

// //     complaints[0].status = "Resolved"; 

// //     let feedback = await giveFeedback(sessionID, complaintID, 5, "Great work!");
// //     assert(feedback === `Thank you for your feedback on Complaint ${complaintID}!`);

// //     console.log("✅ testViewFeedback passed");
// // }

// // async function runTests() {
// //     await testViewMyComplaints();
// //     await testMarkAsSpam();
// //     await testViewFeedback();
// // }

// // runTests().catch(err => console.error("❌ Test failed:", err));



// async function testFileComplaint() {
//     users.length = 0;
//     complaints.length = 0;
//     Object.keys(sessions).forEach(key => delete sessions[key]);
    
//     await register("John Doe", "john@example.com", "password123", "1234567890", "New York", "user");
//     let loginRes = await login("john@example.com", "password123");
//     let sessionID = loginRes.sessionID;
    
//     let response = await fileComplaint(sessionID, "New York", "Plastic", "High", "image.jpg", false);
//     assert.strictEqual(complaints.length, 1);
//     assert.strictEqual(complaints[0].reporter, "John Doe");
//     assert.strictEqual(complaints[0].location, "New York");
//     assert.strictEqual(complaints[0].wasteType, "Plastic");
//     assert.strictEqual(complaints[0].severity, "High");
//     assert.strictEqual(complaints[0].image, "image.jpg");
//     assert.strictEqual(complaints[0].status, "Received");
//     console.log("Test case 1 passed!");
    
//     response = await fileComplaint(sessionID, "Los Angeles", "Metal", "Medium", "image2.jpg", true);
//     assert.strictEqual(complaints.length, 2);
//     assert.strictEqual(complaints[1].status, "Urgent");
//     console.log("Test case 2 passed!");
    
//     try {
//         await fileComplaint("invalidSession", "Chicago", "Glass", "Low", "image3.jpg");
//     } catch (error) {
//         assert.strictEqual(error.message, "Please log in to file a complaint!");
//         console.log("Test case 3 passed!");
//     }
// }

// testFileComplaint().then(() => console.log("All test cases passed!"));



