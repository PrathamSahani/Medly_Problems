import java.util.*;

class User {
    public String name;
    public String email;
    public String gender;
    public int age;
    public String location;
    public String aadhaar;
    public String password;
    public String religion;
    public String highestEducation;
    public String profession;
    public boolean isBlocked;
    public List<String> follows;
    public List<String> followers;
    public List<String> likes;

    public User(String name, String email, String gender, int age, String location, String aadhaar, String password,
                String religion, String highestEducation, String profession) {
        this.name = name;
        this.email = email;
        this.gender = gender;
        this.age = age;
        this.location = location;
        this.aadhaar = aadhaar;
        this.password = password;
        this.religion = religion;
        this.highestEducation = highestEducation;
        this.profession = profession;
        this.isBlocked = false;
        this.follows = new ArrayList<>();
        this.followers = new ArrayList<>();
        this.likes = new ArrayList<>();
    }

    // Getters and Setters
    public String getEmail() { return email; }
    public String getName() { return name; }
    public boolean isBlocked() { return isBlocked; }
    public void setBlocked(boolean blocked) { isBlocked = blocked; }
    public void addFollower(String follower) { followers.add(follower); }
    public void addFollow(String follow) { follows.add(follow); }
    public void addLike(String like) { likes.add(like); }
    public String getDetails() {
        return String.format("Name: %s\nEmail: %s\nGender: %s\nAge: %d\nLocation: %s\nReligion: %s\nHighest Education: %s\nProfession: %s",
                name, email, gender, age, location, religion, highestEducation, profession);
    }
}

class Chat {
    public String matchEmail;
    public List<String> userMessages;
    public List<String> matchMessages;

    public Chat(String matchEmail) {
        this.matchEmail = matchEmail;
        this.userMessages = new ArrayList<>();
        this.matchMessages = new ArrayList<>();
    }

    public void addUserMessage(String message) {
        userMessages.add(message);
    }

    public void addMatchMessage(String message) {
        matchMessages.add(message);
    }

    public void displayChat(String userName, String matchName) {
        System.out.println("\nChat History with " + matchName + ":");
        for (int i = 0; i < Math.max(userMessages.size(), matchMessages.size()); i++) {
            if (i < userMessages.size()) {
                System.out.println(userName + ": " + userMessages.get(i));
            }
            if (i < matchMessages.size()) {
                System.out.println(matchName + ": " + matchMessages.get(i));
            }
        }
    }
}

class UserManager {
    public Map<String, User> users;

    public UserManager() {
        users = new HashMap<>();
    }

    public boolean registerUser(User user) {
        if (users.containsKey(user.getEmail())) {
            return false;
        }
        users.put(user.getEmail(), user);
        return true;
    }

    public User loginUser(String email, String password) {
        User user = users.get(email);
        return (user != null && user.password.equals(password)) ? user : null;
    }

    public Collection<User> getAllUsers() {
        return users.values();
    }

    public User getUserByEmail(String email) {
        return users.get(email);
    }
}

class ChatManager {
    public Map<String, Map<String, Chat>> chats;

    public ChatManager() {
        chats = new HashMap<>();
    }

    public void startChat(String userEmail, String matchEmail) {
        chats.computeIfAbsent(userEmail, k -> new HashMap<>()).putIfAbsent(matchEmail, new Chat(matchEmail));
        chats.computeIfAbsent(matchEmail, k -> new HashMap<>()).putIfAbsent(userEmail, new Chat(userEmail));
    }

    public Chat getChat(String userEmail, String matchEmail) {
        return chats.getOrDefault(userEmail, new HashMap<>()).get(matchEmail);
    }

    public Map<String, Chat> getUserChats(String userEmail) {
        return chats.getOrDefault(userEmail, new HashMap<>());
    }
}

// New Utility Class for Validations
class ValidationUtils {
    public static boolean isValidEmail(String email) {
        return email.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$");
    }

