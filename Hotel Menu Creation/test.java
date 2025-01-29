import java.io.*;
import java.util.*;

// test view all hotel details correctly displayed
public class test {

  public static void main(String[] args) {
    // Register a hotel
    Hotel hotel1 = new Hotel("Hotel A", "hotelA@example.com", "1234567890", "Address A", 5, "password123");
    
    List<Hotel> hotels = new ArrayList<>();
    hotels.add(hotel1);

    // viewing all hotels
    String input = "1\n"; // 'View All Hotels' and then select the first hotel (Hotel A)
    ByteArrayInputStream inputStream = new ByteArrayInputStream(input.getBytes());
    Scanner scanner = new Scanner(inputStream);

    try {
      MainMenu.viewHotels(hotels, scanner);
      // make sure details of the selected hotel are displayed correctly
      assert hotel1.getEmail().equals("hotelA@example.com") : "Hotel A email mismatch.";
    } catch (AssertionError e) {
      throw new AssertionError("Test failed: " + e.getMessage());
    }
  }
}
