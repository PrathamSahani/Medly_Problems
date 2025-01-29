import java.util.*;

public class OLXApplication {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Map<String, Seller> sellers = new HashMap<>();
        List<Item> items = new ArrayList<>();
        MenuHandler menuHandler = new MenuHandler(scanner, sellers, items);
        menuHandler.showMainMenu();
    }
}

class MenuHandler {
    public Scanner scanner;
    public Map<String, Seller> sellers;
    public List<Item> items;

    public MenuHandler(Scanner scanner, Map<String, Seller> sellers, List<Item> items) {
        this.scanner = scanner;
        this.sellers = sellers;
        this.items = items;
    }

    public void showMainMenu() {
        while (true) {
            System.out.println("\n1. Register as Seller");
            System.out.println("2. Login as Seller");
            System.out.println("3. All Items");
            System.out.println("4. Exit");
            System.out.print("Select an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1 -> registerSeller();
                case 2 -> loginSeller();
                case 3 -> viewAllItems();
                case 4 -> {
                    System.out.println("Exiting... Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid option. Try again.");
            }
        }
    }

    public void registerSeller() {
        System.out.print("Enter Username: ");
        String username = scanner.nextLine().trim().toLowerCase();
        if (!UserInputValidator.isValidUsername(username) || sellers.containsKey(username)) {
            System.out.println(Constants.INVALID_USERNAME);
            return;
        }

        System.out.print("Enter Email: ");
        String email = scanner.nextLine().trim();
        if (!UserInputValidator.isValidEmail(email) || sellers.values().stream().anyMatch(s -> s.email.equalsIgnoreCase(email))) {
            System.out.println(Constants.INVALID_EMAIL);
            return;
        }

        System.out.print("Enter Password: ");
        String password = scanner.nextLine().trim();
        if (!UserInputValidator.isValidPassword(password)) {
            System.out.println(Constants.INVALID_PASSWORD);
            return;
        }

        sellers.put(username, new Seller(username, email, password));
        System.out.println("Registration successful!");
    }


    public void loginSeller() {
        System.out.print("Enter Username: ");
        String username = scanner.nextLine().trim().toLowerCase();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        Seller seller = sellers.get(username);
        if (seller != null && seller.password.equals(password)) {
            System.out.println("Login successful!");
            SellerDashboardHandler sellerDashboardHandler = new SellerDashboardHandler(scanner, seller, items);
            sellerDashboardHandler.showDashboard();
        } else {
            System.out.println("Invalid username or password.");
        }
    }

    public void viewAllItems() {
        ItemManager.displayItems(items, scanner);
    }
}

class SellerDashboardHandler {
    public Scanner scanner;
    public Seller seller;
    public List<Item> items;

    public SellerDashboardHandler(Scanner scanner, Seller seller, List<Item> items) {
        this.scanner = scanner;
        this.seller = seller;
        this.items = items;
    }

