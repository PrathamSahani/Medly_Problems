// import java.util.*;

class DoctorCartApp {
    static users = {};
    static doctors = {};

    main() {
        while (true) {
            console.log("\nWelcome to DoctorCartApp");
            console.log("1. Login");
            console.log("2. Register");
            console.log("3. Exit");
            const choice = parseInt(prompt("Enter your choice: "));

            switch (choice) {
                case 1: this.login(); break;
                case 2: this.register(); break;
                case 3: {
                    console.log("Thank you for using DoctorCartApp!");
                    return;
                }
                default: console.log("Invalid choice. Please try again.");
            }
        }
    }

    register(prompt) {
        console.log("\nAre you a:");
        console.log("1. User");
        console.log("2. Doctor");
        const role = parseInt(prompt("Enter your choice: "));

        if (role === 1) {
            this.registerUser();
        } else if (role === 2) {
            this.registerDoctor();
        } else {
            console.log("Invalid choice.");
        }
    }

    static registerUser() {
        console.log("\nRegister as a User:");
        const email = prompt("Enter Email: ");
        const username = prompt("Enter Username: ");
        const password = prompt("Enter Password: ");

        if (!this.users[email]) {
            this.users[email] = { email, username, password, bookings: [] };
            console.log("User registered successfully!");
        } else {
            console.log("User with this email already exists.");
        }
    }

    static registerDoctor() {
        console.log("\nRegister as a Doctor:");
        const email = prompt("Enter Email: ");
        const username = prompt("Enter Username: ");
        const password = prompt("Enter Password: ");
        const hospital = prompt("Enter Hospital Name: ");
        const availability = prompt("Enter Availability: ");
        const specialization = prompt("Enter Specialization: ");
        const fees = parseFloat(prompt("Enter Fees: "));

        if (!this.doctors[email]) {
            this.doctors[email] = { email, username, password, hospital, availability, specialization, fees, isAvailable: true };
            console.log("Doctor registered successfully!");
        } else {
            console.log("Doctor with this email already exists.");
        }
    }

    static login() {
        console.log("\nAre you a:");
        console.log("1. User");
        console.log("2. Doctor");
        const role = parseInt(prompt("Enter your choice: "));

        if (role === 1) {
            this.loginUser();
        } else if (role === 2) {
            this.loginDoctor();
        } else {
            console.log("Invalid choice.");
        }
    }

    static loginUser() {
        const email = prompt("\nEnter Email: ");
        const password = prompt("Enter Password: ");

        const user = this.users[email];
        if (user && user.password === password) {
            this.userDashboard(user);
        } else {
            console.log("Invalid email or password.");
        }
    }

    static loginDoctor() {
        const email = prompt("\nEnter Email: ");
        const password = prompt("Enter Password: ");
        const doctor = this.doctors[email];
        if (doctor && doctor.password === password) {
            this.doctorDashboard(doctor);
        } else {
            console.log("Invalid email or password.");
        }
    }

    static userDashboard(user) {
        while (true) {
            console.log("\nUser Dashboard");
            console.log("1. View Profile");
            console.log("2. Book Doctor");
            console.log("3. View History");
            console.log("4. Chat");
            console.log("5. Logout");
            const choice = parseInt(prompt("Enter your choice: "));

            switch (choice) {
                case 1: this.viewUserProfile(user); break;
                case 2: this.bookDoctor(user); break;
                case 3: this.viewHistory(user); break;
                case 4: this.chatWithDoctor(user); break;
                case 5: {
                    console.log("Logged out successfully!");
                    return;
                }
                default: console.log("Invalid choice.");
            }
        }
    }

