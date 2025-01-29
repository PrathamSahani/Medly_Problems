import java.io.*;
import java.util.*;

public class test {

  public static void main(String[] args) {
   
    // Test: Username validation
    ByteArrayInputStream input = new ByteArrayInputStream("Jo\ninvalid-email\nshort\n".getBytes());
    System.setIn(input);
    String expectedError = "Username must be at least 3 characters long.";

    // Capture the output of RecipeApp.register()
    ByteArrayOutputStream output = new ByteArrayOutputStream();
    PrintStream originalOut = System.out;
    System.setOut(new PrintStream(output));
    
    // Run the actual registration method
    RecipeApp.register();
    
    // Assert if the output contains the expected error message
    assert output.toString().contains(expectedError) : "Expected error message not shown for invalid username";
    
    System.setOut(originalOut);  // Reset output stream

    // Test: Email validation
    input = new ByteArrayInputStream("John\ninvalid-email\nvalidpassword\n3\n".getBytes());
    System.setIn(input);
    expectedError = "Invalid email format.";

    // Capture the output
    output = new ByteArrayOutputStream();
    System.setOut(new PrintStream(output));
    
    // Run the actual registration method
    RecipeApp.register();
    
    // Assert if the output contains the expected error message
    assert output.toString().contains(expectedError) : "Expected error message not shown for invalid email";
    
    System.setOut(originalOut);  // Reset output stream

    // Test: Password validation
    input = new ByteArrayInputStream("John\ntest@example.com\nshort\n".getBytes());
    System.setIn(input);
    expectedError = "Password must be at least 6 characters long.";

    // Capture the output
    output = new ByteArrayOutputStream();
    System.setOut(new PrintStream(output));
    
    // Run the actual registration method
    RecipeApp.register();
    
    // Assert if the output contains the expected error message
    assert output.toString().contains(expectedError) : "Expected error message not shown for short password";
    
    System.setOut(originalOut);  // Reset output stream
  }
}
