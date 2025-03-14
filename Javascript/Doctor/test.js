const assert = require("assert");
const { DoctorCartApp, ChatManager, Booking, Validator, User, Doctor } = require("./refactor");

async function testUserRegistrationLoginAndProfileEdit() {
    const app = new DoctorCartApp();
    const mockInputs = [
        "user1@example.com", "User1", "password123",  // Register first user
        "user2@example.com", "User2", "password456",  // Register second user
        "user1@example.com", "password123",  // Login first user
        "yes", "NewUser1", "user1new@example.com", // Edit username & email
        "yes", "", // Empty username
        "yes", "validUser", "invalidemail", // Invalid email
        "yes", "user2@example.com", // Duplicate email
        "yes", "validUser", "user1valid@example.com" // Valid email update
    ];
    
    let inputIndex = 0;
    const mockPrompt = (message) => {
        const response = mockInputs[inputIndex];
        inputIndex++;
        return response;
    };
    await app.registerUser(mockPrompt);
    await app.registerUser(mockPrompt);
    assert("user1@example.com" in app.users, "User1 should be registered.");
    assert("user2@example.com" in app.users, "User2 should be registered.");
    
    app.userDashboard = () => app.viewUserProfile(app.users["user1@example.com"], mockPrompt);
    await app.loginUser(mockPrompt);
    await app.viewUserProfile(app.users["user1new@example.com"], mockPrompt); // Empty username
    await app.viewUserProfile(app.users["user1new@example.com"], mockPrompt); // Invalid email
    await app.viewUserProfile(app.users["user1new@example.com"], mockPrompt); // Duplicate email
   
    assert("user1new@example.com" in app.users, "Updated email should be stored.");
    assert(app.users["user1new@example.com"].username === "NewUser1", "Updated username should be stored.");

    assert(app.output.includes("Username must be at least 3 characters long."), "Should detect empty username.");
    assert(app.output.includes("Invalid or existing email."), "Should detect invalid email.");
}

testUserRegistrationLoginAndProfileEdit();

async function testUserAndDoctorRegistrationBooking() {
    console.log("Running test: User and Doctor Registration, Booking, and Profile Update Edge Cases");
    const app = new DoctorCartApp();

    const mockInputs = [
        "user1@example.com", "User1", "password123",  // Register user
        "doctor1@example.com", "Doctor1", "password123", "Hospital1", "9am-5pm", "Cardiology", "100",  // Register doctor
        "user1@example.com", "password123",  // Login as user
        "9am-5pm",  // Book invalid doctor (doctor not available)
        "Fever", 
        "9am-5pm", "Cardiology", "1", "yes",  // Book valid doctor
        "1","no", "Come On Moandy!",  "no",// Add comment
        "1",
        "no",
    ];

    let inputIndex = 0;
    const mockPrompt = (message) => {
        const response = mockInputs[inputIndex];
        inputIndex++;
        return response;
    };

    console.log("\nRegistering first user...");
   await app.registerUser(mockPrompt);

    console.log("\nRegistering first doctor...");
    await app.registerDoctor(mockPrompt);

    // Assertions: Users and doctors should be registered successfully
    assert("user1@example.com" in app.users, "User1 should be registered.");
    assert("doctor1@example.com" in app.doctors, "Doctor1 should be registered.");

    console.log("\nLogging in as user...");
     app.userDashboard = () =>  app.bookDoctor(app.users["user1@example.com"], mockPrompt);;
    await app.loginUser(mockPrompt);

    console.log("\nAttempting to book an invalid doctor...");
    await app.bookDoctor(app.users["user1@example.com"], mockPrompt); // Invalid doctor (doctor unavailable)

    // Assertions for valid booking
    assert(app.users["user1@example.com"].bookings.length === 1, "User should have one booking.");
    assert(app.users["user1@example.com"].bookings[0].doctor.email === "doctor1@example.com", "Booking should be with Doctor1.");

    console.log("\nGoing to doctor profile...");
    await app.manageBookings(app.doctors["doctor1@example.com"], mockPrompt);
    assert(app.output.includes("No doctors available matching your preferences."));
    assert(app.output.includes("Booking confirmed!"));

    await app.viewHistory(app.users["user1@example.com"], mockPrompt); // Invalid doctor (doctor unavailable)

    assert(app.users["user1@example.com"].bookings[0].status = "Come On Monday!", "Feedback should be added to doctor profile.");
    assert(app.output.includes("Doctor's Note: Come On Moandy!"));
    console.log("Test completed: User and Doctor registration, booking, and profile update edge cases covered.");
}

