const prompt = require("prompt-sync")();


class ValidationInput {

    static validateEmail(email) {
        // Simple email validation regex
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        return emailRegex.test(email);
    }

    static validateBloodGroup(bloodGroup) {
        // Example: Validate if blood group is one of the common types
        const validBloodGroups = ['A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-'];
        return validBloodGroups.includes(bloodGroup.toUpperCase());
    }

    static validateContact(contact) {
        // Example: Validate if contact number is a valid format
        const contactRegex = /^[0-9]{10}$/;
        return contactRegex.test(contact);
    }
}



class User {
    constructor(username, email, bloodGroup, contact, location, password) {
        this.username = username;
        this.email = email;
        this.bloodGroup = bloodGroup;
        this.contact = contact;
        this.location = location;
        this.password = password;
    }
}

class BloodRequest {
    constructor(username, bloodGroup, quantity, urgency, contact, location) {
        this.username = username;
        this.bloodGroup = bloodGroup;
        this.quantity = quantity;
        this.urgency = urgency;
        this.contact = contact;
        this.location = location;
        this.contributions = [];
        this.fulfilled = false;
    }
}

class Event {
    constructor(name, date, venue, description) {
        this.name = name;
        this.date = date;
        this.venue = venue;
        this.description = description;
        this.members = 0;
        this.attendees = [];
    }
}

class Chat {
    constructor() {
        this.chats = new Map();
    }

    startChat(currentUser, selectedUser) {
        const chatKey = [currentUser.email, selectedUser.email].sort().join("-");
        if (!this.chats.has(chatKey)) {
            this.chats.set(chatKey, []);
        }
        return this.chats.get(chatKey);
    }

    displayChat(chatHistory) {
        console.log("\n-- Chat History --");
        chatHistory.forEach((msg) => {
            console.log(`${msg.sender}: ${msg.message}`);
        });
        console.log("-- End of Chat --\n");
    }
}

class BloodDonationApp {
    constructor() {
        this.users = [];
        this.bloodRequests = [];
        this.events = [];
        this.currentUser = null;
        this.chatManager = new Chat();
    }

    register(prompt) {
        console.log("\n-- Register --");
        const username = prompt("Enter username: ");
        const email = prompt("Enter email: ");
         // Check if email is already registered
         const emailExists = this.users.some((user) => user.email === email);
         if (emailExists) {
             console.log("This email is already registered. Please use a different email.\n");
             return;
         }
         if (!ValidationInput.validateEmail(email)) {
            console.log("Invalid email format. Please enter a valid email.");
            return;
        }

        const bloodGroup = prompt("Enter blood group: ");
        if (!ValidationInput.validateBloodGroup(bloodGroup)) {
            console.log("Invalid blood group. Please enter a valid blood group type (e.g., A+, B-, AB+, O-).");
            return;
        }
        const contact = prompt("Enter contact number: ");
        if (!ValidationInput.validateContact(contact)) {
            console.log("Invalid contact number format. Please enter a 10-digit contact number.");
            return;
        }
        const location = prompt("Enter location: ");
        const password = prompt("Enter password: ");

        const newUser = new User(username, email, bloodGroup, contact, location, password);
        this.users.push(newUser);
        console.log("Registration successful!\n");
    }

    login(prompt) {
        console.log("\n-- Login --");
        const email = prompt("Enter email: ");
        const password = prompt("Enter password: ");

        const user = this.users.find((u) => u.email === email && u.password === password);

        if (user) {
            console.log("Login successful!\n");
            this.currentUser = user;
            this.loggedInMenu();
        } else {
            console.log("Invalid email or password.\n");
        }
    }

    viewProfile(prompt) {
        console.log("\n-- Profile --");
        console.log(`Username: ${this.currentUser.username}`);
        console.log(`Email: ${this.currentUser.email}`);
        console.log(`Blood Group: ${this.currentUser.bloodGroup}`);
        console.log(`Contact: ${this.currentUser.contact}`);
        console.log(`Location: ${this.currentUser.location}`);

        const edit = prompt("Do you want to edit your profile? (yes/no): ");
        if (edit === "yes") {
            this.currentUser.bloodGroup = prompt("Enter new blood group: ");
            this.currentUser.contact = prompt("Enter new contact number: ");
            this.currentUser.location = prompt("Enter new location: ");
            console.log("Profile updated!\n");
        }
    }

