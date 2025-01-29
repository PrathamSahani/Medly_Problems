import java.util.*;
import java.util.regex.*;

class Hotel {
    String name;
    String email;
    String phone;
    String address;
    int stars;
    String password;
    Map<String, List<String>> menu;

    Hotel(String name, String email, String phone, String address, int stars, String password) {
        this.name = name;
        this.email = email.toLowerCase(); // Ensure consistent email casing
        this.phone = phone;
        this.address = address;
        this.stars = stars;
        this.password = password;
        this.menu = new LinkedHashMap<>();
    }

    void addMenu(String category, List<String> dishes) {
        menu.put(category, dishes);
    }

    void displayDetails() {
        System.out.println("=================================");
        System.out.println("       Hotel Information         ");
        System.out.println("=================================");
        System.out.printf("Hotel Name : %s%n", name);
        System.out.printf("Address    : %s%n", address);
        System.out.printf("Stars      : %d%n", stars);
        System.out.printf("Contact    : %s%n", phone);
        System.out.println("=================================");
    }

    void displayMenu() {
        if (menu.isEmpty()) {
            System.out.println("No menu available.");
        } else {
            System.out.println("=================================");
            System.out.println("            Menu                 ");
            System.out.println("=================================");
            for (Map.Entry<String, List<String>> entry : menu.entrySet()) {
                System.out.printf("Category: %s%n", entry.getKey());
                System.out.println("---------------------------------");
                for (String dish : entry.getValue()) {
                    System.out.printf("- %s%n", dish);
                }
                System.out.println("---------------------------------");
            }
            System.out.println("=================================");
        }
    }
}

public class HotelMenuApp {
    static Scanner scanner = new Scanner(System.in);
    static List<Hotel> hotels = new ArrayList<>();
    static Hotel loggedInHotel = null;

    public static void main(String[] args) {
        while (true) {
            System.out.println("\nWelcome to Hotel Menu Creation App");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. View All Hotels");
            System.out.print("Choose an option: ");
            
            int choice = getIntInput();
            
            switch (choice) {
                case 1:
                    login();
                    break;
                case 2:
                    register();
                    break;
                case 3:
                    viewHotels();
                    break;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    static void login() {
        System.out.print("Enter email: ");
        String email = scanner.nextLine().toLowerCase();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        for (Hotel hotel : hotels) {
            if (hotel.email.equals(email) && hotel.password.equals(password)) {
                loggedInHotel = hotel;
                System.out.println("Login successful!\n");
                manageHotelMenu();
                return;
            }
        }
        System.out.println("Invalid credentials.");
    }

    static void register() {
        System.out.print("Enter hotel name: ");
        String name = scanner.nextLine();
        System.out.print("Enter email: ");
        String email = scanner.nextLine().toLowerCase();
        if (emailExists(email)) {
            System.out.println("Email already registered.");
            return;
        }

        System.out.print("Enter phone number: ");
        String phone = scanner.nextLine();
        if (!isValidPhoneNumber(phone)) {
            System.out.println("Invalid phone number.");
            return;
        }

        System.out.print("Enter address: ");
        String address = scanner.nextLine();

        System.out.print("Enter stars (1-5): ");
        int stars = getIntInput();
        if (stars < 1 || stars > 5) {
            System.out.println("Stars must be between 1 and 5.");
            return;
        }

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        hotels.add(new Hotel(name, email, phone, address, stars, password));
        System.out.println("Registration successful!");
    }

    static void viewHotels() {
        if (hotels.isEmpty()) {
            System.out.println("No hotels available.");
            return;
        }

        System.out.println("\nHotels:");
        for (int i = 0; i < hotels.size(); i++) {
            System.out.println((i + 1) + ". " + hotels.get(i).name);
        }

        System.out.print("Enter the hotel number to view details: ");
        int hotelIndex = getIntInput() - 1;

        if (hotelIndex >= 0 && hotelIndex < hotels.size()) {
            Hotel selectedHotel = hotels.get(hotelIndex);
            selectedHotel.displayDetails();
            selectedHotel.displayMenu();
            System.out.println("\nDo you want to order? Call us on: " + selectedHotel.phone);
        } else {
            System.out.println("Invalid hotel number.");
        }
    }

    static void manageHotelMenu() {
        if (loggedInHotel == null) {
            System.out.println("No hotel logged in.");
            return;
        }

        while (true) {
            System.out.println("\nManage Menu");
            System.out.println("1. Create Menu");
            System.out.println("2. Edit Menu");
            System.out.println("3. Delete Menu");
            System.out.println("4. Logout");
            System.out.print("Choose an option: ");
            
            int choice = getIntInput();
            
            switch (choice) {
                case 1:
                    createMenu();
                    break;
                case 2:
                    editMenu();
                    break;
                case 3:
                    deleteMenu();
                    break;
                case 4:
                    loggedInHotel = null;
                    System.out.println("Logged out.");
                    return;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    static void createMenu() {
        while (true) {
            System.out.print("Enter category: ");
            String category = scanner.nextLine();
            if (loggedInHotel.menu.containsKey(category)) {
                System.out.println("Category already exists.");
                continue;
            }

            System.out.print("Enter dishes with price (e.g., Dish1(100), Dish2(200)): ");
            String dishesInput = scanner.nextLine();
            if (!isValidDishInput(dishesInput)) {
                System.out.println("Invalid dish format.");
                continue;
            }

            List<String> dishes = Arrays.asList(dishesInput.split(", "));
            loggedInHotel.addMenu(category, dishes);

            System.out.print("Do you want to add more categories? (yes/no): ");
            String more = scanner.nextLine();
            if (more.equalsIgnoreCase("no")) {
                break;
            }
        }
        System.out.println("Menu created successfully!");
    }

    static void editMenu() {
        System.out.println("\nCurrent Menu:");
        loggedInHotel.displayMenu();
        System.out.print("Enter category to edit: ");
        String category = scanner.nextLine();

        if (loggedInHotel.menu.containsKey(category)) {
            System.out.print("Enter new dishes with price (e.g., Dish1(100 Rs), Dish2(200 Rs)): ");
            String dishesInput = scanner.nextLine();
            if (!isValidDishInput(dishesInput)) {
                System.out.println("Invalid dish format.");
                return;
            }

            List<String> dishes = Arrays.asList(dishesInput.split(", "));
            loggedInHotel.menu.put(category, dishes);
            System.out.println("Menu updated successfully!");
        } else {
            System.out.println("Category not found.");
        }
    }

    static void deleteMenu() {
        System.out.println("\nCurrent Menu:");
        loggedInHotel.displayMenu();
        System.out.print("Enter category to delete: ");
        String category = scanner.nextLine();

        if (loggedInHotel.menu.containsKey(category)) {
            loggedInHotel.menu.remove(category);
            System.out.println("Category deleted successfully!");
        } else {
            System.out.println("Category not found.");
        }
    }

    static boolean emailExists(String email) {
        return hotels.stream().anyMatch(h -> h.email.equals(email));
    }

    static boolean isValidPhoneNumber(String phone) {
        return phone.matches("\\d{10}"); // Checks for a 10-digit number
    }

    static boolean isValidDishInput(String input) {
        return Pattern.matches("([\\w\\s]+\\(\\d+\\sRs\\))(, [\\w\\s]+\\(\\d+\\sRs\\))*", input);
    }

    static int getIntInput() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Please enter a number: ");
            }
        }
    }
}
