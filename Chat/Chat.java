import java.util.*;
import java.util.regex.*;
import java.security.*;
import java.nio.charset.StandardCharsets;

// User entity for managing user-related data
class User {
    private final String username;
    private final String email;
    private final String password;
    private final Map<String, List<String>> chats;

    public User(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.chats = new HashMap<>();
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public Map<String, List<String>> getChats() {
        return chats;
    }

    public void addMessage(String chatPartner, String message) {
        chats.putIfAbsent(chatPartner, new ArrayList<>());
        chats.get(chatPartner).add(message);
    }
}

// Authentication manager for handling registration and login
class AuthManager {
    private final Map<String, User> users;
    private User loggedInUser;

    public AuthManager() {
        this.users = new HashMap<>();
    }

    public String register(String username, String email, String password) {
        if (!ValidationUtils.isValidUsername(username)) {
            return "Invalid username. It must be 3-15 characters long and contain only letters and numbers.";
        }
        if (users.containsKey(username)) {
            return "Username already exists. Please choose a different username.";
        }
        if (!ValidationUtils.isValidEmail(email)) {
            return "Invalid email format.";
        }
        if (!ValidationUtils.isValidPassword(password)) {
            return "Invalid password. It must be at least 8 characters long, include one uppercase letter, one lowercase letter, one digit, and one special character.";
        }
        users.put(username, new User(username, email, HashUtils.hashPassword(password)));
        return "Success";
    }
    

    public boolean login(String username, String password) {
        if (users.containsKey(username) && 
            users.get(username).getPassword().equals(HashUtils.hashPassword(password))) {
            loggedInUser = users.get(username);
            return true;
        }
        return false;
    }

    public void logout() {
        loggedInUser = null;
    }

    public User getLoggedInUser() {
        return loggedInUser;
    }

    public List<String> getRegisteredUsernames() {
        return new ArrayList<>(users.keySet());
    }

    public User getUser(String username) {
        return users.get(username);
    }
}

// Chat manager for handling chat operations
class ChatManager {
    private final User currentUser;

    public ChatManager(User user) {
        this.currentUser = user;
    }

    public void startChat(User chatPartner) {
        System.out.println("Chatting with: " + chatPartner.getUsername());
        currentUser.getChats().putIfAbsent(chatPartner.getUsername(), new ArrayList<>());
        chatPartner.getChats().putIfAbsent(currentUser.getUsername(), new ArrayList<>());

        displayChatHistory(chatPartner.getUsername());
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print(currentUser.getUsername() + ": ");
            String message = scanner.nextLine();

            if (message.equalsIgnoreCase("exit")) {
                System.out.println("Returning to dashboard...");
                break;
            }

            System.out.print("Send this message? (yes/no): ");
            if (scanner.nextLine().equalsIgnoreCase("yes")) {
                String formattedMessage = currentUser.getUsername() + ": " + message;
                currentUser.addMessage(chatPartner.getUsername(), formattedMessage);
                chatPartner.addMessage(currentUser.getUsername(), formattedMessage);
                System.out.println("Message sent.");
            }
        }
    }

    public void displayChatHistory(String chatPartner) {
        System.out.println("Chat history with " + chatPartner + ":");
        List<String> chatHistory = currentUser.getChats().get(chatPartner);
        if (chatHistory != null) {
            for (String message : chatHistory) {
                System.out.println(message);
            }
        } else {
            System.out.println("No chat history.");
        }
    }
}

// Utility class for input validation
class ValidationUtils {
    public static boolean isValidUsername(String username) {
        return username.matches("^[a-zA-Z0-9]{3,15}$");
    }

    public static boolean isValidEmail(String email) {
        return email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
    }

    public static boolean isValidPassword(String password) {
        return password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$");
    }
}

// Utility class for password hashing
class HashUtils {
    public static String hashPassword(String password) {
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
}

// Utility class for reading inputs
class InputUtils {
    private static final Scanner scanner = new Scanner(System.in);