    makeRequest(prompt) {
        console.log("\n-- Make a Request or Event --");
        const type = prompt("Do you want to make a blood request or create an event? (request/event): ").toLowerCase();

        if (type === "request") {
            const bloodGroup = prompt("Enter blood group needed: ");
            const quantity = prompt("Enter quantity needed: ");
            const urgency = prompt("Enter urgency level (e.g., high/medium/low): ");
            const location = prompt("Enter location: ");

            const newRequest = new BloodRequest(this.currentUser.username, bloodGroup, quantity, urgency, this.currentUser.contact, location);
            this.bloodRequests.push(newRequest);
            console.log("Blood request created!\n");
        } else if (type === "event") {
            const name = prompt("Enter event name: ");
            const date = prompt("Enter event date: ");
            const venue = prompt("Enter venue: ");
            const description = prompt("Enter description: ");

            const newEvent = new Event(name, date, venue, description);
            this.events.push(newEvent);
            console.log("Event created!\n");
        } else {
            console.log("Invalid option.\n");
        }
    }

    viewAllRequests(prompt) {
        console.log("\n-- All Blood Requests --");
        this.bloodRequests.forEach((req, index) => {
            console.log(`${index + 1}. ${req.username} (${req.bloodGroup})`);
        });

        const choice = parseInt(prompt("Enter the number to view details (or 0 to go back): "));
        if (choice > 0 && choice <= this.bloodRequests.length) {
            const request = this.bloodRequests[choice - 1];
            this.displayRequestDetails(request);
        }
    }

    displayRequestDetails(request, prompt) {
        console.log("\n-- Request Details --");
        console.log(`Name: ${request.username}`);
        console.log(`Blood Group: ${request.bloodGroup}`);
        console.log(`Quantity Needed: ${request.quantity}`);
        console.log(`Urgency: ${request.urgency}`);
        console.log(`Contact: ${request.contact}`);
        console.log(`Location: ${request.location}`);

        if (request.fulfilled) {
            console.log("This request has already been fulfilled.\n");
            return;
        }

        if (request.username === this.currentUser.username) {
            this.handleOwnRequest(request);
        } else {
            this.handleOtherRequest(request);
        }
    }

    handleOwnRequest(request, prompt) {
        console.log("\n-- Contributions --");
        if (request.contributions.length > 0) {
            request.contributions.forEach((c, index) => {
                console.log(`${index + 1}. ${c.helper} (Contact: ${c.contact})`);
            });
        } else {
            console.log("No contributions yet.");
        }

        const fulfilled = prompt("Is this request fulfilled? (yes/no): ")
        if (fulfilled === "yes") {
            request.fulfilled = true;
            console.log("Request marked as fulfilled.\n");
        }
    }

    handleOtherRequest(request, prompt) {
        const hasContributed = request.contributions.some(
            (contribution) => contribution.helper === this.currentUser.username
        );

        if (hasContributed) {
            console.log("You have already contributed to this request.\n");
        } else {
            const help = prompt("Do you want to help? (yes/no): ").toLowerCase();
            if (help === "yes") {
                request.contributions.push({
                    helper: this.currentUser.username,
                    contact: this.currentUser.contact,
                });
                console.log("Thank you for your contribution!\n");
            }
        }
    }

    viewGuidelines() {
        console.log("\n-- Blood Donation Guidelines --");
        console.log("1. Ensure you are healthy and meet eligibility criteria before donating blood.");
        console.log("2. Avoid alcohol and get adequate rest before donation.");
        console.log("3. Stay hydrated and eat a healthy meal before donating blood.");
        console.log("4. Wait at least 56 days between donations.");
        console.log("5. Avoid heavy lifting or strenuous activities after donation.");
       
    }

    viewEvents(prompt) {
        console.log("\n-- Upcoming Events --");
        this.events.forEach((event, index) => {
            console.log(`${index + 1}. ${event.name} (${event.date}) - Members: ${event.members}`);
        });

        const choice = parseInt(prompt("Enter the number of events to view details (or 0 to go back): "));
        if (choice > 0 && choice <= this.events.length) {
            const event = this.events[choice - 1];
            this.displayEventDetails(event);
        }
    }