    public void showDashboard() {
        while (true) {
            System.out.println("\n--- Dashboard ---");
            System.out.println("1. Add Item");
            System.out.println("2. Delete Item");
            System.out.println("3. Mark Item as Sold");
            System.out.println("4. Logout");
            System.out.print("Select an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1 -> ItemManager.addItem(scanner, seller, items);
                case 2 -> ItemManager.deleteItem(scanner, seller, items);
                case 3 -> ItemManager.markItemSold(scanner, seller);
                case 4 -> {
                    System.out.println("Logged out successfully!");
                    return;
                }
                default -> System.out.println("Invalid option. Try again.");
            }
        }
    }
}

class ItemManager {
    public static void displayItems(List<Item> items, Scanner scanner) {
        System.out.println("--- All Items ---");
        
        for (int i = 0; i < items.size(); i++) {
            Item item = items.get(i);
                System.out.println((i + 1) + ". " + item.name + " (Price: " + (item.price + item.shippingCost) + ")");
        }

        System.out.print("Enter item number to view details or 0 to exit: ");
        int index = scanner.nextInt() - 1;
        scanner.nextLine();

        if (index == -1) return;

        if (index < 0 || index >= items.size()) {
            System.out.println("Invalid selection.");
            return;
        }

        Item item = items.get(index);
        if (item.isSold) {
            System.out.println("This item is sold out.");
            return;
        }

        System.out.println("--- Item Details ---");
        System.out.println("Name: " + item.name);
        System.out.println("Description: " + item.description);
        System.out.println("Price: " + item.price);
        System.out.println("Shipping Cost: " + item.shippingCost);
        System.out.println("Seller: " + item.sellerUsername);

        System.out.print("Do you want to buy this item? (yes/no): ");
        String buy = scanner.nextLine();
        if (buy.equalsIgnoreCase("yes")) {
            System.out.print("Enter Your Name: ");
            String buyerName = scanner.nextLine().trim();
            System.out.print("Enter Your Email: ");
            String buyerEmail = scanner.nextLine().trim();
            if (!buyerEmail.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                System.out.println("Invalid email format.");
                return;
            }
            System.out.print("Enter Your Phone Number: ");
            String buyerPhone = scanner.nextLine().trim();
            if (!buyerPhone.matches("^\\d{10}$")) {
                System.out.println("Phone number must be 10 digits.");
                return;
            }
            System.out.print("Enter Your Address: ");
            String buyerAddress = scanner.nextLine().trim();
            System.out.println("\nYou have entered the following details:");
            System.out.println("Name: " + buyerName);
            System.out.println("Email: " + buyerEmail);
            System.out.println("Phone: " + buyerPhone);
            System.out.println("Address: " + buyerAddress);
            System.out.print("Are you sure you want to submit these details? Once submitted, they cannot be edited or deleted. (yes/no): ");
            String confirmation = scanner.nextLine().trim();
    
            if (confirmation.equalsIgnoreCase("yes")) {
                item.markSold(buyerName, buyerEmail, buyerPhone, buyerAddress);
                System.out.println("Item purchased successfully!");
            } else {
                System.out.println("Purchase canceled.");
            }
        }
    }

    public static void addItem(Scanner scanner, Seller seller, List<Item> items) {
        System.out.print("Enter Item Name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty() || seller.items.stream().anyMatch(item -> item.name.equalsIgnoreCase(name))) {
            System.out.println(Constants.INVALID_ITEM_NAME);
            return;
        }

        System.out.print("How old is the item (in months)? ");
        int age = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Enter Item Description: ");
        String description = scanner.nextLine().trim();
        if (description.isEmpty()) {
            System.out.println(Constants.INVALID_DESCRIPTION);
            return;
        }

        System.out.print("Enter Item Price: ");
        double price = scanner.nextDouble();
        scanner.nextLine();

        if (price < 0) {
            System.out.println(Constants.INVALID_PRICE);
            return;
        }

        System.out.print("Is shipping free? (yes/no): ");
        String shipping = scanner.nextLine().trim();
        double shippingCost = 0;

        if (shipping.equalsIgnoreCase("no")) {
            System.out.print("Enter Shipping Cost: ");
            shippingCost = scanner.nextDouble();
            scanner.nextLine();
            if (shippingCost < 0) {
                System.out.println(Constants.INVALID_SHIPPING_COST);
                return;
            }
        }

        System.out.print("Are you sure you want to add this item? This action cannot be undone. (yes/no): ");
        String confirmation = scanner.nextLine().trim();
        if (!confirmation.equalsIgnoreCase("yes")) {
            System.out.println("Item addition canceled.");
            return;
        }

        Item item = new Item(name, age, description, price, shippingCost, seller.username);
        items.add(item);
        seller.items.add(item);
        System.out.println("Item added successfully!");
    }