    static doctorDashboard(doctor) {
        while (true) {
            console.log("\nDoctor Dashboard");
            console.log("1. View Profile");
            console.log("2. User Bookings");
            console.log("3. Chat");
            console.log("4. Logout");
            const choice = parseInt(prompt("Enter your choice: "));

            switch (choice) {
                case 1: this.viewDoctorProfile(doctor); break;
                case 2: this.manageBookings(doctor); break;
                case 3: this.chatWithUser(doctor); break;
                case 4: {
                    console.log("Logged out successfully!");
                    return;
                }
                default: console.log("Invalid choice.");
            }
        }
    }

    static chatWithDoctor(user) {
        if (user.bookings.length === 0) {
            console.log("No bookings available to chat.");
            return;
        }

        console.log("\nYour Bookings:");
        user.bookings.forEach((booking, index) => {
            console.log(`${index + 1}. Doctor: ${booking.doctor.username}`);
        });

        const choice = parseInt(prompt("Select a booking to chat: ")) - 1;

        if (choice >= 0 && choice < user.bookings.length) {
            const booking = user.bookings[choice];
            console.log(`Chatting with Doctor: ${booking.doctor.username}`);
            this.handleChat(booking, "User");
        } else {
            console.log("Invalid choice.");
        }
    }

    static chatWithUser(doctor) {
        const doctorBookings = [];
        for (const user of Object.values(this.users)) {
            for (const booking of user.bookings) {
                if (booking.doctor === doctor) {
                    doctorBookings.push(booking);
                }
            }
        }

        if (doctorBookings.length === 0) {
            console.log("No bookings available to chat.");
            return;
        }

        console.log("\nBookings:");
        doctorBookings.forEach((booking, index) => {
            console.log(`${index + 1}. User: ${booking.userEmail}`);
        });

        const choice = parseInt(prompt("Select a booking to chat: ")) - 1;

        if (choice >= 0 && choice < doctorBookings.length) {
            const booking = doctorBookings[choice];
            console.log(`Chatting with User: ${booking.userEmail}`);
            this.handleChat(booking, "Doctor");
        } else {
            console.log("Invalid choice.");
        }
    }

    static handleChat(booking, role) {
        console.log("\nChat History:");
        booking.chatMessages.forEach(message => {
            console.log(message);
        });

        while (true) {
            const message = prompt(`${role}: `);
            if (message.toLowerCase() === "exit") break;
            booking.chatMessages.push(`${role}: ${message}`);
        }
    }

    static viewUserProfile(user) {
        console.log("\nUser Profile:");
        console.log(`Email: ${user.email}`);
        console.log(`Username: ${user.username}`);
        const edit = prompt("Do you want to edit your profile? (yes/no): ");

        if (edit.toLowerCase() === "yes") {
            user.username = prompt("Enter New Username: ");
            user.email = prompt("Enter New Email: ");
            console.log("Profile updated successfully!");
        }
    }

    static bookDoctor(user) {
        const day = prompt("\nEnter Day: ");
        const healthIssue = prompt("Enter Health Issue: ");

        const matchingDoctors = Object.values(this.doctors).filter(doctor => 
            doctor.availability.toLowerCase() === day.toLowerCase() && doctor.specialization.includes(healthIssue)
        );

        if (matchingDoctors.length === 0) {
            console.log("No doctors available matching your preferences.");
            return;
        }

        console.log("\nMatching Doctors:");
        matchingDoctors.forEach((doctor, index) => {
            console.log(`${index + 1}. ${doctor.username} (Fees: ${doctor.fees})`);
        });

        const choice = parseInt(prompt("Enter the number to view details: ")) - 1;

        if (choice >= 0 && choice < matchingDoctors.length) {
            const doctor = matchingDoctors[choice];
            console.log("\nDoctor Details:");
            console.log(`Name: ${doctor.username}`);
            console.log(`Email: ${doctor.email}`);
            console.log(`Hospital: ${doctor.hospital}`);
            console.log(`Availability: ${doctor.availability}`);
            console.log(`Specialization: ${doctor.specialization}`);
            console.log(`Fees: ${doctor.fees}`);

            const confirm = prompt("Do you want to confirm booking? (yes/no): ");
            if (confirm.toLowerCase() === "yes") {
                const booking = { userEmail: user.email, day, healthIssue, doctor, status: "Pending", feedback: "", chatMessages: [] };
                user.bookings.push(booking);
                console.log("Booking confirmed!");
            }
        } else {
            console.log("Invalid choice.");
        }
    }