    displayEventDetails(event, prompt) {
        console.log("\n-- Event Details --");
        console.log(`Name: ${event.name}`);
        console.log(`Date: ${event.date}`);
        console.log(`Venue: ${event.venue}`);
        console.log(`Description: ${event.description}`);

        if (event.attendees.includes(this.currentUser.username)) {
            console.log("You have already marked yourself as attending this event.\n");
        } else {
            const participate = prompt("Do you want to participate in this event? (yes/no): ").toLowerCase();
            if (participate === "yes") {
                event.members += 1;
                event.attendees.push(this.currentUser.username);
                console.log("You have been added to the event!\n");
            }
        }
    }

    chatWithUser(prompt) {
        console.log("\n-- Chat with User --");
        this.users.forEach((user, index) => {
            console.log(`${index + 1}. ${user.username} (${user.bloodGroup})`);
        });

        const choice = parseInt(prompt("Enter the number to start chat (or 0 to go back): "));
        if (choice > 0 && choice <= this.users.length) {
            const selectedUser = this.users[choice - 1];
            if (selectedUser.email === this.currentUser.email) {
                console.log("You cannot chat with yourself.\n");
                return;
            }

            const chatHistory = this.chatManager.startChat(this.currentUser, selectedUser);
            this.chatLoop(chatHistory);
        }
    }

    chatLoop(chatHistory, prompt) {
        const chatInteraction = () => {
            const message = prompt(`${this.currentUser.username}: `);
            if (message.toLowerCase() === "exit") {
                console.log("Exiting chat...\n");
                return;
            }
            chatHistory.push({ sender: this.currentUser.username, message });
            this.chatManager.displayChat(chatHistory);
            chatInteraction();
        };

        chatInteraction();
    }

    loggedInMenu() {
        while (true) {
            console.log("\n-- Logged-In Menu --");
            console.log("1. View Profile");
            console.log("2. All Requests");
            console.log("3. Make Request/Event");
            console.log("4. View Guidelines");
            console.log("5. View Upcoming Events");
            console.log("6. Chat with User");
            console.log("7. Logout");

            const choice = prompt("Choose an option: ");
            switch (choice) {
                case "1":
                    this.viewProfile();
                    break;
                case "2":
                    this.viewAllRequests();
                    break;
                case "3":
                    this.makeRequest();
                    break;
                case "4":
                    this.viewGuidelines();
                    break;
                case "5":
                    this.viewEvents();
                    break;
                case "6":
                    this.chatWithUser();
                    break;
                case "7":
                    this.currentUser = null;
                    console.log("Logged out successfully!\n");
                    return;
                default:
                    console.log("Invalid choice. Try again.\n");
            }
        }
    }

    mainMenu() {
        while (true) {
            console.log("\n-- Blood Donation App --");
            console.log("1. Register");
            console.log("2. Login");
            console.log("3. Exit");

            const choice = prompt("Choose an option: ");
            switch (choice) {
                case "1":
                    this.register();
                    break;
                case "2":
                    this.login();
                    break;
                case "3":
                    console.log("Exiting the app. Goodbye!");
                    return;
                default:
                    console.log("Invalid choice. Try again.\n");
            }
        }
    }
}

// const app = new BloodDonationApp();
// app.mainMenu();

module.exports = {
    User,
    BloodRequest,
    Event,
    Chat,
    BloodDonationApp,
};


// const prompt = require("prompt-sync")();

// // Store data
// let users = [];
// let bloodRequests = [];
// let events = [];
// let currentUser = null;
// let chats = new Map(); // Store chats by user pairs

// // Function to register a user
// function register() {
//     console.log("\n-- Register --");
//     const username = prompt("Enter username: ");
//     const email = prompt("Enter email: ");
//     const bloodGroup = prompt("Enter blood group: ");
//     const contact = prompt("Enter contact number: ");
//     const location = prompt("Enter location: ");
//     const password = prompt("Enter password: ");

//     users.push({ username, email, bloodGroup, contact, location, password });
//     console.log("Registration successful!\n");
// }

