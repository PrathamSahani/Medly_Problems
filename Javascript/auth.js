const promptSync = require("prompt-sync"); // For user input in Node.js

// In-memory storage for users
const users = [];

// Function to validate email
function isValidEmail(email) {
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  return emailRegex.test(email);
}

// Function to validate password
function isValidPassword(password) {
  return password.length >= 6; // Password must be at least 6 characters
}

// Registration function
function register(prompt) {
  console.log("\n=== Registration ===");
  const username = prompt("Enter username: ");
  const email = prompt("Enter email: ");
  const password = prompt("Enter password (min 6 characters): ");

  if (!isValidEmail(email)) {
    console.log("Invalid email format. Please try again.");
    return;
  }

  if (!isValidPassword(password)) {
    console.log("Password must be at least 6 characters long. Please try again.");
    return;
  }

  // Check if the email is already registered
  const existingUser = users.find((user) => user.email === email);
  if (existingUser) {
    console.log("Email is already registered. Please use a different email.");
    return;
  }

  // Save the user
  users.push({ username, email, password });
  console.log("Registration successful! You can now log in.");
}

// Login function
function login(prompt) {
  console.log("\n=== Login ===");
  const email = prompt("Enter email: ");
  const password = prompt("Enter password: ");

  const user = users.find((user) => user.email === email && user.password === password);

  if (user) {
    console.log(`\nWelcome, ${user.username}!`);
    logout();
  } else {
    console.log("Invalid email or password. Please try again.");
  }
}

// Logout function
function logout() {
  console.log("\nYou have successfully logged out.");
}

// Main menu function
function mainMenu(prompt) {
  let exit = false;

  while (!exit) {
    console.log("\n=== Main Menu ===");
    console.log("1. Login");
    console.log("2. Register");
    console.log("3. Exit");

    const choice = prompt("Enter your choice: ");

    switch (choice) {
      case "1":
        login(prompt);
        break;
      case "2":
        register(prompt);
        break;
      case "3":
        console.log("Exiting the system. Goodbye!");
        exit = true;
        break;
      default:
        console.log("Invalid choice. Please try again.");
    }
  }
}

module.exports = {
  mainMenu,
  register,
  login,
  users,
  isValidEmail,
  isValidPassword,
};
