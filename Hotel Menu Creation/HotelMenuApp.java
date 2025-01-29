import java.util.*;
import java.util.regex.*;

// Data class for Hotel details
class Hotel {
    public String name;
    public String email;
    public String phone;
    public String address;
    public int stars;
    public String password;
    public Map<String, List<String>> menu;

    public Hotel(String name, String email, String phone, String address, int stars, String password) {
        this.name = name;
        this.email = email.toLowerCase();
        this.phone = phone;
        this.address = address;
        this.stars = stars;
        this.password = password;
        this.menu = new LinkedHashMap<>();
    }

    public void addMenu(String category, List<String> dishes) {
        menu.put(category, dishes);
    }

    public void editMenu(String category, List<String> dishes) {
        if (menu.containsKey(category)) {
            menu.put(category, dishes);
        } else {
            System.out.println("Category not found.");
        }
    }

    public void deleteMenu(String category) {
        if (menu.remove(category) == null) {
            System.out.println("Category not found.");
        }
    }

    public void displayDetails() {
        System.out.println("=================================");
        System.out.println("       Hotel Information         ");
        System.out.println("=================================");
        System.out.printf("Hotel Name : %s%n", name);
        System.out.printf("Address    : %s%n", address);
        System.out.printf("Stars      : %d%n", stars);
        System.out.printf("Contact    : %s%n", phone);
        System.out.println("=================================");
    }

    public void displayMenu() {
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
        System.out.printf("Do you want to order? Call us on: %s%n", phone);
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public Map<String, List<String>> getMenu() {
        return menu;
    }
}

// Authentication service for login and registration
class Authentication {
    public static Hotel login(String email, String password, List<Hotel> hotels) {
        for (Hotel hotel : hotels) {
            if (hotel.getEmail().equals(email.toLowerCase()) && hotel.getPassword().equals(password)) {
                return hotel;
            }
        }
        return null;
    }

    public static boolean register(String name, String email, String phone, String address, int stars, String password, List<Hotel> hotels) {
        if (emailExists(email, hotels)) {
            System.out.println("Email already registered.");
            return false;
        }

        if (!InputValidator.isValidEmail(email)) {
            System.out.println("Invalid email address.");
            return false;
        }

        if (!InputValidator.isValidPassword(password)) {
            System.out.println("Password must be at least 8 characters long.");
            return false;
        }

        if (!InputValidator.isValidPhoneNumber(phone)) {
            System.out.println("Invalid phone number.");
            return false;
        }

        hotels.add(new Hotel(name, email, phone, address, stars, password));
        System.out.println("Registration successful!");
        return true;
    }

    public static boolean emailExists(String email, List<Hotel> hotels) {
        return hotels.stream().anyMatch(h -> h.getEmail().equals(email));
    }
}

// Utility class for input validation
class InputValidator {
    public static boolean isValidPhoneNumber(String phone) {
        return phone.matches("\\d{10}");
    }

    public static boolean isValidDishInput(String input) {
        return Pattern.matches("([\\w\\s]+\\(\\d+\\sRs\\))(, [\\w\\s]+\\(\\d+\\sRs\\))*", input);
    }

    public static boolean isValidEmail(String email) {
        return email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$");
    }

    public static boolean isValidPassword(String password) {
        return password.length() >= 8;
    }

    public static int getIntInput(Scanner scanner) {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Please enter a number: ");
            }
        }
    }
}

// Manager for menu creation and updates
class MenuManager {
    public static void createMenu(Hotel hotel, Scanner scanner) {
        while (true) {
            System.out.print("Enter category: ");
            String category = scanner.nextLine();

            if (hotel.getMenu().containsKey(category)) {
                System.out.println("Category already exists.");
                continue;
            }

            System.out.print("Enter dishes with price (e.g., Dish1(100 Rs), Dish2(200 Rs)): ");
            String dishesInput = scanner.nextLine();

            if (!InputValidator.isValidDishInput(dishesInput)) {
                System.out.println("Invalid dish format.");
                continue;
            }

            List<String> dishes = Arrays.asList(dishesInput.split(", "));
            hotel.addMenu(category, dishes);

            System.out.print("Do you want to add more categories? (yes/no): ");
            String more = scanner.nextLine();

            if (more.equalsIgnoreCase("no")) {
                break;
            }
        }
        System.out.println("Menu created successfully!");
    }

