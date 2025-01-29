import java.io.*;
import java.util.*;


// Duplicate username/ email registration 
public class test{
    public static void main(String args[]){
      
        Map<String, Seller> sellers = new HashMap<>();
        List<Item> items = new ArrayList<>();
        String input = "1\nyes\nUser\nuser@example.com\n1234567890\n\nyes\n";
        ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(input.getBytes());
        System.setIn(byteArrayInputStream);

        sellers.put("john", new Seller("john", "john@example.com", "password123"));
        Item item = new Item("Laptop", 24, "Brand new laptop", 500.0, 0.0, "john");
        items.add(item);

        try {
            ItemManager.displayItems(items, new Scanner(System.in));
            assert false : "Expected error: Address cannot be empty.";
        } catch (Exception e) {
            assert e.getMessage().contains("Address cannot be empty.") : "Unexpected error message: " + e.getMessage();
        }

        // Map<String, Seller> sellers = new HashMap<>();
        // List<Item> items = new ArrayList<>();

        // String input = "jo\njohn@example.com\npassword123\n";
        // ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(input.getBytes());
        // System.setIn(byteArrayInputStream);

        // MenuHandler menuHandler = new MenuHandler(new Scanner(System.in), sellers, items);
        // try {
        //     menuHandler.registerSeller();
        //     assert false : "Expected error: " + Constants.INVALID_USERNAME;
        // } catch (AssertionError e) {
        //     assert e.getMessage().contains(Constants.INVALID_USERNAME) : "Unexpected error message: " + e.getMessage();
        // }
    }
}



// Map<String, Seller> sellers = new HashMap<>();
// List<Item> items = new ArrayList<>();
// String input = "jo\njohn@example.com\npassword123\n";
// ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(input.getBytes());
// System.setIn(byteArrayInputStream);

// MenuHandler menuHandler = new MenuHandler(new Scanner(System.in), sellers, items);
// try {
//     menuHandler.registerSeller();
//     assert false : "Expected error: Invalid or duplicate username.";
// } catch (Exception e) {
//     assert e.getMessage().contains(Constants.INVALID_USERNAME) : "Unexpected error message: " + e.getMessage();
// }


// Map<String, Seller> sellers = new HashMap<>();
// List<Item> items = new ArrayList<>();

// String input = "john\njohn@example.com\npassword123\n";
// ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(input.getBytes());
// System.setIn(byteArrayInputStream);

// MenuHandler menuHandler = new MenuHandler(new Scanner(System.in), sellers, items);
// try {
//     menuHandler.registerSeller();
//     assert true;  // Registration should be successful
// } catch (Exception e) {
//     assert false : "Error during registration: " + e.getMessage();
// }