    public static void deleteItem(Scanner scanner, Seller seller, List<Item> items) {
        System.out.println("Your Items:");
        for (int i = 0; i < seller.items.size(); i++) {
            System.out.println((i + 1) + ". " + seller.items.get(i).name);
        }
        System.out.print("Select an item to delete: ");
        int index = scanner.nextInt() - 1;
        scanner.nextLine();

        if (index < 0 || index >= seller.items.size()) {
            System.out.println("Invalid selection.");
            return;
        }

        Item item = seller.items.get(index);
        if (item.isSold) {
            System.out.println("Cannot delete a sold item.");
            return;
        }

        System.out.print("Are you sure you want to delete this item? This action cannot be undone. (yes/no): ");
        String confirmation = scanner.nextLine().trim();
        if (!confirmation.equalsIgnoreCase("yes")) {
            System.out.println("Item deletion canceled.");
            return;
        }

        seller.items.remove(index);
        items.remove(item);
        System.out.println("Item deleted successfully!");
    }

    public static void markItemSold(Scanner scanner, Seller seller) {
        System.out.println("Your Items:");
        for (int i = 0; i < seller.items.size(); i++) {
            System.out.println((i + 1) + ". " + seller.items.get(i).name);
        }
        System.out.print("Select an item to mark as sold: ");
        int index = scanner.nextInt() - 1;
        scanner.nextLine();

        if (index < 0 || index >= seller.items.size()) {
            System.out.println("Invalid selection.");
            return;
        }

        Item item = seller.items.get(index);

        if (item.isSold) {
            System.out.println("This item is already sold.");
            System.out.println("Buyer Name: " + item.buyerName);
            System.out.println("Buyer Email: " + item.buyerEmail);
            System.out.println("Buyer Phone: " + item.buyerPhone);
            System.out.println("Buyer Address: " + item.buyerAddress); 
            return;
        }

        System.out.print("Enter Buyer's Name: ");
        String buyerName = scanner.nextLine().trim();
        System.out.print("Enter Buyer's Email: ");
        String buyerEmail = scanner.nextLine().trim();
        if (!UserInputValidator.isValidEmail(buyerEmail)) {
            System.out.println(Constants.INVALID_EMAIL);
            return;
        }
        System.out.print("Enter Buyer's Phone Number: ");
        String buyerPhone = scanner.nextLine().trim();
        if (!UserInputValidator.isValidPhoneNumber(buyerPhone)) {
            System.out.println(Constants.INVALID_PHONE);
            return;
        }
        System.out.print("Enter Buyer's Address: ");
        String buyerAddress = scanner.nextLine().trim();
        item.markSold(buyerName, buyerEmail, buyerPhone, buyerAddress);        
        System.out.println("Item marked as sold successfully!");
    }
}

class UserInputValidator {
    public static boolean isValidUsername(String username) {
        return username.length() >= 3;
    }

    public static boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    public static boolean isValidPassword(String password) {
        return password.length() >= 8;
    }

    public static boolean isValidPhoneNumber(String phone) {
        return phone.matches("^\\d{10}$");
    }
}

class Constants {
    public static final String INVALID_USERNAME = "Invalid or duplicate username. Must be at least 3 characters and unique.";
    public static final String INVALID_EMAIL = "Invalid or duplicate email.";
    public static final String INVALID_PASSWORD = "Password must be at least 8 characters.";
    public static final String INVALID_ITEM_NAME = "Invalid or duplicate item name.";
    public static final String INVALID_DESCRIPTION = "Description cannot be empty.";
    public static final String INVALID_PRICE = "Price cannot be negative.";
    public static final String INVALID_SHIPPING_COST = "Shipping cost cannot be negative.";
    public static final String INVALID_PHONE = "Phone number must be 10 digits.";
}

class Seller {
    String username, email, password;
    List<Item> items = new ArrayList<>();

    Seller(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
    }
}

class Item {
    String name, description, sellerUsername;
    double price, shippingCost;
    boolean isSold = false;
    String buyerName, buyerEmail, buyerPhone, buyerAddress;

    Item(String name, int age, String description, double price, double shippingCost, String sellerUsername) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.shippingCost = shippingCost;
        this.sellerUsername = sellerUsername;
    }

    void markSold(String buyerName, String buyerEmail, String buyerPhone, String buyerAddress) {
        this.isSold = true;
        this.buyerName = buyerName;
        this.buyerEmail = buyerEmail;
        this.buyerPhone = buyerPhone;
        this.buyerAddress = buyerAddress;
    }
}