    public static void editMenu(Hotel hotel, Scanner scanner) {
        System.out.print("Enter category to edit: ");
        String category = scanner.nextLine();

        if (!hotel.getMenu().containsKey(category)) {
            System.out.println("Category not found.");
            return;
        }

        System.out.print("Enter new dishes with price (e.g., Dish1(100 Rs), Dish2(200 Rs)): ");
        String dishesInput = scanner.nextLine();

        if (!InputValidator.isValidDishInput(dishesInput)) {
            System.out.println("Invalid dish format.");
            return;
        }

        List<String> dishes = Arrays.asList(dishesInput.split(", "));
        hotel.editMenu(category, dishes);
        System.out.println("Menu updated successfully!");
    }

    public static void deleteMenu(Hotel hotel, Scanner scanner) {
        System.out.print("Enter category to delete: ");
        String category = scanner.nextLine();

        hotel.deleteMenu(category);
        System.out.println("Menu deleted successfully (if it existed).");
    }
}

// Main menu and navigation logic
class MainMenu {
    public static void displayMainMenu(List<Hotel> hotels, Scanner scanner) {
        Hotel loggedInHotel = null;

        while (true) {
            System.out.println("\nWelcome to Hotel Menu Creation App");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. View All Hotels");
            System.out.print("Choose an option: ");

            int choice = InputValidator.getIntInput(scanner);

            switch (choice) {
                case 1:
                    loggedInHotel = login(scanner, hotels);
                    if (loggedInHotel != null) {
                        manageHotelMenu(loggedInHotel, scanner);
                    }
                    break;
                case 2:
                    register(scanner, hotels);
                    break;
                case 3:
                    viewHotels(hotels, scanner);
                    break;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    public static Hotel login(Scanner scanner, List<Hotel> hotels) {
        System.out.print("Enter email: ");
        String email = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        Hotel hotel = Authentication.login(email, password, hotels);
        if (hotel != null) {
            System.out.println("Login successful!\n");
        } else {
            System.out.println("Invalid credentials.");
        }
        return hotel;
    }

    public static void register(Scanner scanner, List<Hotel> hotels) {
        System.out.print("Enter hotel name: ");
        String name = scanner.nextLine();
        System.out.print("Enter email: ");
        String email = scanner.nextLine();
        System.out.print("Enter phone number: ");
        String phone = scanner.nextLine();
        System.out.print("Enter address: ");
        String address = scanner.nextLine();
        System.out.print("Enter stars (1-5): ");
        int stars = InputValidator.getIntInput(scanner);
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        Authentication.register(name, email, phone, address, stars, password, hotels);
    }

    public static void viewHotels(List<Hotel> hotels, Scanner scanner) {
        if (hotels.isEmpty()) {
            System.out.println("No hotels available.");
            return;
        }

        System.out.println("\nHotels:");
        for (int i = 0; i < hotels.size(); i++) {
            System.out.println((i + 1) + ". " + hotels.get(i).getEmail());
        }

        System.out.print("Enter the hotel number to view details: ");
        int hotelIndex = InputValidator.getIntInput(scanner) - 1;

        if (hotelIndex >= 0 && hotelIndex < hotels.size()) {
            Hotel selectedHotel = hotels.get(hotelIndex);
            selectedHotel.displayDetails();
            selectedHotel.displayMenu();
        } else {
            System.out.println("Invalid hotel number.");
        }
    }

    public static void manageHotelMenu(Hotel hotel, Scanner scanner) {
        while (true) {
            System.out.println("\nManage Menu");
            System.out.println("1. Create Menu");
            System.out.println("2. Edit Menu");
            System.out.println("3. Delete Menu");
            System.out.println("4. Logout");
            System.out.print("Choose an option: ");

            int choice = InputValidator.getIntInput(scanner);

            switch (choice) {
                case 1:
                    MenuManager.createMenu(hotel, scanner);
                    break;
                case 2:
                    MenuManager.editMenu(hotel, scanner);
                    break;
                case 3:
                    MenuManager.deleteMenu(hotel, scanner);
                    break;
                case 4:
                    System.out.println("Logged out.");
                    return;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }
}

// Application entry point
public class HotelMenuApp {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        List<Hotel> hotels = new ArrayList<>();

        MainMenu.displayMainMenu(hotels, scanner);
    }
}