// // Function to log in
// function login() {
//     console.log("\n-- Login --");
//     const email = prompt("Enter email: ");
//     const password = prompt("Enter password: ");

//     const user = users.find((u) => u.email === email && u.password === password);

//     if (user) {
//         console.log("Login successful!\n");
//         currentUser = user;
//         loggedInMenu();
//     } else {
//         console.log("Invalid email or password.\n");
//     }
// }

// // Function to view and edit profile
// function viewProfile() {
//     console.log("\n-- Profile --");
//     console.log(`Username: ${currentUser.username}`);
//     console.log(`Email: ${currentUser.email}`);
//     console.log(`Blood Group: ${currentUser.bloodGroup}`);
//     console.log(`Contact: ${currentUser.contact}`);
//     console.log(`Location: ${currentUser.location}`);

//     const edit = prompt("Do you want to edit your profile? (yes/no): ");
//     if (edit.toLowerCase() === "yes") {
//         currentUser.bloodGroup = prompt("Enter new blood group: ");
//         currentUser.contact = prompt("Enter new contact number: ");
//         currentUser.location = prompt("Enter new location: ");
//         console.log("Profile updated!\n");
//     }
// }

// // Function to make a blood request or event
// function makeRequest() {
//     console.log("\n-- Make a Request or Event --");
//     const type = prompt("Do you want to make a blood request or create an event? (request/event): ").toLowerCase();

//     if (type === "request") {
//         const bloodGroup = prompt("Enter blood group needed: ");
//         const quantity = prompt("Enter quantity needed: ");
//         const urgency = prompt("Enter urgency level (e.g., high/medium/low): ");
//         const location = prompt("Enter location: ");

//         bloodRequests.push({
//             username: currentUser.username,
//             bloodGroup,
//             quantity,
//             urgency,
//             contact: currentUser.contact,
//             location,
//             contributions: [],
//             fulfilled: false,
//         });

//         console.log("Blood request created!\n");
//     } else if (type === "event") {
//         const name = prompt("Enter event name: ");
//         const date = prompt("Enter event date: ");
//         const venue = prompt("Enter venue: ");
//         const description = prompt("Enter description: ");

//         events.push({ name, date, venue, description, members: 0 });
//         console.log("Event created!\n");
//     } else {
//         console.log("Invalid option.\n");
//     }
// }


// // Function to view all blood requests
// function viewAllRequests() {
//     console.log("\n-- All Blood Requests --");
//     bloodRequests.forEach((req, index) => {
//         console.log(`${index + 1}. ${req.username} (${req.bloodGroup})`);
//     });

//     const choice = parseInt(prompt("Enter the number to view details (or 0 to go back): "));
//     if (choice > 0 && choice <= bloodRequests.length) {
//         const request = bloodRequests[choice - 1];
//         console.log("\n-- Request Details --");
//         console.log(`Name: ${request.username}`);
//         console.log(`Blood Group: ${request.bloodGroup}`);
//         console.log(`Quantity Needed: ${request.quantity}`);
//         console.log(`Urgency: ${request.urgency}`);
//         console.log(`Contact: ${request.contact}`);
//         console.log(`Location: ${request.location}`);

//         if (request.fulfilled) {
//             console.log("This request has already been fulfilled.\n");
//             return;
//         }

//         if (request.username === currentUser.username) {
//             console.log("\n-- Contributions --");
//             if (request.contributions.length > 0) {
//                 request.contributions.forEach((c, index) => {
//                     console.log(`${index + 1}. ${c.helper} (Contact: ${c.contact})`);
//                 });
//             } else {
//                 console.log("No contributions yet.");
//             }

//             const fulfilled = prompt("Is this request fulfilled? (yes/no): ").toLowerCase();
//             if (fulfilled === "yes") {
//                 request.fulfilled = true;
//                 console.log("Request marked as fulfilled.\n");
//             }
//         } else {
//             // Check if the user has already contributed
//             const hasContributed = request.contributions.some(
//                 (contribution) => contribution.helper === currentUser.username
//             );

