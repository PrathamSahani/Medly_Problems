import java.util.*;

public class ChefCartApp {
    static Scanner scanner = new Scanner(System.in);
    static Map<String, User> users = new HashMap<>();
    static Map<String, Chef> chefs = new HashMap<>();
    static Map<String, String> blockedUsers = new HashMap<>(); // To store blocked users with reasons
    static Map<String, String> blockedChefs = new HashMap<>(); // To store blocked chefs with reasons

    public static void main(String[] args) {
        new Application().start();
    }
}
class Application {
    void start() {
        while (true) {
            System.out.println("\nWelcome to ChefCartApp");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");
            int choice = Integer.parseInt(ChefCartApp.scanner.nextLine());

            switch (choice) {
                case 1 -> new UserAuthentication().login();
                case 2 -> new UserRegistration().register();
                case 3 -> {
                    System.out.println("Thank you for using ChefCartApp!");
                    System.exit(0);
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }
}

class User {
    String email, username, password;
    List<Booking> bookings = new ArrayList<>();

}

class Chef {
    String username, email, password, hotel, availability, foodType;
    double fees;
    boolean isAvailable = true;
    List<Booking> bookings = new ArrayList<>();

}

class Booking {
    String userEmail;
    String day, foodPreference;
    Chef chef;
    String status = "Pending";
    String feedback = "";
    List<String> chatMessages = new ArrayList<>();
}

class UserRegistration {
    void register() {
        System.out.println("\nAre you a:");
        System.out.println("1. User");
        System.out.println("2. Chef");
        System.out.print("Enter your choice: ");
        int role = Integer.parseInt(ChefCartApp.scanner.nextLine());

        if (role == 1) {
            registerUser();
        } else if (role == 2) {
            registerChef();
        } else {
            System.out.println("Invalid choice.");
        }
    }

    public void registerUser() {
        System.out.println("\nRegister as a User:");
        System.out.print("Enter Email: ");
        String email = ChefCartApp.scanner.nextLine();
        if(!email.contains("@")){
            System.out.print("Invalid email format!");
            return;
        }
        System.out.print("Enter Username: ");
        String username = ChefCartApp.scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = ChefCartApp.scanner.nextLine();

        if (!ChefCartApp.users.containsKey(email)) {
            User user = new User();
            user.email = email;
            user.username = username;
            user.password = password;
            ChefCartApp.users.put(email, user);
            System.out.println("User registered successfully!");
        } else {
            System.out.println("User with this email already exists.");
        }
    }

    public void registerChef() {
        System.out.println("\nRegister as a Chef:");
        System.out.print("Enter Email: ");
        String email = ChefCartApp.scanner.nextLine();
        if(!email.contains("@")){
            System.out.print("Invalid email format!");
            return;
        }
        System.out.print("Enter Username: ");
        String username = ChefCartApp.scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = ChefCartApp.scanner.nextLine();
        System.out.print("Enter Hotel Name: ");
        String hotel = ChefCartApp.scanner.nextLine();
        System.out.print("Enter Availability (e.g. Mon, Tue, Wed): ");
        String availability = ChefCartApp.scanner.nextLine();
        System.out.print("Enter Food Type (e.g., Veg, Non-Veg, Chinese): ");
        String foodType = ChefCartApp.scanner.nextLine();
        System.out.print("Enter Fees: ");
        double fees = Double.parseDouble(ChefCartApp.scanner.nextLine());

        if (!ChefCartApp.chefs.containsKey(email)) {
            Chef chef = new Chef();
            chef.email = email;
            chef.username = username;
            chef.password = password;
            chef.hotel = hotel;
            chef.availability = availability;
            chef.foodType = foodType;
            chef.fees = fees;
            ChefCartApp.chefs.put(email, chef);
            System.out.println("Chef registered successfully!");
        } else {
            System.out.println("Chef with this email already exists.");
        }
    }
}

class UserAuthentication {

    void login() {
        System.out.println("\nAre you a:");
        System.out.println("1. User");
        System.out.println("2. Chef");
        System.out.println("3. Admin"); // Added Admin option

        System.out.print("Enter your choice: ");
        int role = Integer.parseInt(ChefCartApp.scanner.nextLine());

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
        String username = ChefCartApp.scanner.nextLine();
        System.out.print("Enter Admin Password: ");
        String password = ChefCartApp.scanner.nextLine();
    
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
            int choice = Integer.parseInt(ChefCartApp.scanner.nextLine());
    
            switch (choice) {
                case 1 -> viewAllProfiles(ChefCartApp.users, "User", ChefCartApp.blockedUsers);
                case 2 -> viewAllProfiles(ChefCartApp.chefs, "Chef", ChefCartApp.blockedChefs);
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
        int index = Integer.parseInt(ChefCartApp.scanner.nextLine()) - 1;
    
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
                String unblock = ChefCartApp.scanner.nextLine();
    
                if (unblock.equalsIgnoreCase("yes")) {
                    blockedProfiles.remove(email);
                    System.out.println("Profile unblocked successfully.");
                }
            } else {
                System.out.print("Do you want to block this profile? (yes/no): ");
                String block = ChefCartApp.scanner.nextLine();
    
                if (block.equalsIgnoreCase("yes")) {
                    System.out.print("Enter reason for blocking: ");
                    String reason = ChefCartApp.scanner.nextLine();
                    blockedProfiles.put(email, reason);
                    System.out.println("Profile blocked successfully.");
                }
            }
        } else {
            System.out.println("Invalid choice.");
        }
    }

    public void loginUser() {
        System.out.print("\nEnter Email: ");
        String email = ChefCartApp.scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = ChefCartApp.scanner.nextLine();
        if (ChefCartApp.blockedUsers.containsKey(email)) { // Check in blockedUsers map
            System.out.println("Your profile has been blocked. Reason: " + ChefCartApp.blockedUsers.get(email));
            System.out.println("Contact admin for more details.");
            return;
        }

        User user = ChefCartApp.users.get(email);
        if (user != null && user.password.equals(password)) {
            new UserDashboard().display(user);
        } else {
            System.out.println("Invalid email or password.");
        }
    }

    public void loginChef() {
        System.out.print("\nEnter Email: ");
        String email = ChefCartApp.scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = ChefCartApp.scanner.nextLine();
        if (ChefCartApp.blockedChefs.containsKey(email)) { // Check in blockedChefs map
            System.out.println("Your profile has been blocked. Reason: " + ChefCartApp.blockedChefs.get(email));
            System.out.println("Contact admin for more details.");
            return;
        }

        Chef chef = ChefCartApp.chefs.get(email);
        if (chef != null && chef.password.equals(password)) {
            new ChefDashboard().display(chef);
        } else {
            System.out.println("Invalid email or password.");
        }
    }
}

class UserDashboard {
    void display(User user) {
        while (true) {
            System.out.println("\nUser Dashboard");
            System.out.println("1. View Profile");
            System.out.println("2. Book Chef");
            System.out.println("3. View History");
            System.out.println("4. Chat");
            System.out.println("5. Logout");
            System.out.print("Enter your choice: ");
            int choice = Integer.parseInt(ChefCartApp.scanner.nextLine());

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

    public void viewUserProfile(User user) {
        System.out.println("\nUser Profile:");
        System.out.println("Email: " + user.email);
        System.out.println("Username: " + user.username);
        System.out.print("Do you want to edit your profile? (yes/no): ");
        String edit = ChefCartApp.scanner.nextLine();

        if (edit.equalsIgnoreCase("yes")) {
            System.out.print("Enter New Username: ");
            user.username = ChefCartApp.scanner.nextLine();
            System.out.print("Enter New Email: ");
            user.email = ChefCartApp.scanner.nextLine();
            System.out.println("Profile updated successfully!");
        }
    }

    public void bookChef(User user) {
        System.out.print("\nEnter Day: ");
        String day = ChefCartApp.scanner.nextLine();
        System.out.print("Enter Food Preference: ");
        String foodPreference = ChefCartApp.scanner.nextLine();

        List<Chef> matchingChefs = new ArrayList<>();
        for (Chef chef : ChefCartApp.chefs.values()) {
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
        int choice = Integer.parseInt(ChefCartApp.scanner.nextLine()) - 1;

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
            String confirm = ChefCartApp.scanner.nextLine();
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

    public void viewHistory(User user) {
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
        int choice = Integer.parseInt(ChefCartApp.scanner.nextLine()) - 1;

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
                String feedbackOption = ChefCartApp.scanner.nextLine();
                if (feedbackOption.equalsIgnoreCase("yes")) {
                    System.out.print("Enter Feedback: ");
                    booking.feedback = ChefCartApp.scanner.nextLine();
                    System.out.println("Feedback saved!");
                }
            }
        } else {
            System.out.println("Invalid choice.");
        }
    }

    public void chatWithChef(User user) {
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
        int choice = Integer.parseInt(ChefCartApp.scanner.nextLine()) - 1;

        if (choice >= 0 && choice < user.bookings.size()) {
            Booking booking = user.bookings.get(choice);
            System.out.println("Chatting with Chef: " + booking.chef.username);
            new ChatHandler().handleChat(booking, "User");
        } else {
            System.out.println("Invalid choice.");
        }
    }
}

class ChefDashboard {
    void display(Chef chef) {
        while (true) {
            System.out.println("\nChef Dashboard");
            System.out.println("1. View Profile");
            System.out.println("2. User Bookings");
            System.out.println("3. Chat");
            System.out.println("4. Logout");
            System.out.print("Enter your choice: ");
            int choice = Integer.parseInt(ChefCartApp.scanner.nextLine());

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

    public void viewChefProfile(Chef chef) {
        System.out.println("\nChef Profile:");
        System.out.println("Username: " + chef.username);
        System.out.println("Email: " + chef.email);
        System.out.println("Hotel: " + chef.hotel);
        System.out.println("Availability: " + chef.availability);
        System.out.println("Food Type: " + chef.foodType);
        System.out.println("Fees: " + chef.fees);

        System.out.print("Do you want to edit your profile? (yes/no): ");
        String edit = ChefCartApp.scanner.nextLine();

        if (edit.equalsIgnoreCase("yes")) {
            System.out.print("Enter New Username: ");
            chef.username = ChefCartApp.scanner.nextLine();
            System.out.print("Enter New Availability: ");
            chef.availability = ChefCartApp.scanner.nextLine();
            System.out.print("Enter New Food Type: ");
            chef.foodType = ChefCartApp.scanner.nextLine();
            System.out.println("Profile updated successfully!");
        }
    }

    public void manageBookings(Chef chef) {
        List<Booking> chefBookings = new ArrayList<>();
        for (User user : ChefCartApp.users.values()) {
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
        int choice = Integer.parseInt(ChefCartApp.scanner.nextLine()) - 1;

        if (choice >= 0 && choice < chefBookings.size()) {
            Booking booking = chefBookings.get(choice);
            System.out.println("\nBooking Details:");
            System.out.println("User: " + booking.userEmail);
            System.out.println("Day: " + booking.day);
            System.out.println("Food Preference: " + booking.foodPreference);
            System.out.println("Status: " + booking.status);

            if (booking.status.equals("Pending")) {
                System.out.print("Do you want to mark this booking as completed? (yes/no): ");
                String update = ChefCartApp.scanner.nextLine();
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

    public void chatWithUser(Chef chef) {
        List<Booking> chefBookings = new ArrayList<>();
        for (User user : ChefCartApp.users.values()) {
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
        int choice = Integer.parseInt(ChefCartApp.scanner.nextLine()) - 1;

        if (choice >= 0 && choice < chefBookings.size()) {
            Booking booking = chefBookings.get(choice);
            System.out.println("Chatting with User: " + booking.userEmail);
            new ChatHandler().handleChat(booking, "Chef");
        } else {
            System.out.println("Invalid choice.");
        }
    }
}

class ChatHandler {
    void handleChat(Booking booking, String role) {
        System.out.println("\nChat History:");
        for (String message : booking.chatMessages) {
            System.out.println(message);
        }

        while (true) {
            System.out.print(role + ": ");
            String message = ChefCartApp.scanner.nextLine();
            if (message.equalsIgnoreCase("exit")) break;
            booking.chatMessages.add(role + ": " + message);
        }
    }
}
