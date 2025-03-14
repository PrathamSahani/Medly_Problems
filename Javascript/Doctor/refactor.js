const prompt = require("prompt-sync")();

  
  class Validator {
    static isEmailValid(email) {
      const emailRegex = /^[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
      return emailRegex.test(email);
    }
    static isUsernameValid(username) {
      return username.length >= 3;
    }
    static isPasswordValid(password) {
      return password.length >= 6;
    }
    static isFieldEmpty(field) {
      return !field || field.trim() === "";
    }
    static isEmailExist(email, users, doctors) {
      return email in users || email in doctors;
    }
  }
  class User {
    constructor(email, username, password) {
      this.email = email;
      this.username = username;
      this.password = password;
      this.bookings = [];
    }
  }
  class Doctor {
    constructor(email, username, password, hospital, availability, specialization, fees) {
      this.email = email;
      this.username = username;
      this.password = password;
      this.hospital = hospital;
      this.availability = availability;
      this.specialization = specialization;
      this.fees = fees;
      this.isAvailable = true;
    }
  }
  class Booking {
    constructor(userEmail, day, healthIssue, doctor) {
      this.userEmail = userEmail;
      this.day = day;
      this.healthIssue = healthIssue;
      this.doctor = doctor;
      this.status = "Pending";
      this.feedback = "";
      this.chatMessages = [];
    }
  }
  class ChatManager {
    async handleChat(booking, role, prompt) {
      console.log("\nChat History:");
      booking.chatMessages.forEach((message) => {
        console.log(message);
      });
  
      while (true) {
        const message = prompt(`${role}: `);
        if (message.toLowerCase() === "exit") {
          break;
        }
        booking.chatMessages.push(`${role}: ${message}`);
      }
    }
  }
  class DoctorCartApp {
    constructor() {
      this.users = {};
      this.doctors = {};
      this.output = [];
    }
    async main() {
      while (true) {
        console.log("\nWelcome to DoctorCartApp");
        console.log("1. Login");
        console.log("2. Register");
        console.log("3. Exit");
        const choice = parseInt(await prompt("Enter your choice: "));
  
        switch (choice) {
          case 1:
            await this.login();
            break;
          case 2:
            await this.register();
            break;
          case 3: {
            console.log("Thank you for using DoctorCartApp!");
            rl.close();
            return;
          }
          default:
            console.log("Invalid choice. Please try again.");
        }
      }
    }
    async register() {
      console.log("\nAre you a:");
      console.log("1. User");
      console.log("2. Doctor");
      const role = parseInt(await prompt("Enter your choice: "));
  
      if (role === 1) {
        await this.registerUser();
      } else if (role === 2) {
        await this.registerDoctor();
      } else {
        console.log("Invalid choice.");
      }
    }
  
    async registerUser(prompt) {
      console.log("\nRegister as a User:");
      const email = await prompt("Enter Email: ");
      if (
        Validator.isFieldEmpty(email) ||
        !Validator.isEmailValid(email) ||
        Validator.isEmailExist(email, this.users, this.doctors)
      ) {
        this.output.push("Invalid or existing email.");
        console.log("Invalid or existing email.");
        return;
      }
      const username = await prompt("Enter Username: ");
      if (Validator.isFieldEmpty(username) || !Validator.isUsernameValid(username)) {
        this.output.push("Username must be at least 3 characters long.");
        console.log("Username must be at least 3 characters long.");
        return;
      }
      const password = await prompt("Enter Password: ");
      if (Validator.isFieldEmpty(password) || !Validator.isPasswordValid(password)) {
        this.output.push("Password must be at least 6 characters long.");
        console.log("Password must be at least 6 characters long.");
        return;
      }
      if (!this.users[email]) {
        this.users[email] = new User(email, username, password);
        console.log("User registered successfully!");
      } else {
        console.log("User with this email already exists.");
      }
    }
  
    async registerDoctor(prompt) {
      console.log("\nRegister as a Doctor:");
      const email = await prompt("Enter Email: ");
      if (
        Validator.isFieldEmpty(email) ||
        !Validator.isEmailValid(email) ||
        Validator.isEmailExist(email, this.users, this.doctors)
      ) {
        this.output.push("Invalid or existing email.");
        console.log("Invalid or existing email.");
        return;
      }
      const username = await prompt("Enter Username: ");
      if (Validator.isFieldEmpty(username) || !Validator.isUsernameValid(username)) {
        this.output.push("Username must be at least 3 characters long.");
        console.log("Username must be at least 3 characters long.");
        return;
      }
      const password = await prompt("Enter Password: ");
      if (Validator.isFieldEmpty(password) || !Validator.isPasswordValid(password)) {
        this.output.push("Password must be at least 6 characters long.");
        console.log("Password must be at least 6 characters long.");
        return;
      }
      const hospital = await prompt("Enter Hospital Name: ");
      const availability = await prompt("Enter Availability: ");
      const specialization = await prompt("Enter Specialization: ");
      if (
        Validator.isFieldEmpty(hospital) ||
        Validator.isFieldEmpty(availability) ||
        Validator.isFieldEmpty(specialization)
      ) {
        this.output.push("Input filled cannot be empty.");
        console.log("Input filled cannot be empty.");
        return;
      }
      const fees = parseFloat(await prompt("Enter Fees: "));
      if (isNaN(fees) || fees <= 0) {
        this.output.push("Invalid fees.");
        console.log("Invalid fees.");
        return;
      }
      if (!this.doctors[email]) {
        this.doctors[email] = new Doctor(email, username, password, hospital, availability, specialization, fees);
        console.log("Doctor registered successfully!");
      } else {
        console.log("Doctor with this email already exists.");
      }
    }
  
    async login(prompt) {
      console.log("\nAre you a:");
      console.log("1. User");
      console.log("2. Doctor");
      const role = parseInt(await prompt("Enter your choice: "));
  
      if (role === 1) {
        this.loginUser();
      } else if (role === 2) {
        this.loginDoctor();
      } else {
        console.log("Invalid choice.");
      }
    }
  
    async loginUser(prompt) {
      const email = await prompt("Enter Email: ");
      const password = await prompt("Enter Password: ");
      const user = this.users[email];
      if (user && user.password === password) {
        await this.userDashboard(user);
      } else {
        this.output.push("Invalid email or password.");
        console.log("Invalid email or password.");
      }
    }
  
    async loginDoctor(prompt) {
      const email = await prompt("Enter Email: ");
      const password = await prompt("Enter Password: ");
      const doctor = this.doctors[email];
      if (doctor && doctor.password === password) {
        await this.doctorDashboard(doctor);
      } else {
        this.output.push("Invalid email or password.");
        console.log("Invalid email or password.");
      }
    }
  
    async userDashboard() {
      while (true) {
        console.log("\nUser Dashboard");
        console.log("1. View Profile");
        console.log("2. Book Doctor");
        console.log("3. View History");
        console.log("4. Chat");
        console.log("5. Logout");
        const choice = parseInt(await prompt("Enter your choice: "));
  
        switch (choice) {
          case 1:
            await this.viewUserProfile(user, prompt);
            break;
          case 2:
            await this.bookDoctor(user);
            break;
          case 3:
            await this.viewHistory(user);
            break;
          case 4:
            await this.chatWithDoctor(user);
            break;
          case 5: {
            console.log("Logged out successfully!");
            return;
          }
          default:
            console.log("Invalid choice.");
        }
      }
    }
    async doctorDashboard(doctor) {
      while (true) {
        console.log("\nDoctor Dashboard");
        console.log("1. View Profile");
        console.log("2. User Bookings");
        console.log("3. Chat");
        console.log("4. Logout");
        const choice = parseInt(await prompt("Enter your choice: "));
  
        switch (choice) {
          case 1:
            await this.viewDoctorProfile(doctor);
            break;
          case 2:
            await this.manageBookings(doctor);
            break;
          case 3:
            await this.chatWithUser(doctor);
            break;
          case 4: {
            console.log("Logged out successfully!");
            return;
          }
          default:
            console.log("Invalid choice.");
        }
      }
    }
  
    async chatWithDoctor(user, prompt) {
      if (!user) {
        console.log("User not found.");
        return;
      }
      if (user.bookings.length === 0) {
        this.output.push("No bookings available to chat.");
        console.log("No bookings available to chat.");
        return;
      }
  
      console.log("\nYour Bookings:");
      user.bookings.forEach((booking, index) => {
        console.log(`${index + 1}. Doctor: ${booking.doctor.username}`);
      });
  
      const choice = parseInt(await prompt("Select a booking to chat: ")) - 1;
  
      if (choice >= 0 && choice < user.bookings.length) {
        const booking = user.bookings[choice];
        console.log(`Chatting with Doctor: ${booking.doctor.username}`);
        const chatManager = new ChatManager();
        await chatManager.handleChat(booking, "User", prompt);
      } else {
        console.log("Invalid choice.");
      }
    }
  
    async chatWithUser(doctor, prompt) {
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
  
      const choice = parseInt(await prompt("Select a booking to chat: ")) - 1;
  
      if (choice >= 0 && choice < doctorBookings.length) {
        const booking = doctorBookings[choice];
        console.log(`Chatting with User: ${booking.userEmail}`);
        const chatManager = new ChatManager();
        await chatManager.handleChat(booking, "Doctor", prompt);
      } else {
        console.log("Invalid choice.");
      }
    }
  
    async viewUserProfile(user, prompt) {
      if (!user) {
        console.log("User not found.");
        return;
      }
      console.log("\nUser Profile:");
      console.log(`Email: ${user.email}`);
      console.log(`Username: ${user.username}`);
      const edit = await prompt("Do you want to edit your profile? (yes/no): ");
  
      if (edit.toLowerCase() === "yes") {
        let newUsername = await prompt("Enter New Username: ");
        if (Validator.isFieldEmpty(newUsername) || !Validator.isUsernameValid(newUsername)) {
          this.output.push("Username must be at least 3 characters long.");
          console.log("Username must be at least 3 characters long.");
          return;
        }
  
        let newEmail = await prompt("Enter New Email: ");
        if (
          Validator.isFieldEmpty(newEmail) ||
          !Validator.isEmailValid(newEmail) ||
          Validator.isEmailExist(newEmail, this.users, this.doctors)
        ) {
          this.output.push("Invalid or existing email.");
          console.log("Invalid or existing email.");
          return;
        }
  
        // Remove old email entry and update
        delete this.users[user.email];
        user.username = newUsername;
        user.email = newEmail;
        this.users[newEmail] = user;
  
        console.log("Profile updated successfully!");
      }
    }
  
    async bookDoctor(user, prompt) {
      const day = await prompt("\nEnter Day: ");
      const healthIssue = await prompt("Enter Health Issue: ");
  
      const matchingDoctors = Object.values(this.doctors).filter(
        (doctor) =>
          doctor.availability.toLowerCase() === day.toLowerCase() && doctor.specialization.includes(healthIssue),
      );
  
      if (matchingDoctors.length === 0) {
        this.output.push("No doctors available matching your preferences.");
        console.log("No doctors available matching your preferences.");
        return;
      }
  
      console.log("\nMatching Doctors:");
      matchingDoctors.forEach((doctor, index) => {
        console.log(`${index + 1}. ${doctor.username} (Fees: ${doctor.fees})`);
      });
  
      const choice = parseInt(await prompt("Enter the number to view details: ")) - 1;
  
      if (choice >= 0 && choice < matchingDoctors.length) {
        const doctor = matchingDoctors[choice];
        console.log("\nDoctor Details:");
        console.log(`Name: ${doctor.username}`);
        console.log(`Email: ${doctor.email}`);
        console.log(`Hospital: ${doctor.hospital}`);
        console.log(`Availability: ${doctor.availability}`);
        console.log(`Specialization: ${doctor.specialization}`);
        console.log(`Fees: ${doctor.fees}`);
  
        const confirm = await prompt("Do you want to confirm booking? (yes/no): ");
        if (confirm.toLowerCase() === "yes") {
          const booking = new Booking(user.email, day, healthIssue, doctor);
          user.bookings.push(booking);
          this.output.push("Booking confirmed!");
          console.log("Booking confirmed!");
        }
      } else {
        console.log("Invalid choice.");
      }
    }
  
    async viewHistory(user, prompt) {
      if (!user) {
        console.log("User not found.");
        return;
      }
      if (user.bookings.length === 0) {
        console.log("No bookings found.");
        return;
      }
  
      console.log("\nBooking History:");
      user.bookings.forEach((booking, index) => {
        console.log(`${index + 1}. Doctor: ${booking.doctor.username} (Fees: ${booking.doctor.fees})`);
      });
  
      const choice = parseInt(await prompt("Enter the number to view details: ")) - 1;
  
      if (choice >= 0 && choice < user.bookings.length) {
        const booking = user.bookings[choice];
        console.log("\nBooking Details:");
        console.log(`Doctor: ${booking.doctor.username}`);
        console.log(`Day: ${booking.day}`);
        console.log(`Health Issue: ${booking.healthIssue}`);
        console.log(`Status: ${booking.status}`);
  
        if (booking.status.startsWith("Cancelled")) {
          this.output.push("This booking has been cancelled. No further actions available.");
          console.log("This booking has been cancelled. No further actions available.");
          return;
        }
  
        if (booking.status === "Completed") {
          console.log(`Feedback: ${booking.feedback}`);
          const feedbackOption = await prompt("Do you want to give feedback? (yes/no): ");
          if (feedbackOption === "yes") {
            booking.feedback = await prompt("Enter Feedback: ");
            this.output.push(booking.feedback);
            this.output.push("Feedback saved!");
            console.log("Feedback saved!");
          }
        } else {
          const cancelOption = await prompt("Do you want to cancel this booking? (yes/no): ");
          if (cancelOption.toLowerCase() === "yes") {
            const reason = await prompt("Enter reason for cancellation: ");
            booking.status = `Cancelled: ${reason}`;
            this.output.push(booking.status);
            this.output.push("Booking cancelled successfully.");
            console.log("Booking cancelled successfully.");
          }
        }
      } else {
        console.log("Invalid choice.");
      }
    }
    async viewDoctorProfile(doctor, prompt) {
      console.log("\nDoctor Profile:");
      console.log(`Username: ${doctor.username}`);
      console.log(`Email: ${doctor.email}`);
      console.log(`Hospital: ${doctor.hospital}`);
      console.log(`Availability: ${doctor.availability}`);
      console.log(`Specialization: ${doctor.specialization}`);
      console.log(`Fees: ${doctor.fees}`);
      const edit = await prompt("Do you want to edit your profile? (yes/no): ");
      if (edit.toLowerCase() === "yes") {
        doctor.email = await prompt("Enter New Email: ");
        if (
          Validator.isFieldEmpty(doctor.email) ||
          !Validator.isEmailValid(doctor.email) ||
          Validator.isEmailExist(doctor.email, this.users, this.doctors)
        ) {
          this.output.push("Invalid or existing email.");
          console.log("Invalid or existing email.");
          return;
        }
        doctor.availability = await prompt("Enter New Availability: ");
        doctor.specialization = await prompt("Enter New Specialization: ");
        if (Validator.isFieldEmpty(doctor.specialization) || Validator.isFieldEmpty(doctor.availability)) {
          this.output.push("Input filled cannot be empty.");
          console.log("Input filled cannot be empty.");
          return;
        }
        doctor.fees = parseFloat(await prompt("Enter New Fees: "));
        if (isNaN(doctor.fees) || doctor.fees <= 0) {
          this.output.push("Invalid fees.");
          console.log("Invalid fees.");
          return;
        }
        this.output.push("Profile updated successfully!");
        console.log("Profile updated successfully!");
      }
    }
    async manageBookings(doctor, prompt) {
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
  
      const choice = parseInt(await prompt("Enter the number to view details: ")) - 1;
  
      if (choice >= 0 && choice < doctorBookings.length) {
        const booking = doctorBookings[choice];
        console.log("\nBooking Details:");
        console.log(`User: ${booking.userEmail}`);
        console.log(`Day: ${booking.day}`);
        console.log(`Health Issue: ${booking.healthIssue}`);
        console.log(`Status: ${booking.status}`);
  
        if (booking.status.startsWith("Cancelled")) {
          this.output.push("This booking has been cancelled. No further actions available.");
          console.log("This booking has been cancelled. No further actions available.");
          return;
        }
        if (booking.status !== "Completed") {
          const update = await prompt("Do you want to mark this booking as completed? (yes/no): ");
          if (update.toLowerCase() === "yes") {
            booking.status = "Completed";
            this.output.push("Booking status updated to 'Completed'.");
            console.log("Booking status updated to 'Completed'.");
          } else {
            const comment = await prompt("Enter comment: ");
            booking.status = `Doctor's Note: ${comment}`;
            this.output.push(booking.status);
          }
        }
        if (booking.status === "Completed") {
          console.log(`User Feedback: ${booking.feedback}`);
        } else {
          const cancelOption = await prompt("Do you want to cancel this booking? (yes/no): ");
          if (cancelOption.toLowerCase() === "yes") {
            const reason = await prompt("Enter reason for cancellation: ");
            booking.status = `Cancelled: ${reason}`;
            this.output.push(booking.status);
            this.output.push("Booking cancelled successfully.");
            console.log("Booking cancelled successfully.");
          }
        }
      } else {
        console.log("Invalid choice.");
      }
    }
  }
module.exports = { DoctorCartApp, ChatManager, Booking, Validator, User, Doctor };
  // const app = new DoctorCartApp();
  // app.main();
  

// class Validator {
//     static isEmailValid(email) {
//         const emailRegex = /^[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
//         return emailRegex.test(email);
//     }
//     static isUsernameValid(username) {
//         return username.length >= 3; 
//     }
//     static isPasswordValid(password) {
//         return password.length >= 6; 
//     }
//     static isFieldEmpty(field) {
//         return !field || field.trim() === '';
//     }
//     static isEmailExist(email, users, doctors) {
//         return email in users || email in doctors;
//     }
// }
// class User {
//     constructor(email, username, password) {
//         this.email = email;
//         this.username = username;
//         this.password = password;
//         this.bookings = [];
//     }
// }
// class Doctor {
//     constructor(email, username, password, hospital, availability, specialization, fees) {
//         this.email = email;
//         this.username = username;
//         this.password = password;
//         this.hospital = hospital;
//         this.availability = availability;
//         this.specialization = specialization;
//         this.fees = fees;
//         this.isAvailable = true;
//     }
// }
// class Booking {
//     constructor(userEmail, day, healthIssue, doctor) {
//         this.userEmail = userEmail;
//         this.day = day;
//         this.healthIssue = healthIssue;
//         this.doctor = doctor;
//         this.status = "Pending";
//         this.feedback = "";
//         this.chatMessages = [];
//     }
// }
// class ChatManager {
//     handleChat(booking, role, prompt) {
//         console.log("\nChat History:");
//         booking.chatMessages.forEach(message => {
//             console.log(message);
//         });

//         while (true) {
//             const message = prompt(`${role}: `);
//             if (message.toLowerCase() === "exit") {break};
//             booking.chatMessages.push(`${role}: ${message}`);
//         }
//     }
// }
// class DoctorCartApp {
//     constructor() {
//         this.users = {};
//         this.doctors = {};
//         this.output = [];
//     }
//     main() {
//         while (true) {
//             console.log("\nWelcome to DoctorCartApp");
//             console.log("1. Login");
//             console.log("2. Register");
//             console.log("3. Exit");
//             const choice = parseInt(prompt("Enter your choice: "));

//             switch (choice) {
//                 case 1: this.login(); break;
//                 case 2: this.register(); break;
//                 case 3: {
//                     console.log("Thank you for using DoctorCartApp!");
//                     return;
//                 }
//                 default: console.log("Invalid choice. Please try again.");
//             }
//         }
//     }
//     register() {
//         console.log("\nAre you a:");
//         console.log("1. User");
//         console.log("2. Doctor");
//         const role = parseInt(prompt("Enter your choice: "));

//         if (role === 1) {
//             this.registerUser();
//         } else if (role === 2) {
//             this.registerDoctor();
//         } else {
//             console.log("Invalid choice.");
//         }
//     }

//     registerUser(prompt) {
//         console.log("\nRegister as a User:");
//         const email = prompt("Enter Email: ");
//         if (Validator.isFieldEmpty(email) || !Validator.isEmailValid(email) || Validator.isEmailExist(email, this.users, this.doctors)) {
//             this.output.push("Invalid or existing email.");
//             console.log("Invalid or existing email.");
//             return;
//         }
//         const username = prompt("Enter Username: ");
//         if (Validator.isFieldEmpty(username) || !Validator.isUsernameValid(username)) {
//             this.output.push("Username must be at least 3 characters long.");
//             console.log("Username must be at least 3 characters long.");
//             return;
//         }
//         const password = prompt("Enter Password: ");
//         if (Validator.isFieldEmpty(password) || !Validator.isPasswordValid(password)) {
//             this.output.push("Password must be at least 6 characters long.");
//             console.log("Password must be at least 6 characters long.");
//             return;
//         }
//         if (!this.users[email]) {
//             this.users[email] = new User(email, username, password);
//             console.log("User registered successfully!");
//         } else {
//             console.log("User with this email already exists.");
//         }
//     }

//     registerDoctor(prompt) {
//         console.log("\nRegister as a Doctor:");
//         const email = prompt("Enter Email: ");
//         if (Validator.isFieldEmpty(email) || !Validator.isEmailValid(email) || Validator.isEmailExist(email, this.users, this.doctors)) {
//             this.output.push("Invalid or existing email.");
//             console.log("Invalid or existing email.");
//             return;
//         }
//         const username = prompt("Enter Username: ");
//         if (Validator.isFieldEmpty(username) || !Validator.isUsernameValid(username)) {
//             this.output.push("Username must be at least 3 characters long.");
//             console.log("Username must be at least 3 characters long.");
//             return;
//         }
//         const password = prompt("Enter Password: ");
//         if (Validator.isFieldEmpty(password) || !Validator.isPasswordValid(password)) {
//             this.output.push("Password must be at least 6 characters long.");
//             console.log("Password must be at least 6 characters long.");
//             return;
//         }
//         const hospital = prompt("Enter Hospital Name: ");
//         const availability = prompt("Enter Availability: ");
//         const specialization = prompt("Enter Specialization: ");
//         if (Validator.isFieldEmpty(hospital) || Validator.isFieldEmpty(availability) || Validator.isFieldEmpty(specialization)) {
//             this.output.push("Input filled cannot be empty.");
//             console.log("Input filled cannot be empty.");
//             return;
//         }
//         const fees = parseFloat(prompt("Enter Fees: "));
//         if (isNaN(fees) || fees <= 0) {
//             this.output.push("Invalid fees.");
//             console.log("Invalid fees.");
//             return;
//         }
//         if (!this.doctors[email]) {
//             this.doctors[email] = new Doctor(email, username, password, hospital, availability, specialization, fees);
//             console.log("Doctor registered successfully!");
//         } else {
//             console.log("Doctor with this email already exists.");
//         }
//     }

//     login(prompt) {
//         console.log("\nAre you a:");
//         console.log("1. User");
//         console.log("2. Doctor");
//         const role = parseInt(prompt("Enter your choice: "));

//         if (role === 1) {
//             this.loginUser();
//         } else if (role === 2) {
//             this.loginDoctor();
//         } else {
//             console.log("Invalid choice.");
//         }
//     }

//     loginUser(prompt) {
//         const email = prompt("Enter Email: ");
//         const password = prompt("Enter Password: ");
//         const user = this.users[email];
//         if (user && user.password === password) {
//             this.userDashboard(user);
//         } else {
//             this.output.push("Invalid email or password.");
//             console.log("Invalid email or password.");
//         }
//     }

//     loginDoctor(prompt) {
//         const email = prompt("Enter Email: ");
//         const password = prompt("Enter Password: ");
//         const doctor = this.doctors[email];
//         if (doctor && doctor.password === password) {
//             this.doctorDashboard(doctor);
//         } else {
//             this.output.push("Invalid email or password.");
//             console.log("Invalid email or password.");
//         }
//     }

//     userDashboard() {
//         while (true) {
//             console.log("\nUser Dashboard");
//             console.log("1. View Profile");
//             console.log("2. Book Doctor");
//             console.log("3. View History");
//             console.log("4. Chat");
//             console.log("5. Logout");
//             const choice = parseInt(prompt("Enter your choice: "));

//             switch (choice) {
//                 case 1: this.viewUserProfile(user, prompt); break;
//                 case 2: this.bookDoctor(user); break;
//                 case 3: this.viewHistory(user); break;
//                 case 4: this.chatWithDoctor(user); break;
//                 case 5: {
//                     console.log("Logged out successfully!");
//                     return;
//                 }
//                 default: console.log("Invalid choice.");
//             }
//         }
//     }
//     doctorDashboard(doctor) {
//         while (true) {
//             console.log("\nDoctor Dashboard");
//             console.log("1. View Profile");
//             console.log("2. User Bookings");
//             console.log("3. Chat");
//             console.log("4. Logout");
//             const choice = parseInt(prompt("Enter your choice: "));

//             switch (choice) {
//                 case 1: this.viewDoctorProfile(doctor); break;
//                 case 2: this.manageBookings(doctor); break;
//                 case 3: this.chatWithUser(doctor); break;
//                 case 4: {
//                     console.log("Logged out successfully!");
//                     return;
//                 }
//                 default: console.log("Invalid choice.");
//             }
//         }
//     }

//     chatWithDoctor(user, prompt) {
//         if (user.bookings.length === 0) {
//             this.output.push("No bookings available to chat.");
//             console.log("No bookings available to chat.");
//             return;
//         }

//         console.log("\nYour Bookings:");
//         user.bookings.forEach((booking, index) => {
//             console.log(`${index + 1}. Doctor: ${booking.doctor.username}`);
//         });

//         const choice = parseInt(prompt("Select a booking to chat: ")) - 1;

//         if (choice >= 0 && choice < user.bookings.length) {
//             const booking = user.bookings[choice];
//             console.log(`Chatting with Doctor: ${booking.doctor.username}`);
//             const chatManager = new ChatManager();
//             chatManager.handleChat(booking, "User", prompt);
//         } else {
//             console.log("Invalid choice.");
//         }
//     }

//     chatWithUser(doctor, prompt) {
//         const doctorBookings = [];
//         for (const user of Object.values(this.users)) {
//             for (const booking of user.bookings) {
//                 if (booking.doctor === doctor) {
//                     doctorBookings.push(booking);
//                 }
//             }
//         }

//         if (doctorBookings.length === 0) {
//             console.log("No bookings available to chat.");
//             return;
//         }

//         console.log("\nBookings:");
//         doctorBookings.forEach((booking, index) => {
//             console.log(`${index + 1}. User: ${booking.userEmail}`);
//         });

//         const choice = parseInt(prompt("Select a booking to chat: ")) - 1;

//         if (choice >= 0 && choice < doctorBookings.length) {
//             const booking = doctorBookings[choice];
//             console.log(`Chatting with User: ${booking.userEmail}`);
//             const chatManager = new ChatManager();
//             chatManager.handleChat(booking, "Doctor", prompt);
//         } else {
//             console.log("Invalid choice.");
//         }
//     }

//     viewUserProfile(user, prompt) {
//         if (!user) {
//             console.log("User not found.");
//             return;
//         }
//         console.log("\nUser Profile:");
//         console.log(`Email: ${user.email}`);
//         console.log(`Username: ${user.username}`);
//         const edit = prompt("Do you want to edit your profile? (yes/no): ");
    
//         if (edit.toLowerCase() === "yes") {
//             let newUsername = prompt("Enter New Username: ");
//             if (Validator.isFieldEmpty(newUsername) || !Validator.isUsernameValid(newUsername)) {
//                 this.output.push("Username must be at least 3 characters long.");
//                 console.log("Username must be at least 3 characters long.");
//                 return;
//             }
    
//             let newEmail = prompt("Enter New Email: ");
//             if (Validator.isFieldEmpty(newEmail) || !Validator.isEmailValid(newEmail) || Validator.isEmailExist(newEmail, this.users, this.doctors)) {
//                 this.output.push("Invalid or existing email.");
//                 console.log("Invalid or existing email.");
//                 return;
//             }
    
//             // Remove old email entry and update
//             delete this.users[user.email];
//             user.username = newUsername;
//             user.email = newEmail;
//             this.users[newEmail] = user;
    
//             console.log("Profile updated successfully!");
//         }
//     }
    
//     bookDoctor(user, prompt) {
//         const day = prompt("\nEnter Day: ");
//         const healthIssue = prompt("Enter Health Issue: ");

//         const matchingDoctors = Object.values(this.doctors).filter(doctor => 
//             doctor.availability.toLowerCase() === day.toLowerCase() && doctor.specialization.includes(healthIssue)
//         );

//         if (matchingDoctors.length === 0) {
//             this.output.push("No doctors available matching your preferences.");
//             console.log("No doctors available matching your preferences.");
//             return;
//         }

//         console.log("\nMatching Doctors:");
//         matchingDoctors.forEach((doctor, index) => {
//             console.log(`${index + 1}. ${doctor.username} (Fees: ${doctor.fees})`);
//         });

//         const choice = parseInt(prompt("Enter the number to view details: ")) - 1;

//         if (choice >= 0 && choice < matchingDoctors.length) {
//             const doctor = matchingDoctors[choice];
//             console.log("\nDoctor Details:");
//             console.log(`Name: ${doctor.username}`);
//             console.log(`Email: ${doctor.email}`);
//             console.log(`Hospital: ${doctor.hospital}`);
//             console.log(`Availability: ${doctor.availability}`);
//             console.log(`Specialization: ${doctor.specialization}`);
//             console.log(`Fees: ${doctor.fees}`);

//             const confirm = prompt("Do you want to confirm booking? (yes/no): ");
//             if (confirm.toLowerCase() === "yes") {
//                 const booking = new Booking(user.email, day, healthIssue, doctor);
//                 user.bookings.push(booking);
//                 this.output.push("Booking confirmed!");
//                 console.log("Booking confirmed!");
//             }
//         } else {
//             console.log("Invalid choice.");
//         }
//     }

//     viewHistory(user, prompt) {
//         if (user.bookings.length === 0) {
//             console.log("No bookings found.");
//             return;
//         }

//         console.log("\nBooking History:");
//         user.bookings.forEach((booking, index) => {
//             console.log(`${index + 1}. Doctor: ${booking.doctor.username} (Fees: ${booking.doctor.fees})`);
//         });

//         const choice = parseInt(prompt("Enter the number to view details: ")) - 1;

//         if (choice >= 0 && choice < user.bookings.length) {
//             const booking = user.bookings[choice];
//             console.log("\nBooking Details:");
//             console.log(`Doctor: ${booking.doctor.username}`);
//             console.log(`Day: ${booking.day}`);
//             console.log(`Health Issue: ${booking.healthIssue}`);
//             console.log(`Status: ${booking.status}`);

//             if (booking.status.startsWith("Cancelled")) {
//                 this.output.push("This booking has been cancelled. No further actions available.");
//                 console.log("This booking has been cancelled. No further actions available.");
//                 return;
//             }
    
//             if (booking.status === "Completed") {
//                 console.log(`Feedback: ${booking.feedback}`);
//                 const feedbackOption = prompt("Do you want to give feedback? (yes/no): ");
//                 if (feedbackOption === "yes") {
//                     booking.feedback = prompt("Enter Feedback: ");
//                     this.output.push(booking.feedback);
//                     this.output.push("Feedback saved!");
//                     console.log("Feedback saved!");
//                 }
//             } else {
//                 const cancelOption = prompt("Do you want to cancel this booking? (yes/no): ");
//                 if (cancelOption.toLowerCase() === "yes") {
//                     const reason = prompt("Enter reason for cancellation: ");
//                     booking.status = `Cancelled: ${reason}`;
//                     this.output.push(booking.status);
//                     this.output.push("Booking cancelled successfully.");
//                     console.log("Booking cancelled successfully.");
//                 }
//             }
//         } else {
//             console.log("Invalid choice.");
//         }
//     }
//     viewDoctorProfile(doctor, prompt) {
//         console.log("\nDoctor Profile:");
//         console.log(`Username: ${doctor.username}`);
//         console.log(`Email: ${doctor.email}`);
//         console.log(`Hospital: ${doctor.hospital}`);
//         console.log(`Availability: ${doctor.availability}`);
//         console.log(`Specialization: ${doctor.specialization}`);
//         console.log(`Fees: ${doctor.fees}`);
//         const edit = prompt("Do you want to edit your profile? (yes/no): ");
//         if (edit.toLowerCase() === "yes") {
//             doctor.email = prompt("Enter New Email: ");
//             if (Validator.isFieldEmpty(doctor.email) || !Validator.isEmailValid(doctor.email) || Validator.isEmailExist(doctor.email, this.users, this.doctors) ) {
//                 this.output.push("Invalid or existing email.");
//                 console.log("Invalid or existing email.");
//                 return;
//             }
//             doctor.availability = prompt("Enter New Availability: ");
//             doctor.specialization = prompt("Enter New Specialization: ");
//             if (Validator.isFieldEmpty(doctor.specialization) || Validator.isFieldEmpty(doctor.availability)) {
//                 this.output.push("Input filled cannot be empty.");
//                 console.log("Input filled cannot be empty.");
//                 return;
//             }
//             doctor.fees = parseFloat(prompt("Enter New Fees: "));
//             if (isNaN(doctor.fees) || doctor.fees <= 0) {
//                 this.output.push("Invalid fees.");
//                 console.log("Invalid fees.");
//                 return;
//             }    
//             this.output.push("Profile updated successfully!");
//             console.log("Profile updated successfully!");
//         }
//     }
//     manageBookings(doctor, prompt) {
//         const doctorBookings = [];
//         for (const user of Object.values(this.users)) {
//             for (const booking of user.bookings) {
//                 if (booking.doctor === doctor) {
//                     doctorBookings.push(booking);
//                 }
//             }
//         }
//         if (doctorBookings.length === 0) {
//             console.log("No bookings found.");
//             return;
//         }
//         console.log("\nUser Bookings:");
//         doctorBookings.forEach((booking, index) => {
//             console.log(`${index + 1}. User: ${booking.userEmail}`);
//         });

//         const choice = parseInt(prompt("Enter the number to view details: ")) - 1;

//         if (choice >= 0 && choice < doctorBookings.length) {
//             const booking = doctorBookings[choice];
//             console.log("\nBooking Details:");
//             console.log(`User: ${booking.userEmail}`);
//             console.log(`Day: ${booking.day}`);
//             console.log(`Health Issue: ${booking.healthIssue}`);
//             console.log(`Status: ${booking.status}`);

//             if (booking.status.startsWith("Cancelled")) {
//                 this.output.push("This booking has been cancelled. No further actions available.");
//                 console.log("This booking has been cancelled. No further actions available.");
//                 return;
//             }
//             if (booking.status !== "Completed") {
//                 const update = prompt("Do you want to mark this booking as completed? (yes/no): ");
//                 if (update.toLowerCase() === "yes") {
//                     booking.status = "Completed";
//                     this.output.push("Booking status updated to 'Completed'.");
//                     console.log("Booking status updated to 'Completed'.");
//                 } else {
//                     const comment = prompt("Enter comment: ");
//                     booking.status = `Doctor's Note: ${comment}`;
//                     this.output.push(booking.status);
//                 }
//             }
//             if (booking.status === "Completed") {
//                 console.log(`User Feedback: ${booking.feedback}`);
//             } else {
//                 const cancelOption = prompt("Do you want to cancel this booking? (yes/no): ");
//                 if (cancelOption.toLowerCase() === "yes") {
//                     const reason = prompt("Enter reason for cancellation: ");
//                     booking.status = `Cancelled: ${reason}`;
//                     this.output.push(booking.status);
//                     this.output.push("Booking cancelled successfully.");
//                     console.log("Booking cancelled successfully.");
//                 }
//             }
//         } else {
//             console.log("Invalid choice.");
//         }
//     }
// }
// module.exports = { DoctorCartApp, ChatManager, Booking, Validator, User, Doctor }
// // const app = new DoctorCartApp();
// // app.main();
