const prompt = require("prompt-sync")();

class User {
    constructor(username, email, password) {
        this.username = username;
        this.email = email;
        this.passwordHash = this.simpleHash(password);
        this.sessionStartTime = Date.now();
    }

    simpleHash(password) {
        let hash = 0;
        for (let i = 0; i < password.length; i++) {
            const char = password.charCodeAt(i);
            hash = (hash << 5) - hash + char; // Simple hash calculation
            hash = hash & hash; // Convert to 32bit integer
        }
        return hash.toString();
    }

    isSessionExpired() {
        return (Date.now() - this.sessionStartTime) > (30 * 60 * 1000);
    }
}

class Poll {
    constructor(question, options, createdBy, duration, isPrivate, allowedUsers) {
        this.question = question;
        this.options = options;
        this.votes = new Array(options.length).fill(0);
        this.votedUsers = new Set();
        this.comments = new Map();
        this.createdBy = createdBy;
        this.isPrivate = isPrivate;
        this.allowedUsers = allowedUsers || new Set();
        this.expiryTime = (duration > 0) ? Date.now() + (duration * 1000) : -1;
    }

    isExpired() {
        return this.expiryTime > 0 && Date.now() > this.expiryTime;
    }

    displayResults() {
        console.log("\nPoll Results for: " + this.question);
        const totalVotes = this.votes.reduce((a, b) => a + b, 0);
        this.options.forEach((option, i) => {
            const percentage = totalVotes === 0 ? 0 : (this.votes[i] * 100) / totalVotes;
            process.stdout.write(`${option}: ${this.votes[i]} votes (${percentage}%) `);
            console.log('#'.repeat(percentage / 2)); // Scale bar to 50 characters max
        });

        // Display comments
        if (this.comments.size > 0) {
            console.log("\nComments:");
            this.comments.forEach((comment, user) => console.log(user + ": " + comment));
        } else {
            console.log("\nNo comments yet.");
        }
    }

    editPoll() {
        if (this.isExpired()) {
            console.log("Poll has expired, cannot edit.");
            return;
        }

        const question = prompt("Enter new poll question: ");
        this.question = question;

        const optionCount = parseInt(prompt("Enter number of options: "));
        const newOptions = [];
        for (let i = 0; i < optionCount; i++) {
            const option = prompt("Enter option " + (i + 1) + ": ");
            newOptions.push(option);
        }

        this.options = newOptions;
        this.votes = new Array(this.options.length).fill(0);
        console.log("Poll updated successfully!");
    }
}

class PollApp {
    static users = new Map();
    static userPolls = new Map();
    static loggedInUser = null;

    static main() {
        while (true) {
            console.log("\n1. Register\n2. Login\n3. Exit");
            const choice = parseInt(prompt("Choose Option : "));

            if (choice === 1) this.register();
            else if (choice === 2) this.login();
            else break;
        }
    }

   static register() {
        const username = prompt("Enter username: ");
        if (!username) {
            console.log("Username cannot be empty!");
            return;
        }

        const email = prompt("Enter email: ");
        if (!this.isValidEmail(email)) {
            console.log("Invalid email format!");
            return;
        }

        const password = prompt("Enter password: ");
        if (password.length < 6) {
            console.log("Password should be at least 6 characters long!");
            return;
        }

        if (Array.from(this.users.values()).some(u => u.email === email)) {
            console.log("Email already exists!");
            return;
        }
        this.users.set(username, new User(username, email, password));
        console.log("Registration successful!");
    }

    static isValidEmail(email) {
        const regex = /^[A-Za-z0-9+_.-]+@(.+)$/;
        return regex.test(email);
    }
    static isEmailTaken(email) {
        for (let user of this.users.values()) {
            if (user.email === email) {
                return true;
            }
        }
        return false;
    }

    static login() {
        const username = prompt("Enter username: ");
        const password = prompt("Enter password: ");

        const user = this.users.get(username);
        if (user && user.passwordHash === user.simpleHash(password)) {
            if (user.isSessionExpired()) {
                console.log("Session expired. Please log in again.");
                this.users.delete(username);
                return;
            }
            this.loggedInUser = user;
            this.loggedInUser.sessionStartTime = Date.now();
            console.log("Login successful!");
            this.mainMenu();
        } else {
            console.log("Invalid credentials!");
        }
    }

