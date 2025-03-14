const prompt = require("prompt-sync")();

class User {
   // Implement User class 
}

class Poll {
   // Implement Poll Method
}

class PollApp {
    users = new Map();
    userPolls = new Map();
    loggedInUser = null;
    output = []; // Store output messages


    static main() {
        while (true) {
            console.log("\n1. Register\n2. Login\n3. Exit");
            const choice = parseInt(prompt("Choose Option : "));

            if (choice === 1) this.register();
            else if (choice === 2) this.login();
            else break;
        }
    }

    register(prompt) {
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

        if (this.isEmailTaken(email)) {
            console.log("Email is already registered!");
            return;
        }
        const password = prompt("Enter password: ");
        if (password.length < 6) {
            console.log("Password should be at least 6 characters long!");
            return;
        }

       

        this.users.set(username, new User(username, email, password));
        console.log("Registration successful!");
    }

    // Implement isValidEmail 
  
    // Implement isEmailTaken 
    login(prompt) {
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

    viewProfile(prompt) {
       // Implement viewProfile Method
    }

    createPoll(prompt) {
       // Implement createPoll Method
    }

    viewYourPolls(prompt) {
       // Implement viewYourPolls Method    
    }

     viewAllPolls(prompt) {
        // Implement viewAllPolls Method
    }

    deletePoll(prompt) {
       // Implement deletePoll Method
    }
}

module.exports = { PollApp, Poll, User}