//             if (hasContributed) {
//                 console.log("You have already contributed to this request.\n");
//             } else {
//                 const help = prompt("Do you want to help? (yes/no): ").toLowerCase();
//                 if (help === "yes") {
//                     request.contributions.push({
//                         helper: currentUser.username,
//                         contact: currentUser.contact,
//                     });
//                     console.log("Thank you for your contribution!\n");
//                 }
//             }
//         }
//     }
// }


// // Function to display guidelines
// function viewGuidelines() {
//     console.log("\n-- Blood Donation Guidelines --");
//     console.log("1. Ensure you are healthy and meet eligibility criteria before donating blood.");
//     console.log("2. Avoid alcohol and get adequate rest before donation.");
//     console.log("3. Stay hydrated and eat a healthy meal before donating blood.");
//     console.log("4. Wait at least 56 days between donations.");
//     console.log("5. Avoid heavy lifting or strenuous activities after donation.\n");
// }
// // Function to view upcoming events
// // Function to view upcoming events
// function viewEvents() {
//     console.log("\n-- Upcoming Events --");
//     events.forEach((event, index) => {
//         console.log(`${index + 1}. ${event.name} (${event.date}) - Members: ${event.members}`);
//     });

//     const choice = parseInt(prompt("Enter the number of events to view details (or 0 to go back): "));
//     if (choice > 0 && choice <= events.length) {
//         const event = events[choice - 1];
//         console.log("\n-- Event Details --");
//         console.log(`Name: ${event.name}`);
//         console.log(`Date: ${event.date}`);
//         console.log(`Venue: ${event.venue}`);
//         console.log(`Description: ${event.description}`);

//         // Initialize attendees list if not already present
//         if (!event.attendees) {
//             event.attendees = [];
//         }

//         if (event.attendees.includes(currentUser.username)) {
//             console.log("You have already marked yourself as attending this event.\n");
//         } else {
//             const participate = prompt("Do you want to participate in this event? (yes/no): ").toLowerCase();
//             if (participate === "yes") {
//                 event.members += 1;
//                 event.attendees.push(currentUser.username);
//                 console.log("You have been added to the event!\n");
//             }
//         }
//     }
// }


// // Function to chat with users
// function chatWithUser() {
//     console.log("\n-- Chat with User --");
//     users.forEach((user, index) => {
//         console.log(`${index + 1}. ${user.username} (${user.bloodGroup})`);
//     });

//     const choice = parseInt(prompt("Enter the number to start chat (or 0 to go back): "));
//     if (choice > 0 && choice <= users.length) {
//         const selectedUser = users[choice - 1];
//         if (selectedUser.email === currentUser.email) {
//             console.log("You cannot chat with yourself.\n");
//             return;
//         }

//         console.log(`\nStarting chat with ${selectedUser.username}...`);
//         const chatKey = [currentUser.email, selectedUser.email].sort().join("-");
//         if (!chats.has(chatKey)) {
//             chats.set(chatKey, []);
//         }

//         const chatHistory = chats.get(chatKey);
//         displayChat(chatHistory);

//         const chatLoop = () => {
//             const message = prompt(`${currentUser.username}: `);
//             if (message.toLowerCase() === "exit") {
//                 console.log("Exiting chat...\n");
//                 return;
//             }
//             chatHistory.push({ sender: currentUser.username, message });
//             chats.set(chatKey, chatHistory);
//             displayChat(chatHistory);
//             chatLoop();
//         };

//         chatLoop();
//     }
// }

// // Function to display chat history
// function displayChat(chatHistory) {
//     console.log("\n-- Chat History --");
//     chatHistory.forEach((msg) => {
//         console.log(`${msg.sender}: ${msg.message}`);
//     });
//     console.log("-- End of Chat --\n");
// }

// // Logged-in menu
// function loggedInMenu() {
//     while (true) {
//         console.log("\n-- Logged-In Menu --");
//         console.log("1. View Profile");
//         console.log("2. All Requests");
//         console.log("3. Make Request/Event");
//         console.log("4. View Guidelines");
//         console.log("5. View Upcoming Events");
//         console.log("6. Chat with User");
//         console.log("7. Logout");

