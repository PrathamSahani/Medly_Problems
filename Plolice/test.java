import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class test {

  public static void main(String[] args) {
    UserManager userManager = new UserManager();

    // Capture System.out output
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintStream printStream = new PrintStream(outputStream);
    System.setOut(printStream);

    // Simulate input using ByteArrayInputStream
    ByteArrayInputStream inputStream = new ByteArrayInputStream(new byte[0]);
    System.setIn(inputStream);

    // Test: Empty full name
    userManager.registerUser("", "1234567890", "test@example.com", "male", "123456789012", 25, "password123");
    assert outputStream
      .toString()
      .contains("Full Name cannot be empty!") : "Error: Missing message for empty full name.";
    outputStream.reset();

    // Test: Invalid phone number
    userManager.registerUser("John Doe", "12345", "test@example.com", "male", "123456789012", 25, "password123");
    assert outputStream
      .toString()
      .contains("Phone number must be 10 digits long!") : "Error: Missing message for invalid phone number.";
    outputStream.reset();

    // Test: Invalid email format
    userManager.registerUser("John Doe", "1234567890", "invalid-email", "male", "123456789012", 25, "password123");
    assert outputStream.toString().contains("Invalid email format!") : "Error: Missing message for invalid email.";
    outputStream.reset();

    // Test: Empty gender
    userManager.registerUser("John Doe", "1234567890", "test@example.com", "", "123456789012", 25, "password123");
    assert outputStream.toString().contains("Gender cannot be empty!") : "Error: Missing message for empty gender.";
    outputStream.reset();

    // Test: Invalid Aadhaar number
    userManager.registerUser("John Doe", "1234567890", "test@example.com", "male", "1234", 25, "password123");
    assert outputStream
      .toString()
      .contains("Aadhaar number must be exactly 12 digits long!") : "Error: Missing message for invalid Aadhaar.";
    outputStream.reset();

    // Test: Invalid age
    userManager.registerUser("John Doe", "1234567890", "test@example.com", "male", "123456789012", -1, "password123");
    assert outputStream
      .toString()
      .contains("Age must be a positive number!") : "Error: Missing message for invalid age.";
    outputStream.reset();

    // Test: Short password
    userManager.registerUser("John Doe", "1234567890", "test@example.com", "male", "123456789012", 25, "pass");
    assert outputStream
      .toString()
      .contains("Password must be at least 8 characters long!") : "Error: Missing message for short password.";
    outputStream.reset();

    // Test: Valid registration
    userManager.registerUser(
      "Jane Smith",
      "9876543210",
      "jane@example.com",
      "female",
      "987654321098",
      30,
      "securePass123"
    );
    assert outputStream
      .toString()
      .contains("Registration Successful!") : "Error: Missing success message for valid registration.";
    outputStream.reset();

    System.out.println("Succes");
    // printStream.close();
    // outputStream.close();
  }
}
