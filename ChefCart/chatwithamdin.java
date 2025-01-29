import java.util.*;

public class ChefCartApp {
    static Scanner scanner = new Scanner(System.in);
    static Map<String, String> blockedUsers = new HashMap<>(); // To store blocked users with reasons
    static Map<String, String> blockedChefs = new HashMap<>(); // To store blocked chefs with reasons
    

    static class User {
        String email, username, password;
        List<Booking> bookings = new ArrayList<>();
    }

    static class Chef {
        String username, email, password, hotel, availability, foodType;
        double fees;
        boolean isAvailable = true;
    }

    static class Booking {
        String userEmail;
        String day, foodPreference;
        Chef chef;
        String status = "Pending";
        String feedback = "";
        List<String> chatMessages = new ArrayList<>();

    }

    static Map<String, User> users = new HashMap<>();
    static Map<String, Chef> chefs = new HashMap<>();

    public static void main(String[] args) {
        while (true) {
            System.out.println("\nWelcome to ChefCartApp");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");
            int choice = Integer.parseInt(scanner.nextLine());

            switch (choice) {
                case 1 -> login();
                case 2 -> register();
                case 3 -> {
                    System.out.println("Thank you for using ChefCartApp!");
                    System.exit(0);
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    static void register() {
        System.out.println("\nAre you a:");
        System.out.println("1. User");
        System.out.println("2. Chef");
        System.out.print("Enter your choice: ");
        int role = Integer.parseInt(scanner.nextLine());

        if (role == 1) {
            registerUser();
        } else if (role == 2) {
            registerChef();
        } else {
            System.out.println("Invalid choice.");
        }
    }

    static void registerUser() {
        System.out.println("\nRegister as a User:");
        System.out.print("Enter Email: ");
        String email = scanner.nextLine();
        System.out.print("Enter Username: ");
        String username = scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        if (!users.containsKey(email)) {
            User user = new User();
            user.email = email;
            user.username = username;
            user.password = password;
            users.put(email, user);
            System.out.println("User registered successfully!");
        } else {
            System.out.println("User with this email already exists.");
        }
    }

    static void registerChef() {
        System.out.println("\nRegister as a Chef:");
        System.out.print("Enter Email: ");
        String email = scanner.nextLine();
        System.out.print("Enter Username: ");
        String username = scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();
        System.out.print("Enter Hotel Name: ");
        String hotel = scanner.nextLine();
        System.out.print("Enter Availability: ");
        String availability = scanner.nextLine();
        System.out.print("Enter Food Type (e.g., Veg, Non-Veg, Chinese): ");
        String foodType = scanner.nextLine();
        System.out.print("Enter Fees: ");
        double fees = Double.parseDouble(scanner.nextLine());

        if (!chefs.containsKey(email)) {
            Chef chef = new Chef();
            chef.email = email;
            chef.username = username;
            chef.password = password;
            chef.hotel = hotel;
            chef.availability = availability;
            chef.foodType = foodType;
            chef.fees = fees;
            chefs.put(email, chef);
            System.out.println("Chef registered successfully!");
        } else {
            System.out.println("Chef with this email already exists.");
        }
    }

    static void login() {
        System.out.println("\nAre you a:");
        System.out.println("1. User");
        System.out.println("2. Chef");
        System.out.println("3. Admin"); // Added Admin option

        System.out.print("Enter your choice: ");
        int role = Integer.parseInt(scanner.nextLine());

        if (role == 1) {
            loginUser();
        } else if (role == 2) {
            loginChef();
        } else if (role == 3) {
            loginAdmin(); // Admin login
        } else {
            System.out.println("Invalid choice.");
        }
    }
    static void loginAdmin() {
        System.out.print("\nEnter Admin Username: ");
        String username = scanner.nextLine();
        System.out.print("Enter Admin Password: ");
        String password = scanner.nextLine();
    
        if (username.equals("admin") && password.equals("admin123")) {
            adminDashboard();
        } else {
            System.out.println("Invalid admin credentials.");
        }
    }
    
    static void adminDashboard() {
        while (true) {
            System.out.println("\nAdmin Dashboard");
            System.out.println("1. View All Registered Users");
            System.out.println("2. View All Registered Chefs");
            System.out.println("3. Logout");
            System.out.print("Enter your choice: ");
            int choice = Integer.parseInt(scanner.nextLine());
    
            switch (choice) {
                case 1 -> viewAllProfiles(users, "User", blockedUsers); // Updated to include blockedUsers
            case 2 -> viewAllProfiles(chefs, "Chef", blockedChefs); // Updated to include blockedChefs
            case 3 -> {
                System.out.println("Logged out successfully!");
                return;
            }
            default -> System.out.println("Invalid choice.");
            }
        }
    }
    static <T> void viewAllProfiles(Map<String, T> profiles, String type, Map<String, String> blockedProfiles) {
        if (profiles.isEmpty()) {
            System.out.println("No registered " + type.toLowerCase() + "s found.");
            return;
        }
    
        System.out.println("\nList of Registered " + type + "s:");
        List<String> emails = new ArrayList<>(profiles.keySet());
        for (int i = 0; i < emails.size(); i++) {
            System.out.println((i + 1) + ". " + emails.get(i));
        }
    
        System.out.print("Enter the number to view profile: ");
        int index = Integer.parseInt(scanner.nextLine()) - 1;
    
        if (index >= 0 && index < emails.size()) {
            String email = emails.get(index);
            T profile = profiles.get(email);
    
            if (type.equals("User")) {
                User user = (User) profile;
                System.out.println("\nUser Profile:");
                System.out.println("Email: " + user.email);
                System.out.println("Username: " + user.username);
            } else if (type.equals("Chef")) {
                Chef chef = (Chef) profile;
                System.out.println("\nChef Profile:");
                System.out.println("Email: " + chef.email);
                System.out.println("Username: " + chef.username);
                System.out.println("Hotel: " + chef.hotel);
                System.out.println("Food Type: " + chef.foodType);
                System.out.println("Availability: " + chef.availability);
            }
    
            // Check block status using the correct map
            if (blockedProfiles.containsKey(email)) {
                System.out.println("Status: Blocked");
                System.out.println("Reason: " + blockedProfiles.get(email));
                System.out.print("Do you want to unblock this profile? (yes/no): ");
                String unblock = scanner.nextLine();
    
                if (unblock.equalsIgnoreCase("yes")) {
                    blockedProfiles.remove(email);
                    System.out.println("Profile unblocked successfully.");
                }
            } else {
                System.out.print("Do you want to block this profile? (yes/no): ");
                String block = scanner.nextLine();
    
                if (block.equalsIgnoreCase("yes")) {
                    System.out.print("Enter reason for blocking: ");
                    String reason = scanner.nextLine();
                    blockedProfiles.put(email, reason);
                    System.out.println("Profile blocked successfully.");
                }
            }
        } else {
            System.out.println("Invalid choice.");
        }
    }
    

    static void loginUser() {
        System.out.print("\nEnter Email: ");
        String email = scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();


          if (blockedUsers.containsKey(email)) { // Check in blockedUsers map
        System.out.println("Your profile has been blocked. Reason: " + blockedUsers.get(email));
        System.out.println("Contact admin for more details.");
        return;
    }

        User user = users.get(email);
        if (user != null && user.password.equals(password)) {
            userDashboard(user);
        } else {
            System.out.println("Invalid email or password.");
        }
    }

    static void loginChef() {
        System.out.print("\nEnter Email: ");
        String email = scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        if (blockedChefs.containsKey(email)) { // Check in blockedChefs map
            System.out.println("Your profile has been blocked. Reason: " + blockedChefs.get(email));
            System.out.println("Contact admin for more details.");
            return;
        }

        Chef chef = chefs.get(email);
        if (chef != null && chef.password.equals(password)) {
            chefDashboard(chef);
        } else {
            System.out.println("Invalid email or password.");
        }
    }

    static void userDashboard(User user) {
        while (true) {
            System.out.println("\nUser Dashboard");
            System.out.println("1. View Profile");
            System.out.println("2. Book Chef");
            System.out.println("3. View History");
            System.out.println("4. Chat");
            System.out.println("5. Logout");
            System.out.print("Enter your choice: ");
            int choice = Integer.parseInt(scanner.nextLine());

            switch (choice) {
                case 1 -> viewUserProfile(user);
                case 2 -> bookChef(user);
                case 3 -> viewHistory(user);
                case 4 -> chatWithChef(user);

                case 5 -> {
                    System.out.println("Logged out successfully!");
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    static void chefDashboard(Chef chef) {
        while (true) {
            System.out.println("\nChef Dashboard");
            System.out.println("1. View Profile");
            System.out.println("2. User Bookings");
            System.out.println("3. Chat");

            System.out.println("4. Logout");
            System.out.print("Enter your choice: ");
            int choice = Integer.parseInt(scanner.nextLine());

            switch (choice) {
                case 1 -> viewChefProfile(chef);
                case 2 -> manageBookings(chef);
                case 3 -> chatWithUser(chef);

                case 4 -> {
                    System.out.println("Logged out successfully!");
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    static void chatWithChef(User user) {
        if (user.bookings.isEmpty()) {
            System.out.println("No bookings available to chat.");
            return;
        }

        System.out.println("\nYour Bookings:");
        for (int i = 0; i < user.bookings.size(); i++) {
            Booking booking = user.bookings.get(i);
            System.out.println((i + 1) + ". Chef: " + booking.chef.username);
        }

        System.out.print("Select a booking to chat: ");
        int choice = Integer.parseInt(scanner.nextLine()) - 1;

        if (choice >= 0 && choice < user.bookings.size()) {
            Booking booking = user.bookings.get(choice);
            System.out.println("Chatting with Chef: " + booking.chef.username);
            handleChat(booking, "User");
        } else {
            System.out.println("Invalid choice.");
        }
    }

    static void chatWithUser(Chef chef) {
        List<Booking> chefBookings = new ArrayList<>();
        for (User user : users.values()) {
            for (Booking booking : user.bookings) {
                if (booking.chef.equals(chef)) {
                    chefBookings.add(booking);
                }
            }
        }

        if (chefBookings.isEmpty()) {
            System.out.println("No bookings available to chat.");
            return;
        }

        System.out.println("\nBookings:");
        for (int i = 0; i < chefBookings.size(); i++) {
            Booking booking = chefBookings.get(i);
            System.out.println((i + 1) + ". User: " + booking.userEmail);
        }

        System.out.print("Select a booking to chat: ");
        int choice = Integer.parseInt(scanner.nextLine()) - 1;

        if (choice >= 0 && choice < chefBookings.size()) {
            Booking booking = chefBookings.get(choice);
            System.out.println("Chatting with User: " + booking.userEmail);
            handleChat(booking, "Chef");
        } else {
            System.out.println("Invalid choice.");
        }
    }

    static void handleChat(Booking booking, String role) {
        System.out.println("\nChat History:");
        for (String message : booking.chatMessages) {
            System.out.println(message);
        }

        while (true) {
            System.out.print(role + ": ");
            String message = scanner.nextLine();
            if (message.equalsIgnoreCase("exit")) break;
            booking.chatMessages.add(role + ": " + message);
        }
    }

    static void viewUserProfile(User user) {
        System.out.println("\nUser Profile:");
        System.out.println("Email: " + user.email);
        System.out.println("Username: " + user.username);
        System.out.print("Do you want to edit your profile? (yes/no): ");
        String edit = scanner.nextLine();

        if (edit.equalsIgnoreCase("yes")) {
            System.out.print("Enter New Username: ");
            user.username = scanner.nextLine();
            System.out.println("Profile updated successfully!");
        }
    }

    static void bookChef(User user) {
        System.out.print("\nEnter Day: ");
        String day = scanner.nextLine();
        System.out.print("Enter Food Preference: ");
        String foodPreference = scanner.nextLine();

        List<Chef> matchingChefs = new ArrayList<>();
        for (Chef chef : chefs.values()) {
            if (chef.availability.equalsIgnoreCase(day) && chef.foodType.contains(foodPreference)) {
                matchingChefs.add(chef);
            }
        }

        if (matchingChefs.isEmpty()) {
            System.out.println("No chefs available matching your preferences.");
            return;
        }

        System.out.println("\nMatching Chefs:");
        for (int i = 0; i < matchingChefs.size(); i++) {
            Chef chef = matchingChefs.get(i);
            System.out.println((i + 1) + ". " + chef.username + " (Fees: " + chef.fees + ")");
        }

        System.out.print("Enter the number to view details: ");
        int choice = Integer.parseInt(scanner.nextLine()) - 1;

        if (choice >= 0 && choice < matchingChefs.size()) {
            Chef chef = matchingChefs.get(choice);
            System.out.println("\nChef Details:");
            System.out.println("Name: " + chef.username);
            System.out.println("Email: " + chef.email);
            System.out.println("Hotel: " + chef.hotel);
            System.out.println("Availability: " + chef.availability);
            System.out.println("Food Type: " + chef.foodType);
            System.out.println("Fees: " + chef.fees);

            System.out.print("Do you want to confirm booking? (yes/no): ");
            String confirm = scanner.nextLine();
            if (confirm.equalsIgnoreCase("yes")) {
                Booking booking = new Booking();
                booking.userEmail = user.email;
                booking.day = day;
                booking.foodPreference = foodPreference;
                booking.chef = chef;
                user.bookings.add(booking);
                System.out.println("Booking confirmed!");
            }
        } else {
            System.out.println("Invalid choice.");
        }
    }

    static void viewHistory(User user) {
        if (user.bookings.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }

        System.out.println("\nBooking History:");
        for (int i = 0; i < user.bookings.size(); i++) {
            Booking booking = user.bookings.get(i);
            System.out.println((i + 1) + ". Chef: " + booking.chef.username + " (Fees: " + booking.chef.fees + ")");
        }

        System.out.print("Enter the number to view details: ");
        int choice = Integer.parseInt(scanner.nextLine()) - 1;

        if (choice >= 0 && choice < user.bookings.size()) {
            Booking booking = user.bookings.get(choice);
            System.out.println("\nBooking Details:");
            System.out.println("Chef: " + booking.chef.username);
            System.out.println("Day: " + booking.day);
            System.out.println("Food Preference: " + booking.foodPreference);
            System.out.println("Status: " + booking.status);
            if (booking.status.equals("Completed")) {
                System.out.println("Feedback: " + booking.feedback);
                System.out.print("Do you want to give feedback? (yes/no): ");
                String feedbackOption = scanner.nextLine();
                if (feedbackOption.equalsIgnoreCase("yes")) {
                    System.out.print("Enter Feedback: ");
                    booking.feedback = scanner.nextLine();
                    System.out.println("Feedback saved!");
                }
            }
        } else {
            System.out.println("Invalid choice.");
        }
    }

    static void viewChefProfile(Chef chef) {
        System.out.println("\nChef Profile:");
        System.out.println("Username: " + chef.username);
        System.out.println("Email: " + chef.email);
        System.out.println("Hotel: " + chef.hotel);
        System.out.println("Availability: " + chef.availability);
        System.out.println("Food Type: " + chef.foodType);
        System.out.println("Fees: " + chef.fees);

        System.out.print("Do you want to edit your profile? (yes/no): ");
        String edit = scanner.nextLine();

        if (edit.equalsIgnoreCase("yes")) {
            System.out.print("Enter New Availability: ");
            chef.availability = scanner.nextLine();
            System.out.print("Enter New Food Type: ");
            chef.foodType = scanner.nextLine();
            System.out.print("Enter New Fees: ");
            chef.fees = Double.parseDouble(scanner.nextLine());
            System.out.println("Profile updated successfully!");
        }
    }

    static void manageBookings(Chef chef) {
        List<Booking> chefBookings = new ArrayList<>();
        for (User user : users.values()) {
            for (Booking booking : user.bookings) {
                if (booking.chef.equals(chef)) {
                    chefBookings.add(booking);
                }
            }
        }

        if (chefBookings.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }

        System.out.println("\nUser Bookings:");
        for (int i = 0; i < chefBookings.size(); i++) {
            Booking booking = chefBookings.get(i);
            System.out.println((i + 1) + ". User: " + booking.userEmail);
        }

        System.out.print("Enter the number to view details: ");
        int choice = Integer.parseInt(scanner.nextLine()) - 1;

        if (choice >= 0 && choice < chefBookings.size()) {
            Booking booking = chefBookings.get(choice);
            System.out.println("\nBooking Details:");
            System.out.println("User: " + booking.userEmail);
            System.out.println("Day: " + booking.day);
            System.out.println("Food Preference: " + booking.foodPreference);
            System.out.println("Status: " + booking.status);

            if (booking.status.equals("Pending")) {
                System.out.print("Do you want to mark this booking as completed? (yes/no): ");
                String update = scanner.nextLine();
                if (update.equalsIgnoreCase("yes")) {
                    booking.status = "Completed";
                    System.out.println("Booking status updated to 'Completed'.");
                }
            }
            if (booking.status.equals("Completed")) {
                System.out.println("User Feedback: " + booking.feedback);
            }
        } else {
            System.out.println("Invalid choice.");
        }
    }
}