    public static boolean isValidPassword(String password) {
        return password.length() >= 6 && password.matches(".*\\d.*") && password.matches(".*[A-Za-z].*");
    }

    public static boolean isValidAge(int age) {
        return age >= 18 && age <= 100;
    }

    public static boolean isValidAadhaar(String aadhaar) {
        return aadhaar.matches("\\d{12}");
    }

    public static boolean isNotEmpty(String input) {
        return input != null && !input.trim().isEmpty();
    }
}


public class Matrimony {
    public final Scanner scanner = new Scanner(System.in);
    public final UserManager userManager = new UserManager();
    public final ChatManager chatManager = new ChatManager();
    public User loggedInUser = null;

    public void start() {
        while (true) {
            System.out.println("\n--- Matrimony App ---");
            System.out.println("1. Login\n2. Register\n3. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine();
            switch (choice) {
                case 1 -> login();
                case 2 -> register();
                case 3 -> {
                    System.out.println("Exiting the application. Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid option. Please try again.");
            }
        }
    }

    public void register() {
        System.out.print("Enter Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Email: ");
        String email = scanner.nextLine();
        if (!ValidationUtils.isValidEmail(email)) {
            System.out.println("Invalid email format.");
            return;
        }
        System.out.print("Enter Gender: ");
        String gender = scanner.nextLine();
        System.out.print("Enter Age: ");
        int age = scanner.nextInt();
        if (!ValidationUtils.isValidAge(age)) {
            System.out.println("Age must be between 18 and 100.");
            return;
        }
    
        scanner.nextLine();
        System.out.print("Enter Location: ");
        String location = scanner.nextLine();
        if (!ValidationUtils.isNotEmpty(location)) {
            System.out.println("Location cannot be empty.");
            return;
        }
        System.out.print("Enter Aadhaar Number: ");
        String aadhaar = scanner.nextLine();
        if (!ValidationUtils.isValidAadhaar(aadhaar)) {
            System.out.println("Aadhaar number must be 12 digits.");
            return;
        }
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();
        if (!ValidationUtils.isValidPassword(password)) {
            System.out.println("Password must be at least 6 characters, with at least one letter and one digit.");
            return;
        }
        System.out.print("Enter Religion: ");
        String religion = scanner.nextLine();
        System.out.print("Enter Highest Education: ");
        String highestEducation = scanner.nextLine();
        System.out.print("Enter Profession: ");
        String profession = scanner.nextLine();

        User user = new User(name, email, gender, age, location, aadhaar, password, religion, highestEducation, profession);
        if (userManager.registerUser(user)) {
            System.out.println("Registration successful!");
        } else {
            System.out.println("User already exists with this email.");
        }
    }

    public void login() {
        System.out.print("Enter Email: ");
        String email = scanner.nextLine();
        if (!ValidationUtils.isValidEmail(email)) {
            System.out.println("Invalid email format.");
            return;
        }
    
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        loggedInUser = userManager.loginUser(email, password);
        if (loggedInUser != null) {
            System.out.println("Login successful! Welcome, " + loggedInUser.getName() + "!");
            afterLogin();
        } else {
            System.out.println("Invalid email or password. Please try again.");
        }
    }

    public void afterLogin() {
        while (true) {
            System.out.println("\n--- User Menu ---");
            System.out.println("1. View Profile\n2. Your Match\n3. Chat with Matches\n4. Report User\n5. Logout");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine();
            switch (choice) {
                case 1 -> viewProfile();
                case 2 -> yourMatch();
                case 3 -> chatWithMatches();
                case 4 -> reportUser();
                case 5 -> {
                    loggedInUser = null;
                    System.out.println("Logged out successfully.");
                    return;
                }
                default -> System.out.println("Invalid option. Please try again.");
            }
        }
    }

    public void reportUser() {
        System.out.println("\n--- Report User ---");
        Map<String, Chat> userChats = chatManager.getUserChats(loggedInUser.getEmail());

        List<String> matchEmails = new ArrayList<>(userChats.keySet());
        for (int i = 0; i < matchEmails.size(); i++) {
            User user = userManager.getUserByEmail(matchEmails.get(i));
            System.out.println((i + 1) + ". " + user.getName() + " (" + user.age + ")" +
                    (user.isBlocked() ? " - Blocked" : ""));
        }

        System.out.print("Enter the number to report/block or 0 to go back: ");
        int choice = scanner.nextInt();
        scanner.nextLine();
        if (choice > 0 && choice <= matchEmails.size()) {
            String matchEmail = matchEmails.get(choice - 1);
            User match = userManager.getUserByEmail(matchEmail);

            if (match.isBlocked()) {
                System.out.print("This user is blocked. Do you want to unblock them? (yes/no): ");
                String unblockChoice = scanner.nextLine();
                if (unblockChoice.equalsIgnoreCase("yes")) {
                    match.setBlocked(false);
                    System.out.println(match.getName() + " has been unblocked.");
                }
            } else {
                System.out.println("\n--- User Details ---");
                System.out.println(match.getDetails());

                System.out.print("Do you want to block this user? (yes/no): ");
                String blockChoice = scanner.nextLine();
                if (blockChoice.equalsIgnoreCase("yes")) {
                    match.setBlocked(true);
                    System.out.println(match.getName() + " has been blocked.");
                }
            }
        }
    }

    public void viewProfile() {
        System.out.println("\n--- Your Profile ---");
        System.out.println(loggedInUser.getDetails());
        System.out.println("Followed Users: " + loggedInUser.follows.size());
        System.out.println("Followers: " + loggedInUser.followers.size());
        System.out.println("Likes: " + loggedInUser.likes.size());

        System.out.print("Do you want to see detailed lists of Follows, Followers, and Likes? (yes/no): ");
        String choice1 = scanner.nextLine();
        if (choice1.equalsIgnoreCase("yes")) {
            System.out.println("Follows: " + String.join(", ", loggedInUser.follows));
            System.out.println("Followers: " + String.join(", ", loggedInUser.followers));
            System.out.println("Likes: " + String.join(", ", loggedInUser.likes));
        }

        System.out.print("Do you want to edit your details? (yes/no): ");
        String choice = scanner.nextLine();
        if (choice.equalsIgnoreCase("yes")) {
            System.out.print("Enter new Email (or press Enter to skip): ");
            String email = scanner.nextLine();
            if (!email.isEmpty()) {
                if (!ValidationUtils.isValidEmail(email)) {
                    System.out.println("Invalid email format. Update skipped.");
                } else {
                    loggedInUser.email = email;
                }
            }

            System.out.print("Enter new Location (or press Enter to skip): ");
            String location = scanner.nextLine();
            if (!location.isEmpty()) loggedInUser.location = location;

            System.out.print("Enter new Password (or press Enter to skip): ");
            String password = scanner.nextLine();
            if (!password.isEmpty()) {
                if (!ValidationUtils.isValidPassword(password)) {
                    System.out.println("Password must be at least 6 characters, with at least one letter and one digit. Update skipped.");
                } else {
                    loggedInUser.password = password;
                }
            }
            System.out.println("Profile updated successfully!");
        }
    }
    public void yourMatch() {
        System.out.println("\n--- Your Match ---");
        System.out.print("Do you want to apply filters? (yes/no): ");
        String filterChoice = scanner.nextLine();

        List<User> matchList = new ArrayList<>(userManager.getAllUsers());
        if (filterChoice.equalsIgnoreCase("yes")) {
            System.out.print("Enter maximum age: ");
            int maxAge = scanner.nextInt();
            scanner.nextLine();
            System.out.print("Enter location: ");
            String locationFilter = scanner.nextLine();

            matchList.removeIf(user -> user.age > maxAge || !user.location.equalsIgnoreCase(locationFilter));
        }

        for (int i = 0; i < matchList.size(); i++) {
            User user = matchList.get(i);
            if (!user.getEmail().equals(loggedInUser.getEmail())) {
                if (user.isBlocked() || loggedInUser.isBlocked) {
                    System.out.println((i + 1) + ". " + user.getName() + " (" + user.age + ") - This user is blocked.");
                } else {
                    System.out.println((i + 1) + ". " + user.getName() + " (" + user.age + ")");
                }
            }
        }

        System.out.print("Enter the number to view details or 0 to go back: ");
        int choice = scanner.nextInt();
        scanner.nextLine();
        if (choice > 0 && choice <= matchList.size()) {
            User selectedUser = matchList.get(choice - 1);

            // Prevent chatting with oneself
            if (selectedUser.getEmail().equals(loggedInUser.getEmail())) {
                System.out.println("You cannot start a chat with yourself.");
                return;
            }

            if (selectedUser.isBlocked() || loggedInUser.isBlocked) {
                System.out.println("This user is blocked. You cannot see their details.");
                return;
            }

            System.out.println("\n--- User Details ---");
            System.out.println(selectedUser.getDetails());

            System.out.print("Do you want to follow this user? (yes/no): ");
            String followChoice = scanner.nextLine();
            if (followChoice.equalsIgnoreCase("yes")) {
                loggedInUser.addFollow(selectedUser.getName());
                selectedUser.addFollower(loggedInUser.getName());
                System.out.println("You are now following " + selectedUser.getName() + ".");
            }

            System.out.print("Do you want to like this user? (yes/no): ");
            String likeChoice = scanner.nextLine();
            if (likeChoice.equalsIgnoreCase("yes")) {
                loggedInUser.addLike(selectedUser.getName());
                System.out.println("You liked " + selectedUser.getName() + ".");
            }

            System.out.print("Do you want to start a chat with this user? (yes/no): ");
            String startChat = scanner.nextLine();
            if (startChat.equalsIgnoreCase("yes")) {
                chatManager.startChat(loggedInUser.getEmail(), selectedUser.getEmail());
                System.out.println("Chat started with " + selectedUser.getName() + ".");
            }
        }
    }

    public void chatWithMatches() {
        System.out.println("\n--- Chat with Matches ---");
        Map<String, Chat> userChats = chatManager.getUserChats(loggedInUser.getEmail());
        if (userChats.isEmpty()) {
            System.out.println("No chats found.");
            return;
        }

        List<String> matchEmails = new ArrayList<>(userChats.keySet());
        for (int i = 0; i < matchEmails.size(); i++) {
            User user = userManager.getUserByEmail(matchEmails.get(i));
            if (user.isBlocked() || loggedInUser.isBlocked) {
                System.out.println((i + 1) + ". " + user.getName() + " (" + user.age + ") - This user is blocked.");
            } else {
                System.out.println((i + 1) + ". " + user.getName() + " (" + user.age + ")");
            }
        }

        System.out.print("Enter the number to chat or 0 to go back: ");
        int choice = scanner.nextInt();
        scanner.nextLine();
        if (choice > 0 && choice <= matchEmails.size()) {
            String matchEmail = matchEmails.get(choice - 1);
            User match = userManager.getUserByEmail(matchEmail);
            if (match.isBlocked() || loggedInUser.isBlocked) {
                System.out.println("This user is blocked. You cannot chat with them.");
                return;
            }

            Chat chat = userChats.get(matchEmail);
            chat.displayChat(loggedInUser.getName(), match.getName());
            while (true) {
                System.out.print(loggedInUser.getName() + ": ");
                String message = scanner.nextLine();
                if (message.equalsIgnoreCase("exit")) break;
                chat.addUserMessage(message);
                chatManager.getChat(matchEmail, loggedInUser.getEmail()).addMatchMessage(message);
            }
        }
    }

    public static void main(String[] args) {
        Matrimony app = new Matrimony();
        app.start();
    }
}