testUserAndDoctorRegistrationBooking();

async function testUserDoctorBookingCancellation() {
    console.log("Running test: User and Doctor Registration, Booking, and Cancellation Edge Cases");
    const app = new DoctorCartApp();

    const user = new User("user2@example.com", "User2", "password456");  // Register user
    const doctor = new Doctor("doctor2@example.com", "Doctor2", "password456", "Hospital2", "10am-4pm", "Dermatology", 150);  // Register doctor
    app.users[user.email] = user;
    app.doctors[doctor.email] = doctor;

    // Mock inputs for the rest of the process
    const mockInputs = [
        "user2@example.com", "password456",  
        "10am-4pm", "Dermatology", "1", "yes",  
        "1", "no", "no", "yes", "Not available on selected day",  
        "1",  
    ];

    let inputIndex = 0;
    const mockPrompt = (message) => {
        const response = mockInputs[inputIndex];
        inputIndex++;
        return response;
    };

    console.log("\nLogging in as user...");
    app.userDashboard = () => app.bookDoctor(user, mockPrompt);  // Using direct user constructor
    await app.loginUser(mockPrompt);

    // Assertions for valid booking
    assert(user.bookings.length === 1, "User should have one booking.");
    assert(user.bookings[0].doctor.email === doctor.email, "Booking should be with Doctor2.");
    assert(user.bookings[0].status === "Pending", "Booking status should be 'Pending'.");

    console.log("\nDoctor canceling the booking...");
    await app.manageBookings(doctor, mockPrompt);  // Using direct doctor constructor

    assert(user.bookings[0].status === "Cancelled: Not available on selected day", "Cancellation reason should be stored.");

    console.log("\nViewing canceled booking in history...");
    await app.viewHistory(user, mockPrompt);
    assert(app.output.includes("This booking has been cancelled. No further actions available."));
    assert(app.output.includes("Cancelled: Not available on selected day"), "User should see the correct cancellation reason.");
    assert(app.output.includes("Booking cancelled successfully."));
    console.log("Test completed: User and Doctor registration, booking, cancellation, and correct status update verified.");
}

testUserDoctorBookingCancellation();


// async function testUserDoctorBookingCancellation() {
//     console.log("Running test: User and Doctor Registration, Booking, and Cancellation Edge Cases");
//     const app = new DoctorCartApp();

//     const mockInputs = [
//         "user2@example.com", "User2", "password456",  // Register user
//         "doctor2@example.com", "Doctor2", "password456", "Hospital2", "10am-4pm", "Dermatology", "150",  // Register doctor
//         "user2@example.com", "password456",  // Login as user
//         "10am-4pm", "Dermatology", "1", "yes",  // Book valid doctor
//         "1", "no","no","yes", "Not available on selected day",  // Cancel booking with reason
//         "1",  // View canceled booking in history
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     console.log("\nRegistering user...");
//    await app.registerUser(mockPrompt);

//     console.log("\nRegistering doctor...");
//     await app.registerDoctor(mockPrompt);

//     // Assertions: Users and doctors should be registered successfully
//     assert("user2@example.com" in app.users, "User2 should be registered.");
//     assert("doctor2@example.com" in app.doctors, "Doctor2 should be registered.");

//     console.log("\nLogging in as user...");
//     app.userDashboard = () => app.bookDoctor(app.users["user2@example.com"], mockPrompt);
//     await app.loginUser(mockPrompt);

//     // Assertions for valid booking
//     assert(app.users["user2@example.com"].bookings.length === 1, "User should have one booking.");
//     assert(app.users["user2@example.com"].bookings[0].doctor.email === "doctor2@example.com", "Booking should be with Doctor2.");
//     assert(app.users["user2@example.com"].bookings[0].status === "Pending", "Booking status should be 'Pending'.");

//     console.log("\nDoctor canceling the booking...");
//     await app.manageBookings(app.doctors["doctor2@example.com"], mockPrompt);

//     assert(app.users["user2@example.com"].bookings[0].status === "Cancelled: Not available on selected day", "Cancellation reason should be stored.");

