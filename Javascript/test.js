const assert = require("assert");
const { register, login, users } = require("./auth"); // Import functions and data from auth.js

// Mock prompt function to simulate user input
function mockPrompt(inputs) {
  let i = 0;
  return function () {
    return inputs[i++];
  };
}

// Test case 1: Successful registration and login
function testCase1() {
  const mockInput = mockPrompt(["testuser", "testuser@example.com", "password123", "testuser@example.com", "password123"]);
  console.log("Running Test Case 1...");
  
  // Simulate registration
  register(mockInput);
  
  // Assert that the user is registered
  assert.strictEqual(users.length, 1, "User should be registered.");
  assert.strictEqual(users[0].email, "testuser@example.com", "Email should match.");
  
  // Simulate login
  login(mockInput);
}

// Test case 2: Invalid email during registration
function testCase2() {
  const mockInput = mockPrompt(["testuser2", "invalid-email", "pass123", "testuser2@example.com", "password123"]);
  console.log("Running Test Case 2...");
  
  // Simulate registration
  register(mockInput);
  
  // Assert that the user is not registered due to invalid email
  assert.strictEqual(users.length, 1, "User should not be registered.");
}

// Run the test cases
testCase1();
testCase2();