    static mainMenu() {
        while (this.loggedInUser) {
            console.log("\n1. View Profile\n2. Create Poll\n3. View All Polls\n4. View Your Polls\n5. Edit Poll\n6. Delete Poll\n7. Logout");
            const choice = parseInt(prompt("Choose: "));

            switch (choice) {
                case 1: this.viewProfile(); break;
                case 2: this.createPoll(); break;
                case 3: this.viewAllPolls(); break;
                case 4: this.viewYourPolls(); break;
                case 5: this.editPoll(); break;
                case 6: this.deletePoll(); break;
                case 7: {
                    this.loggedInUser = null;
                    console.log("Logged out!");
                    return;
                }
                default: console.log("Invalid choice!");
            }
        }
    }

    static editPoll() {
        const polls = this.userPolls.get(this.loggedInUser.username);
        if (!polls || polls.length === 0) {
            console.log("No polls created by you!");
            return;
        }

        polls.forEach((poll, i) => {
            console.log((i + 1) + ". " + poll.question);
        });

        const choice = parseInt(prompt("Choose a poll to edit: "));
        if (choice < 1 || choice > polls.length) {
            console.log("Invalid choice!");
            return;
        }

        const selectedPoll = polls[choice - 1];
        selectedPoll.editPoll();
    }

    static viewProfile() {
        console.log("Username: " + this.loggedInUser.username);
        console.log("Email: " + this.loggedInUser.email);
        const choice = prompt("Do you want to edit your profile? (yes/no): ");

        if (choice.toLowerCase() === "yes") {
            const newEmail = prompt("Enter new email: ");
            if (!this.isValidEmail(newEmail)) {
                console.log("Invalid email format!");
                return;
            }
            if (this.isEmailTaken(email)) {
                console.log("Email is already registered!");
                return;
            }
            const newPassword = prompt("Enter new password: ");
            if (newPassword.length < 6) {
                console.log("Password should be at least 6 characters long!");
                return;
            }

            this.loggedInUser.email = newEmail;
            this.loggedInUser.passwordHash = this.loggedInUser.simpleHash(newPassword);  // FIXED LINE
            console.log("Profile updated!");
        } else {
            const deleteChoice = prompt("Do you want to delete your profile? (yes/no): ");
            if (deleteChoice.toLowerCase() === "yes") {
                this.users.delete(this.loggedInUser.username);
                this.userPolls.delete(this.loggedInUser.username);
                this.loggedInUser = null;
                console.log("Profile deleted!");
                return;
            }
        }
    }

    static createPoll() {
        const question = prompt("Enter poll question: ");

        if (!question) {
            // this.output.push("question cannot be empty!");
            console.log("question cannot be empty!");
            return;
        }
        const duration = parseInt(prompt("Enter duration in seconds (or 0 for no expiry): "));
    
        let optionCount = parseInt(prompt("Enter number of options: "));
        while (isNaN(optionCount)  || optionCount <= 0) {
            // this.output.push("The number of options must be greater than zero.");
            console.log("The number of options must be greater than zero.");
            optionCount = parseInt(prompt("Enter number of options: "));
        }
        const options = [];
        for (let i = 0; i < optionCount; i++) {
            const option = prompt("Enter option " + (i + 1) + ": ");
            if (!option) {
                // this.output.push("option cannot be empty!");
                console.log("option cannot be empty!");
                return;
            }
            options.push(option);
        }
    
        const isPrivate = prompt("Do you want to make this poll private? (yes/no): ").toLowerCase() === "yes";
    
        let allowedUsers = new Set();
        if (isPrivate) {
            const userCount = parseInt(prompt("Enter the number of users you want to allow: "));
            for (let i = 0; i < userCount; i++) {
                const enteredUsername = prompt("Enter username for user " + (i + 1) + ": ");
                if (!this.users.has(enteredUsername)) {
                    console.log("User not registered. Please enter a valid username.");
                    i--; // Ask again for a valid user
                } else {
                    allowedUsers.add(enteredUsername);
                }
            }
        }
    
        const confirm = prompt("Confirm poll creation? (yes/no): ");
        if (confirm.toLowerCase() === "yes") {
            if (!this.userPolls.has(this.loggedInUser.username)) {
                this.userPolls.set(this.loggedInUser.username, []);
            }
            this.userPolls.get(this.loggedInUser.username).push(new Poll(question, options, this.loggedInUser.username, duration, isPrivate, allowedUsers));
            console.log("Poll created successfully!");
        }
    }