//     console.log("\nViewing canceled booking in history...");
//     await app.viewHistory(app.users["user2@example.com"], mockPrompt);
//     assert(app.output.includes("This booking has been cancelled. No further actions available."));
//     assert(app.output.includes("Cancelled: Not available on selected day"), "User should see the correct cancellation reason.");
//     assert(app.output.includes("Booking cancelled successfully."));
//     console.log("Test completed: User and Doctor registration, booking, cancellation, and correct status update verified.");
// }

// testUserDoctorBookingCancellation();


// function testDoctorRegistrationLoginAndProfileEdit() {
//     console.log("Running test: Doctor Registration, Login, and Profile Editing Edge Cases");
//     const app = new DoctorCartApp();

//     const mockInputs = [
//         "doctor1@example.com", "Doctor1", "pass1234", "City Hospital", "9 AM - 5 PM", "Cardiology", "500",  // Register first doctor
//         "doctor2@example.com", "Doctor2", "pass5678", "Metro Hospital", "10 AM - 4 PM", "Neurology", "700",  // Register second doctor
//         "doctor1@example.com", "pass1234",  // Login first doctor
//         "yes",  "", // Edit username & email
//         "yes", "doctor1new@example.com", "","", // Empty username
//         "yes", "invalidemail", // Invalid email
//         "yes", "doctor2@example.com", // Duplicate email
//         "yes", "doctor1valid@example.com", "9 AM - 5 PM", "Cardiology", "-900", // Valid email update
//         "yes", "doctor1valid@example.com", "9 AM - 5 PM", "Cardiology", "900", // Valid email update

//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     console.log("\nRegistering first doctor...");
//     app.registerDoctor(mockPrompt);

//     console.log("\nRegistering second doctor...");
//     app.registerDoctor(mockPrompt);

//     // Assertions: Doctors should be registered successfully
//     assert("doctor1@example.com" in app.doctors, "Doctor1 should be registered.");
//     assert("doctor2@example.com" in app.doctors, "Doctor2 should be registered.");

//     console.log("\nLogging in as first doctor...");
//     app.doctorDashboard = () => app.viewDoctorProfile(app.doctors["doctor1@example.com"], mockPrompt);
//     app.loginDoctor(mockPrompt);

//     console.log("\nEditing doctor profile...");
//     app.doctorDashboard = () => app.viewDoctorProfile(app.doctors["doctor1@example.com"], mockPrompt);

//     console.log("\nTesting invalid profile edits...");
//     app.viewDoctorProfile(app.doctors["doctor1@example.com"], mockPrompt); // Empty username
//     app.viewDoctorProfile(app.doctors["doctor1@example.com"], mockPrompt); // Invalid email
//     app.viewDoctorProfile(app.doctors["doctor1@example.com"], mockPrompt); // Duplicate email
//     app.viewDoctorProfile(app.doctors["doctor1@example.com"], mockPrompt); // Duplicate email
//     app.viewDoctorProfile(app.doctors["doctor1@example.com"], mockPrompt); // Duplicate email

//     console.log("\nChecking if profile updates are correct...");
//     // Assertions for error messages
//     assert(app.output.includes("Invalid or existing email."), "Should detect invalid email.");
//     assert(app.output.includes("Input filled cannot be empty."));
//     assert(app.output.includes("Invalid fees."));
//     assert(app.output.includes("Profile updated successfully!"));

//     console.log("Test completed: Doctor registration, login, and profile editing edge cases covered.");
// }

// testDoctorRegistrationLoginAndProfileEdit();


// function testUserDoctorBookingFeedback() {
//     console.log("Running test: User and Doctor Registration, Booking, Completion, and Feedback");
//     const app = new DoctorCartApp();

//     const mockInputs = [
//         "user3@example.com", "User3", "password789",  // Register user
//         "doctor3@example.com", "Doctor3", "password789", "Hospital3", "9am-5pm", "Cardiology", "200",  // Register doctor
//         "user3@example.com", "password789",  // Login as user
//         "9am-5pm", "Cardiology", "1", "yes",  // Book valid doctor
//         "1", "yes",  // Doctor marks booking as completed
//         "1", "yes", "Great experience!",  // User gives feedback
//         "1"  // View feedback in booking history
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     console.log("\nRegistering user...");
//     app.registerUser(mockPrompt);

//     console.log("\nRegistering doctor...");
//     app.registerDoctor(mockPrompt);

