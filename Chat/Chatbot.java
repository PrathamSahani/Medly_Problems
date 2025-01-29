import java.util.*;
import java.util.regex.*;
import java.security.*;
import java.nio.charset.StandardCharsets;

class User {
    String username;
    String email;
    String password;
    Map<String, List<String>> chats;

    User(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.chats = new HashMap<>();
    }
}

public class Chatbot {
    static Scanner scanner = new Scanner(System.in);
    static Map<String, User> users = new HashMap<>();
    static User loggedInUser = null;

    public static void main(String[] args) {
        while (true) {
            System.out.println("1. Register\n2. Login\n3. Exit");
            System.out.print("Choose an Option: ");

            int choice = readIntegerInput();

            switch (choice) {
                case 1 -> register();
                case 2 -> login();
                case 3 -> {
                    System.out.println("Exiting...");
                    return;
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    static void register() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine().toLowerCase().trim();
        if (!isValidUsername(username)) {
            System.out.println("Invalid username. Only alphanumeric characters are allowed, with a length of 3 to 15.");
            return;
        }
        if (users.containsKey(username)) {
            System.out.println("Username already exists.");
            return;
        }

        System.out.print("Enter email: ");
        String email = scanner.nextLine().trim();
        if (!isValidEmail(email)) {
            System.out.println("Invalid email format.");
            return;
        }

        System.out.print("Enter password: ");
        String password = scanner.nextLine();
        if (!isValidPassword(password)) {
            System.out.println("Password must be at least 8 characters long and include uppercase, lowercase, digit, and special character.");
            return;
        }

        String hashedPassword = hashPassword(password);
        users.put(username, new User(username, email, hashedPassword));
        System.out.println("Registration successful.");
    }

    static void login() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine().toLowerCase().trim();

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        if (users.containsKey(username) && users.get(username).password.equals(hashPassword(password))) {
            loggedInUser = users.get(username);
            System.out.println("Login successful.");
            dashboard();
        } else {
            System.out.println("Invalid username or password.");
        }
    }

    static void dashboard() {
        while (true) {
            System.out.println("1. All registered usernames\n2. Your chat\n3. Logout");
            System.out.print("Choose an Option: ");

            int choice = readIntegerInput();

            switch (choice) {
                case 1 -> displayRegisteredUsers();
                case 2 -> viewOrContinueChat();
                case 3 -> {
                    loggedInUser = null;
                    System.out.println("Logged out.");
                    return;
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    static void displayRegisteredUsers() {
        List<String> usernames = new ArrayList<>(users.keySet());
        for (int i = 0; i < usernames.size(); i++) {
            System.out.println((i + 1) + ". " + usernames.get(i));
        }

        System.out.print("Start chat by entering username number: ");
        int userIndex = readIntegerInput() - 1;

        if (userIndex >= 0 && userIndex < usernames.size()) {
            String chatPartner = usernames.get(userIndex);
            if (!chatPartner.equals(loggedInUser.username)) {
                startChat(chatPartner);
            } else {
                System.out.println("You cannot chat with yourself.");
            }
        } else {
            System.out.println("Invalid selection.");
        }
    }

    static void startChat(String chatPartner) {
        if (!users.containsKey(chatPartner)) {
            System.out.println("Invalid user.");
            return;
        }

        System.out.println("Chatting with: " + chatPartner);
        loggedInUser.chats.putIfAbsent(chatPartner, new ArrayList<>());
        users.get(chatPartner).chats.putIfAbsent(loggedInUser.username, new ArrayList<>());

        displayChatHistory(chatPartner);

        while (true) {
            System.out.print(loggedInUser.username + ": ");
            String message = scanner.nextLine();

            if (message.equalsIgnoreCase("exit")) {
                System.out.println("Returning to dashboard...");
                break;
            }

            System.out.print("Send this message? (yes/no): ");
            if (scanner.nextLine().equalsIgnoreCase("yes")) {
                String formattedMessage = loggedInUser.username + ": " + message;
                loggedInUser.chats.get(chatPartner).add(formattedMessage);
                users.get(chatPartner).chats.get(loggedInUser.username).add(formattedMessage);
                System.out.println("Message sent.");
            }
        }
    }

    static void displayChatHistory(String chatPartner) {
        System.out.println("Chat history with " + chatPartner + ":");
        List<String> chatHistory = loggedInUser.chats.get(chatPartner);
        for (String message : chatHistory) {
            System.out.println(message);
        }
    }

    static void viewOrContinueChat() {
        if (loggedInUser.chats.isEmpty()) {
            System.out.println("No chats available.");
            return;
        }

        List<String> chatPartners = new ArrayList<>(loggedInUser.chats.keySet());
        for (int i = 0; i < chatPartners.size(); i++) {
            System.out.println((i + 1) + ". " + chatPartners.get(i));
        }

        System.out.print("Continue chat by entering username number: ");
        int userIndex = readIntegerInput() - 1;

        if (userIndex >= 0 && userIndex < chatPartners.size()) {
            String chatPartner = chatPartners.get(userIndex);
            displayChatHistory(chatPartner);
            startChat(chatPartner);
        } else {
            System.out.println("Invalid selection.");
        }
    }

    static boolean isValidUsername(String username) {
        return username.matches("^[a-zA-Z0-9]{3,15}$");
    }

    static boolean isValidEmail(String email) {
        return email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
    }

    static boolean isValidPassword(String password) {
        return password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$");
    }

    static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }

    static int readIntegerInput() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number.");
            return -1;
        }
    }
}