    static viewHistory(user) {
        if (user.bookings.length === 0) {
            console.log("No bookings found.");
            return;
        }

        console.log("\nBooking History:");
        user.bookings.forEach((booking, index) => {
            console.log(`${index + 1}. Doctor: ${booking.doctor.username} (Fees: ${booking.doctor.fees})`);
        });

        const choice = parseInt(prompt("Enter the number to view details: ")) - 1;

        if (choice >= 0 && choice < user.bookings.length) {
            const booking = user.bookings[choice];
            console.log("\nBooking Details:");
            console.log(`Doctor: ${booking.doctor.username}`);
            console.log(`Day: ${booking.day}`);
            console.log(`Health Issue: ${booking.healthIssue}`);
            console.log(`Status: ${booking.status}`);
            if (booking.status === "Completed") {
                console.log(`Feedback: ${booking.feedback}`);
                const feedbackOption = prompt("Do you want to give feedback? (yes/no): ");
                if (feedbackOption.toLowerCase() === "yes") {
                    booking.feedback = prompt("Enter Feedback: ");
                    console.log("Feedback saved!");
                }
            }
        } else {
            console.log("Invalid choice.");
        }
    }

    static viewDoctorProfile(doctor) {
        console.log("\nDoctor Profile:");
        console.log(`Username: ${doctor.username}`);
        console.log(`Email: ${doctor.email}`);
        console.log(`Hospital: ${doctor.hospital}`);
        console.log(`Availability: ${doctor.availability}`);
        console.log(`Specialization: ${doctor.specialization}`);
        console.log(`Fees: ${doctor.fees}`);

        const edit = prompt("Do you want to edit your profile? (yes/no): ");
        if (edit.toLowerCase() === "yes") {
            doctor.availability = prompt("Enter New Availability: ");
            doctor.specialization = prompt("Enter New Specialization: ");
            doctor.fees = parseFloat(prompt("Enter New Fees: "));
            console.log("Profile updated successfully!");
        }
    }

    static manageBookings(doctor) {
        const doctorBookings = [];
        for (const user of Object.values(this.users)) {
            for (const booking of user.bookings) {
                if (booking.doctor === doctor) {
                    doctorBookings.push(booking);
                }
            }
        }

        if (doctorBookings.length === 0) {
            console.log("No bookings found.");
            return;
        }

        console.log("\nUser Bookings:");
        doctorBookings.forEach((booking, index) => {
            console.log(`${index + 1}. User: ${booking.userEmail}`);
        });

        const choice = parseInt(prompt("Enter the number to view details: ")) - 1;

        if (choice >= 0 && choice < doctorBookings.length) {
            const booking = doctorBookings[choice];
            console.log("\nBooking Details:");
            console.log(`User: ${booking.userEmail}`);
            console.log(`Day: ${booking.day}`);
            console.log(`Health Issue: ${booking.healthIssue}`);
            console.log(`Status: ${booking.status}`);

            if (booking.status !== "Completed") {
                const update = prompt("Do you want to mark this booking as completed? (yes/no): ");
                if (update.toLowerCase() === "yes") {
                    booking.status = "Completed";
                    console.log("Booking status updated to 'Completed'.");
                } else {
                    const comment = prompt("Enter comment: ");
                    booking.status = `Doctor's Note: ${comment}`;
                }
            }
            if (booking.status === "Completed") {
                console.log(`User Feedback: ${booking.feedback}`);
            }
        } else {
            console.log("Invalid choice.");
        }
    }
}

// To run the application
DoctorCartApp.main();