//     // Assertions: Users and doctors should be registered successfully
//     assert("user3@example.com" in app.users, "User3 should be registered.");
//     assert("doctor3@example.com" in app.doctors, "Doctor3 should be registered.");

//     console.log("\nLogging in as user...");
//     app.userDashboard = () => app.bookDoctor(app.users["user3@example.com"], mockPrompt);
//     app.loginUser(mockPrompt);

//     // Assertions for valid booking
//     assert(app.users["user3@example.com"].bookings.length === 1, "User should have one booking.");
//     assert(app.users["user3@example.com"].bookings[0].doctor.email === "doctor3@example.com", "Booking should be with Doctor3.");
//     assert(app.users["user3@example.com"].bookings[0].status === "Pending", "Booking status should be 'Pending'.");

//     console.log("\nDoctor marking the booking as completed...");
//     app.manageBookings(app.doctors["doctor3@example.com"], mockPrompt);

//     assert(app.users["user3@example.com"].bookings[0].status === "Completed", "Booking should be marked as 'Completed'.");

//     console.log("\nUser providing feedback...");
//     app.viewHistory(app.users["user3@example.com"], mockPrompt);

//     assert(app.users["user3@example.com"].bookings[0].feedback === "Great experience!", "Feedback should be correctly stored.");

//     console.log("\nViewing feedback in booking history...");
//     app.viewHistory(app.users["user3@example.com"], mockPrompt);
//     assert(app.output.includes("Booking status updated to 'Completed'."));
//     assert(app.output.includes("Great experience!"), "User should see their feedback in history.");
//     assert(app.output.includes("Feedback saved!"));
//     console.log("Test completed: User and Doctor registration, booking, completion, feedback, and correct status update verified.");
// }

// testUserDoctorBookingFeedback();


// function testUserBookingCancellation() {
//     console.log("Running test: User Booking and Cancellation with Reason");
//     const app = new DoctorCartApp();

//     const mockInputs = [
//         "user3@example.com", "User3", "password789",  // Register user
//         "doctor3@example.com", "Doctor3", "password789", "Hospital3", "9am-5pm", "Cardiology", "200",  // Register doctor
//         "user3@example.com", "password789",  // Login as user
//          "9am-5pm", "Cardiology", "1", "yes",  // Book doctor
//         "1", "yes", "Doctor is not available today",  // Cancel booking with reason
//         "1",  // View canceled booking in history
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     console.log("\nRegistering user...");
//     app.registerUser(mockPrompt);

//     console.log("\nRegistering doctor...");
//     app.registerDoctor(mockPrompt);

//     // Assertions: Users and doctors should be registered successfully
//     assert("user3@example.com" in app.users, "User3 should be registered.");
//     assert("doctor3@example.com" in app.doctors, "Doctor3 should be registered.");

//     console.log("\nLogging in as user...");
//     app.userDashboard = () => app.bookDoctor(app.users["user3@example.com"], mockPrompt);
//     app.loginUser(mockPrompt);

//     // Assertions for valid booking
//     assert(app.users["user3@example.com"].bookings.length === 1, "User should have one booking.");
//     assert(app.users["user3@example.com"].bookings[0].doctor.email === "doctor3@example.com", "Booking should be with Doctor3.");
//     assert(app.users["user3@example.com"].bookings[0].status === "Pending", "Booking status should be 'Pending'.");

//     console.log("\nUser canceling the booking...");
//     app.viewHistory(app.users["user3@example.com"], mockPrompt);

//     assert(app.users["user3@example.com"].bookings[0].status === "Cancelled: Doctor is not available today", "Cancellation reason should be stored correctly.");

//     console.log("\nViewing canceled booking in history...");
//     app.viewHistory(app.users["user3@example.com"], mockPrompt);
//     assert(app.output.includes("This booking has been cancelled. No further actions available."));
//     assert(app.output.includes("Cancelled: Doctor is not available today"), "User should see the correct cancellation reason.");
//     assert(app.output.includes("Booking cancelled successfully."));
    
//     console.log("Test completed: User registration, doctor registration, booking, cancellation, and correct status update verified.");
// }

// testUserBookingCancellation();