    public static int readIntegerInput() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number.");
            return -1;
        }
    }

    public static String readLine() {
        return scanner.nextLine();
    }
}

// Main Chatbot application
class Chat {
    public static void main(String[] args) {
        AuthManager authManager = new AuthManager();

        while (true) {
            System.out.println("1. Register\n2. Login\n3. Exit");
            System.out.print("Choose an Option: ");
            int choice = InputUtils.readIntegerInput();

            switch (choice) {
                case 1 -> {
                    System.out.print("Enter username: ");
                    String username = InputUtils.readLine().toLowerCase().trim();
                    System.out.print("Enter email: ");
                    String email = InputUtils.readLine().trim();
                    System.out.print("Enter password: ");
                    String password = InputUtils.readLine();
                
                    String registrationResult = authManager.register(username, email, password);
                    if (registrationResult.equals("Success")) {
                        System.out.println("Registration successful.");
                    } else {
                        System.out.println("Registration failed: " + registrationResult);
                    }
                }
                
                case 2 -> {
                    System.out.print("Enter username: ");
                    String username = InputUtils.readLine().toLowerCase().trim();
                    System.out.print("Enter password: ");
                    String password = InputUtils.readLine();

                    if (authManager.login(username, password)) {
                        System.out.println("Login successful.");
                        User loggedInUser = authManager.getLoggedInUser();
                        ChatManager chatManager = new ChatManager(loggedInUser);

                        while (true) {
                            System.out.println("1. All registered usernames\n2. Your chat\n3. Logout");
                            System.out.print("Choose an Option: ");
                            int dashboardChoice = InputUtils.readIntegerInput();

                            switch (dashboardChoice) {
                                case 1 -> {
                                    List<String> usernames = authManager.getRegisteredUsernames();
                                    for (int i = 0; i < usernames.size(); i++) {
                                        System.out.println((i + 1) + ". " + usernames.get(i));
                                    }
                                    System.out.print("Start chat by entering username number: ");
                                    int userIndex = InputUtils.readIntegerInput() - 1;

                                    if (userIndex >= 0 && userIndex < usernames.size()) {
                                        String chatPartnerUsername = usernames.get(userIndex);
                                        if (!chatPartnerUsername.equals(loggedInUser.getUsername())) {
                                            chatManager.startChat(authManager.getUser(chatPartnerUsername));
                                        } else {
                                            System.out.println("You cannot chat with yourself.");
                                        }
                                    } else {
                                        System.out.println("Invalid selection.");
                                    }
                                }
                                case 2 -> {
                                    Map<String, List<String>> chats = loggedInUser.getChats();
                                    if (chats.isEmpty()) {
                                        System.out.println("No chats available.");
                                    } else {
                                        List<String> chatPartners = new ArrayList<>(chats.keySet());
                                        for (int i = 0; i < chatPartners.size(); i++) {
                                            System.out.println((i + 1) + ". " + chatPartners.get(i));
                                        }
                                        System.out.print("Continue chat by entering username number: ");
                                        int chatIndex = InputUtils.readIntegerInput() - 1;

                                        if (chatIndex >= 0 && chatIndex < chatPartners.size()) {
                                            String chatPartner = chatPartners.get(chatIndex);
                                            chatManager.displayChatHistory(chatPartner);
                                            chatManager.startChat(authManager.getUser(chatPartner));
                                        } else {
                                            System.out.println("Invalid selection.");
                                        }
                                    }
                                }
                                case 3 -> {
                                    authManager.logout();
                                    System.out.println("Logged out.");
                                    break;
                                }
                                default -> System.out.println("Invalid choice. Please try again.");
                            }
                        }
                    } else {
                        System.out.println("Invalid username or password.");
                    }
                }
                case 3 -> {
                    System.out.println("Exiting...");
                    return;
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }
}