//         const choice = prompt("Choose an option: ");
//         switch (choice) {
//             case "1":
//                 viewProfile();
//                 break;
//             case "2":
//                 viewAllRequests();
//                 break;
//             case "3":
//                 makeRequest();
//                 break;
//             case "4":
//                 viewGuidelines();
//                 break;
//             case "5":
//                 viewEvents();
//                 break;
//             case "6":
//                 chatWithUser();
//                 break;
//             case "7":
//                 currentUser = null;
//                 console.log("Logged out successfully!\n");
//                 return;
//             default:
//                 console.log("Invalid choice. Try again.\n");
//         }
//     }
// }

// // Main menu
// function mainMenu() {
//     while (true) {
//         console.log("\n-- Blood Donation App --");
//         console.log("1. Register");
//         console.log("2. Login");
//         console.log("3. Exit");

//         const choice = prompt("Choose an option: ");
//         switch (choice) {
//             case "1":
//                 register();
//                 break;
//             case "2":
//                 login();
//                 break;
//             case "3":
//                 console.log("Exiting the app. Goodbye!");
//                 return;
//             default:
//                 console.log("Invalid choice. Try again.\n");
//         }
//     }
// }

// mainMenu(prompt);

// module.exports = {
//     users,
//     bloodRequests,
//     events,
//     currentUser,
//     chats,
//     register,
//     login,
//     viewProfile,
//     makeRequest,
//     viewAllRequests,
//     viewEvents,
//     chatWithUser,
//     loggedInMenu,
// };




// const prompt = require("prompt-sync")();

// // Store data
// let users = [];
// let bloodRequests = [];
// let currentUser = null;
// let chats = new Map(); // Store chats by user pairs

// // Function to register a user
// function register() {
//     console.log("\n-- Register --");
//     const username = prompt("Enter username: ");
//     const email = prompt("Enter email: ");
//     const bloodGroup = prompt("Enter blood group: ");
//     const contact = prompt("Enter contact number: ");
//     const location = prompt("Enter location: ");
//     const password = prompt("Enter password: ");

//     users.push({ username, email, bloodGroup, contact, location, password });
//     console.log("Registration successful!\n");
// }

// // Function to log in
// function login() {
//     console.log("\n-- Login --");
//     const email = prompt("Enter email: ");
//     const password = prompt("Enter password: ");

//     const user = users.find((u) => u.email === email && u.password === password);

//     if (user) {
//         console.log("Login successful!\n");
//         currentUser = user;
//         loggedInMenu();
//     } else {
//         console.log("Invalid email or password.\n");
//     }
// }

// // Function to view and edit profile
// function viewProfile() {
//     console.log("\n-- Profile --");
//     console.log(`Username: ${currentUser.username}`);
//     console.log(`Email: ${currentUser.email}`);
//     console.log(`Blood Group: ${currentUser.bloodGroup}`);
//     console.log(`Contact: ${currentUser.contact}`);
//     console.log(`Location: ${currentUser.location}`);

//     const edit = prompt("Do you want to edit your profile? (yes/no): ");
//     if (edit.toLowerCase() === "yes") {
//         currentUser.bloodGroup = prompt("Enter new blood group: ");
//         currentUser.contact = prompt("Enter new contact number: ");
//         currentUser.location = prompt("Enter new location: ");
//         console.log("Profile updated!\n");
//     }
// }

// // Function to make a blood request
// function makeRequest() {
//     console.log("\n-- Make a Blood Request --");
//     const bloodGroup = prompt("Enter blood group needed: ");
//     const quantity = prompt("Enter quantity needed: ");
//     const urgency = prompt("Enter urgency level (e.g., high/medium/low): ");
//     const location = prompt("Enter location: ");

//     bloodRequests.push({
//         username: currentUser.username,
//         bloodGroup,
//         quantity,
//         urgency,
//         contact: currentUser.contact,
//         location,
//         contributions: [],
//     });

//     console.log("Blood request created!\n");
// }

// // Function to view all requests
// function viewAllRequests() {
//     console.log("\n-- All Blood Requests --");
//     bloodRequests.forEach((req, index) => {
//         console.log(`${index + 1}. ${req.username} (${req.bloodGroup})`);
//     });