async function testUserDoctorRegistrationBookingAndChat() {
    console.log("Running test: User & Doctor Registration, Booking, and Chat Functionality");
    const app = new DoctorCartApp();
    const chatManager = new ChatManager();

    const mockInputs = [
        // Register User
        "user1@example.com", "User1", "password123",

        // Register Doctor
        "doctor1@example.com", "Doctor1", "password456", "City Hospital", "Monday", "Heart Pain", "500",

        // Login as User
        "user1@example.com", "password123",

        "Monday", "Heart Pain", // Booking details
        "1", // Selecting first doctor
        "yes",

        "1", // Select booked doctor
        "Hello, doctor!", 
        "exit", // Chat messages
        "exit", 

    ];

    let inputIndex = 0;
    const mockPrompt = (message) => {
        const response = mockInputs[inputIndex];
        inputIndex++;
        return response;
    };
    await app.registerUser(mockPrompt);
    await app.registerDoctor(mockPrompt);
    app.userDashboard = (user) => {
        app.chatWithDoctor(user, mockPrompt); // Attempt to chat first (invalid case)
       
    };
    await app.loginUser(mockPrompt);
    
    await app.bookDoctor(app.users["user1@example.com"], mockPrompt); // Booking doctor
    await app.chatWithDoctor(app.users["user1@example.com"], mockPrompt); // Chat with doctor
    await chatManager.handleChat(app.users["user1@example.com"].bookings[0], "User", mockPrompt);
    const booking = app.users["user1@example.com"].bookings[0];
    assert(app.output.includes("No bookings available to chat."));
    assert(booking.chatMessages.includes("User: Hello, doctor!"), "Chat message from user should be recorded.");

}

testUserDoctorRegistrationBookingAndChat();



// function testUserAndDoctorLogin() {
//     console.log("Running test: User & Doctor Login Edge Cases");
//     const app = new DoctorCartApp();

//     const mockInputs = [
//         // User Registration
//         "user@example.com", "User123", "password123", 
        
//         // Doctor Registration
//         "doctor@example.com", "DrSmith", "securePass", "City Hospital", "Monday-Friday", "Cardiology", "1000",

//         // Invalid User Login

//        "invalid@example.com", "wrongpass",
//        "user@example.com", "wrongpass",
//          "", "password123",
        
//         // Invalid Doctor Login
//         "doctor@example.com", "wrongpass",
//          "invalid@doc.com", "securePass",
//         "", "securePass",
        
//         // Valid User Login
//         "user@example.com", "password123", 
        
//         // Valid Doctor Login
//         "doctor@example.com", "securePass",
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     console.log("\nTesting User Registration...");
//     app.registerUser(mockPrompt);
    
//     console.log("\nTesting Doctor Registration...");
//     app.registerDoctor(mockPrompt);

//     console.log("\nTesting Invalid User Logins...");
//     app.loginUser(mockPrompt);
//     app.loginUser(mockPrompt);
//     app.loginUser(mockPrompt);

//     console.log("\nTesting Invalid Doctor Logins...");
//     app.loginDoctor(mockPrompt);
//     app.loginDoctor(mockPrompt);
//     app.loginDoctor(mockPrompt);

//     console.log("\nChecking if valid user and doctor are registered...");
//     assert(app.users["user@example.com"] !== undefined, "User should be registered.");
//     assert(app.doctors["doctor@example.com"] !== undefined, "Doctor should be registered.");
//     assert(app.users["user@example.com"].username === "User123", "User username should be 'User123'.");
//     assert(app.doctors["doctor@example.com"].username === "DrSmith", "Doctor username should be 'DrSmith'.");

//     console.log("\nChecking login error messages...");
//     assert(app.output.includes("Invalid email or password."), "Invalid login should display an error.");

//     console.log("Test completed: User & Doctor Login edge cases covered.");
// }

// testUserAndDoctorLogin();

// function testDoctorRegistration() {
//     console.log("Running test: Doctor Registration Edge Cases");
//     const app = new DoctorCartApp();
    