    static viewYourPolls() {
        const polls = this.userPolls.get(this.loggedInUser.username);
        if (!polls || polls.length === 0) {
            console.log("No polls created by you!");
            return;
        }

        polls.forEach((poll, i) => {
            console.log((i + 1) + ". " + poll.question);
        });

        const choice = parseInt(prompt("Choose a poll to view votes: "));
        if (choice < 1 || choice > polls.length) {
            console.log("Invalid choice!");
            return;
        }

        const selectedPoll = polls[choice - 1];
        selectedPoll.displayResults();
    }

    static viewAllPolls() {
        const allPolls = [];
        this.userPolls.forEach(polls => allPolls.push(...polls));
    
        if (allPolls.length === 0) {
            console.log("No polls available!");
            return;
        }
    
        allPolls.forEach((poll, i) => {
            console.log((i + 1) + ". " + poll.question);
        });
    
        const choice = parseInt(prompt("Choose a poll to vote: "));
    
        if (choice < 1 || choice > allPolls.length) {
            console.log("Invalid choice!");
            return;
        }
    
        const selectedPoll = allPolls[choice - 1];
        if (selectedPoll.isExpired()) {
            console.log("This poll has expired!");
            return;
        }
    
        if (selectedPoll.isPrivate && !selectedPoll.allowedUsers.has(this.loggedInUser.username)) {
            console.log("You are not allowed to vote on this private poll!");
            return;
        }
    
        if (selectedPoll.votedUsers.has(this.loggedInUser.username) || selectedPoll.votedUsers.has("anonymous")) {
            console.log("You have already voted!");
            return;
        }
    
        const isAnonymous = prompt("Do you want to vote anonymously? (yes/no): ").toLowerCase() === "yes";
    
        selectedPoll.options.forEach((option, i) => {
            console.log((i + 1) + ". " + option);
        });
    
        const voteChoice = parseInt(prompt("Choose an option: "));
    
        if (voteChoice < 1 || voteChoice > selectedPoll.options.length) {
            console.log("Invalid option!");
            return;
        }
    
        selectedPoll.votes[voteChoice - 1]++;
        const voter = isAnonymous ? "anonymous" : this.loggedInUser.username;
        selectedPoll.votedUsers.add(voter);
        console.log("Vote recorded!");
    
        const commentChoice = prompt("Do you want to make a comment? (yes/no): ");
        if (commentChoice.toLowerCase() === "yes") {
            const comment = prompt("Enter your comment: ");
            selectedPoll.comments.set(voter, comment);
            console.log("Comment saved!");
        }
    }

    static deletePoll() {
        const polls = this.userPolls.get(this.loggedInUser.username);
        if (!polls || polls.length === 0) {
            console.log("No polls created by you!");
            return;
        }
    
        polls.forEach((poll, i) => {
            console.log((i + 1) + ". " + poll.question);
        });
    
        const choice = parseInt(prompt("Choose a poll to delete: "));
    
        if (choice < 1 || choice > polls.length) {
            console.log("Invalid choice!");
            return;
        }
    
        const confirmation = prompt("Are you sure you want to delete this poll? (yes/no): ");
        if (confirmation.toLowerCase() === "yes") {
            polls.splice(choice - 1, 1);
            console.log("Poll deleted!");
        } else {
            console.log("Poll deletion cancelled.");
        }
    }
}

// Start the application
PollApp.main();

// module.exports = { PollApp, Poll, User}