//     const choice = parseInt(prompt("Enter the number to view details (or 0 to go back): "));
//     if (choice > 0 && choice <= bloodRequests.length) {
//         const request = bloodRequests[choice - 1];
//         console.log("\n-- Request Details --");
//         console.log(`Name: ${request.username}`);
//         console.log(`Blood Group: ${request.bloodGroup}`);
//         console.log(`Quantity Needed: ${request.quantity}`);
//         console.log(`Urgency: ${request.urgency}`);
//         console.log(`Contact: ${request.contact}`);
//         console.log(`Location: ${request.location}`);

//         if (request.username === currentUser.username) {
//             // Show contributions for the user's own request
//             console.log("\n-- Contributions --");
//             if (request.contributions.length > 0) {
//                 request.contributions.forEach((c, index) => {
//                     console.log(`${index + 1}. ${c.helper} (Contact: ${c.contact})`);
//                 });
//             } else {
//                 console.log("No contributions yet.");
//             }
//         } else {
//             // Allow others to contribute
//             if (!request.contributions.some((c) => c.helper === currentUser.username)) {
//                 const help = prompt("Do you want to help? (yes/no): ");
//                 if (help.toLowerCase() === "yes") {
//                     request.contributions.push({ helper: currentUser.username, contact: currentUser.contact });
//                     console.log("Thank you for your contribution!\n");
//                 }
//             } else {
//                 console.log("You have already contributed to this request.\n");
//             }
//         }
//     }
// }

// // Function to chat with users
// function chatWithUser() {
//     console.log("\n-- Chat with User --");
//     users.forEach((user, index) => {
//         console.log(`${index + 1}. ${user.username} (${user.bloodGroup})`);
//     });

//     const choice = parseInt(prompt("Enter the number to start chat (or 0 to go back): "));
//     if (choice > 0 && choice <= users.length) {
//         const selectedUser = users[choice - 1];
//         if (selectedUser.email === currentUser.email) {
//             console.log("You cannot chat with yourself.\n");
//             return;
//         }

//         console.log(`\nStarting chat with ${selectedUser.username}...`);
//         const chatKey = [currentUser.email, selectedUser.email].sort().join("-");
//         if (!chats.has(chatKey)) {
//             chats.set(chatKey, []);
//         }

//         const chatHistory = chats.get(chatKey);
//         displayChat(chatHistory);

//         const chatLoop = () => {
//             const message = prompt(`${currentUser.username}: `);
//             if (message.toLowerCase() === "exit") {
//                 console.log("Exiting chat...\n");
//                 return;
//             }
//             chatHistory.push({ sender: currentUser.username, message });
//             chats.set(chatKey, chatHistory);
//             displayChat(chatHistory);
//             chatLoop();
//         };

//         chatLoop();
//     }
// }

// // Function to display chat history
// function displayChat(chatHistory) {
//     console.log("\n-- Chat History --");
//     chatHistory.forEach((msg) => {
//         console.log(`${msg.sender}: ${msg.message}`);
//     });
//     console.log("-- End of Chat --\n");
// }

// // Logged-in menu
// function loggedInMenu() {
//     while (true) {
//         console.log("\n-- Logged-In Menu --");
//         console.log("1. View Profile");
//         console.log("2. All Requests");
//         console.log("3. Make Request");
//         console.log("4. Chat with User");
//         console.log("5. Logout");

//         const choice = prompt("Choose an option: ");
//         switch (choice) {
//             case "1":
//                 viewProfile();
//                 break;
//             case "2":
//                 viewAllRequests();
//                 break;
//             case "3":
//                 makeRequest();
//                 break;
//             case "4":
//                 chatWithUser();
//                 break;
//             case "5":
//                 currentUser = null;
//                 console.log("Logged out successfully!\n");
//                 return;
//             default:
//                 console.log("Invalid choice. Try again.\n");
//         }
//     }
// }

// // Main menu
// function mainMenu() {
//     while (true) {
//         console.log("\n-- Blood Donation App --");
//         console.log("1. Register");
//         console.log("2. Login");
//         console.log("3. Exit");

//         const choice = prompt("Choose an option: ");
//         switch (choice) {
//             case "1":
//                 register();
//                 break;
//             case "2":
//                 login();
//                 break;
//             case "3":
//                 console.log("Exiting the app. Goodbye!");
//                 return;
//             default:
//                 console.log("Invalid choice. Try again.\n");
//         }
//     }
// }

// mainMenu();