//     const mockInputs = [
//         "",                             // Empty email
//         "invalidemail",                 // Invalid email format
//         "doctor@example.com", "Dr",  // Short username
//         "doctor@example.com", "Doctor", "pass", // Short password
//         "doctor@example.com", "Doctor", "password123", "", "9AM-5PM", "Cardiology", // Empty hospital
//         "doctor@example.com", "Doctor", "password123", "Hospital A", "", "Cardiology",  // Empty availability
//         "doctor@example.com", "Doctor", "password123", "Hospital A", "9AM-5PM", "",  // Empty specialization
//         "doctor@example.com", "Doctor", "password123", "Hospital A", "9AM-5PM", "Cardiology", "-50", // Negative fees
//         "doctor@example.com", "Doctor", "password123", "Hospital A", "9AM-5PM", "Cardiology", "abc", // Invalid fees
//         "doctor@example.com", "Doctor", "password123", "Hospital A", "9AM-5PM", "Cardiology", "100", // Valid registration
//         "doctor@example.com", "AnotherDoctor", "password123", "Hospital B", "10AM-4PM", "Neurology", "200" // Duplicate email
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     console.log("\nTesting empty email...");
//     app.registerDoctor(mockPrompt);

//     console.log("\nTesting invalid email format...");
//     app.registerDoctor(mockPrompt);

//     console.log("\nTesting short username...");
//     app.registerDoctor(mockPrompt);

//     console.log("\nTesting short password...");
//     app.registerDoctor(mockPrompt);

//     console.log("\nTesting empty hospital...");
//     app.registerDoctor(mockPrompt);

//     console.log("\nTesting empty availability...");
//     app.registerDoctor(mockPrompt);

//     console.log("\nTesting empty specialization...");
//     app.registerDoctor(mockPrompt);

//     console.log("\nTesting negative fees...");
//     app.registerDoctor(mockPrompt);

//     console.log("\nTesting invalid fees...");
//     app.registerDoctor(mockPrompt);

//     console.log("\nTesting valid registration...");
//     app.registerDoctor(mockPrompt);

//     console.log("\nTesting duplicate email...");
//     app.registerDoctor(mockPrompt);

//     console.log("\nChecking if valid doctor is registered...");
//     assert(app.doctors["doctor@example.com"] !== undefined, "Valid doctor should be registered.");
//     assert(app.doctors["doctor@example.com"].username === "Doctor", "Username should be 'Doctor'.");
//     assert(app.doctors["doctor@example.com"].hospital === "Hospital A", "Hospital should be 'Hospital A'.");

//     assert(app.output.includes("Invalid or existing email."));
//     assert(app.output.includes("Username must be at least 3 characters long."));
//     assert(app.output.includes("Password must be at least 6 characters long."));
//     assert(app.output.includes("Input filled cannot be empty."));
//     assert(app.output.includes("Invalid fees."));

//     console.log("Test completed: Doctor registration edge cases covered.");
// }

// testDoctorRegistration();

// function testUserRegistration() {
//     console.log("Running test: User Registration Edge Cases");
//     const app = new DoctorCartApp();
    
//     const mockInputs = [
//         "",                             // Empty email
//         "invalidemail",                 // Invalid email format
//         "valid@example.com", "User", "pass",  // Valid email, short password
//         "valid@example.com", "Us",  // Short username
//         "valid@example.com", "User", "password123",  // Valid registration
//         "valid@example.com",   // Duplicate email
//         "new@example.com", "NewUser", "pass123"  // Another valid registration
//     ];

//     let inputIndex = 0;
//     const mockPrompt = (message) => {
//         const response = mockInputs[inputIndex];
//         inputIndex++;
//         return response;
//     };

//     console.log("\nTesting empty email...");
//     app.registerUser(mockPrompt);

//     console.log("\nTesting invalid email format...");
//     app.registerUser(mockPrompt);

//     console.log("\nTesting short password...");
//     app.registerUser(mockPrompt);

//     console.log("\nTesting short username...");
//     app.registerUser(mockPrompt);

//     console.log("\nTesting valid registration...");
//     app.registerUser(mockPrompt);

//     console.log("\nTesting duplicate email...");
//     app.registerUser(mockPrompt);

//     console.log("\nTesting another valid registration...");
//     app.registerUser(mockPrompt);

//     console.log("\nChecking if valid users are registered...");
//     assert(app.users["valid@example.com"] !== undefined, "Valid user should be registered.");
//     assert(app.users["new@example.com"] !== undefined, "New valid user should be registered.");
//     assert(app.users["valid@example.com"].username === "User", "Username should be 'User'.");

//     assert(app.output.includes("Invalid or existing email."));
//     assert(app.output.includes("Username must be at least 3 characters long."));
//     assert(app.output.includes("Password must be at least 6 characters long."));


//     console.log("Test completed: User registration edge cases covered.");
// }

// testUserRegistration();

