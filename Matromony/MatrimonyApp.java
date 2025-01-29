import java.util.*;

class User {
    String name, email, gender, location, aadhaar, password, religion, highestEducation, profession;
    int age;
    boolean isBlocked;
    List<String> follows;
    List<String> followers;
    List<String> likes;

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
}

class Chat {
    String matchEmail;
    List<String> userMessages;
    List<String> matchMessages;

    Chat(String matchEmail) {
        this.matchEmail = matchEmail;
        this.userMessages = new ArrayList<>();
        this.matchMessages = new ArrayList<>();
    }

    void addUserMessage(String message) {
        userMessages.add(message);
    }

    void addMatchMessage(String message) {
        matchMessages.add(message);
    }

    void displayChat(String userName, String matchName) {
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

public class MatrimonyApp {
    private final Scanner scanner = new Scanner(System.in);
    private final Map<String, User> users = new HashMap<>();
    private final Map<String, Map<String, Chat>> chats = new HashMap<>();
    private User loggedInUser = null;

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

    private void register() {
        System.out.print("Enter Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Email: ");
        String email = scanner.nextLine();
        System.out.print("Enter Gender: ");
        String gender = scanner.nextLine();
        System.out.print("Enter Age: ");
        int age = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Enter Location: ");
        String location = scanner.nextLine();
        System.out.print("Enter Aadhaar Number: ");
        String aadhaar = scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();
        System.out.print("Enter Religion: ");
        String religion = scanner.nextLine();
        System.out.print("Enter Highest Education: ");
        String highestEducation = scanner.nextLine();
        System.out.print("Enter Profession: ");
        String profession = scanner.nextLine();

        if (users.containsKey(email)) {
            System.out.println("User already exists with this email.");
            return;
        }

        User user = new User(name, email, gender, age, location, aadhaar, password, religion, highestEducation, profession);
        users.put(email, user);
        System.out.println("Registration successful!");
    }

    private void login() {
        System.out.print("Enter Email: ");
        String email = scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        User user = users.get(email);
        if (user != null && user.password.equals(password)) {
            loggedInUser = user;
            System.out.println("Login successful! Welcome, " + loggedInUser.name + "!");
            afterLogin();
        } else {
            System.out.println("Invalid email or password. Please try again.");
        }
    }

    private void afterLogin() {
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

    private void reportUser() {
        System.out.println("\n--- Report User ---");
        Map<String, Chat> userChats = chats.getOrDefault(loggedInUser.email, new HashMap<>());
    

        List<String> matchEmails = new ArrayList<>(userChats.keySet());
        for (int i = 0; i < matchEmails.size(); i++) {
            User user = users.get(matchEmails.get(i));
            System.out.println((i + 1) + ". " + user.name + " (" + user.age + ")" +
                    (user.isBlocked ? " - Blocked" : ""));
        }
    
        System.out.print("Enter the number to report/block or 0 to go back: ");
        int choice = scanner.nextInt();
        scanner.nextLine();
        if (choice > 0 && choice <= matchEmails.size()) {
            String matchEmail = matchEmails.get(choice - 1);
            User match = users.get(matchEmail);
    
            if (match.isBlocked) {
                System.out.print("This user is blocked. Do you want to unblock them? (yes/no): ");
                String unblockChoice = scanner.nextLine();
                if (unblockChoice.equalsIgnoreCase("yes")) {
                    match.isBlocked = false;
                    System.out.println(match.name + " has been unblocked.");
                }
            } else {
                System.out.println("\n--- User Details ---");
                System.out.println("Name: " + match.name);
                System.out.println("Email: " + match.email);
                System.out.println("Gender: " + match.gender);
                System.out.println("Age: " + match.age);
                System.out.println("Location: " + match.location);
                System.out.println("Religion: " + match.religion);
                System.out.println("Highest Education: " + match.highestEducation);
                System.out.println("Profession: " + match.profession);
    
                System.out.print("Do you want to block this user? (yes/no): ");
                String blockChoice = scanner.nextLine();
                if (blockChoice.equalsIgnoreCase("yes")) {
                    match.isBlocked = true;
                    System.out.println(match.name + " has been blocked.");
                }
            }
        }
    }
    private void viewProfile() {
        System.out.println("\n--- Your Profile ---");
        System.out.println("Name: " + loggedInUser.name);
        System.out.println("Email: " + loggedInUser.email);
        System.out.println("Gender: " + loggedInUser.gender);
        System.out.println("Age: " + loggedInUser.age);
        System.out.println("Location: " + loggedInUser.location);
        System.out.println("Aadhaar: " + loggedInUser.aadhaar);
        System.out.println("Religion: " + loggedInUser.religion);
        System.out.println("Highest Education: " + loggedInUser.highestEducation);
        System.out.println("Profession: " + loggedInUser.profession);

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
            if (!email.isEmpty()) loggedInUser.email = email;

            System.out.print("Enter new Location (or press Enter to skip): ");
            String location = scanner.nextLine();
            if (!location.isEmpty()) loggedInUser.location = location;

            System.out.print("Enter new Password (or press Enter to skip): ");
            String password = scanner.nextLine();
            if (!password.isEmpty()) loggedInUser.password = password;

            System.out.println("Profile updated successfully!");
        }
    }

    private void yourMatch() {
        System.out.println("\n--- Your Match ---");
        System.out.print("Do you want to apply filters? (yes/no): ");
        String filterChoice = scanner.nextLine();
    
        List<User> matchList = new ArrayList<>(users.values());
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
            if (!user.email.equals(loggedInUser.email)) {
                if (user.isBlocked || loggedInUser.isBlocked) {
                    System.out.println((i + 1) + ". " + user.name + " (" + user.age + ") - This user is blocked.");
                } else {
                    System.out.println((i + 1) + ". " + user.name + " (" + user.age + ")");
                }
            }
        }
    
        System.out.print("Enter the number to view details or 0 to go back: ");
        int choice = scanner.nextInt();
        scanner.nextLine();
        if (choice > 0 && choice <= matchList.size()) {
            User selectedUser = matchList.get(choice - 1);
    
            // Prevent chatting with oneself
            if (selectedUser.email.equals(loggedInUser.email)) {
                System.out.println("You cannot start a chat with yourself.");
                return;
            }
    
            if (selectedUser.isBlocked || loggedInUser.isBlocked) {
                System.out.println("This user is blocked. You cannot see their details.");
                return;
            }
    
            System.out.println("\n--- User Details ---");
            System.out.println("Name: " + selectedUser.name);
            System.out.println("Email: " + selectedUser.email);
            System.out.println("Gender: " + selectedUser.gender);
            System.out.println("Age: " + selectedUser.age);
            System.out.println("Location: " + selectedUser.location);
            System.out.println("Religion: " + selectedUser.religion);
            System.out.println("Highest Education: " + selectedUser.highestEducation);
            System.out.println("Profession: " + selectedUser.profession);

            System.out.print("Do you want to follow this user? (yes/no): ");
            String followChoice = scanner.nextLine();
            if (followChoice.equalsIgnoreCase("yes")) {
                loggedInUser.follows.add(selectedUser.name);
                selectedUser.followers.add(loggedInUser.name);
                System.out.println("You are now following " + selectedUser.name + ".");
            }

            System.out.print("Do you want to like this user? (yes/no): ");
            String likeChoice = scanner.nextLine();
            if (likeChoice.equalsIgnoreCase("yes")) {
                loggedInUser.likes.add(selectedUser.name);
                System.out.println("You liked " + selectedUser.name + ".");
            }
    
            System.out.print("Do you want to start a chat with this user? (yes/no): ");
            String startChat = scanner.nextLine();
            if (startChat.equalsIgnoreCase("yes")) {
                // Check if chat already started
                if (chats.containsKey(loggedInUser.email) &&
                        chats.get(loggedInUser.email).containsKey(selectedUser.email)) {
                    System.out.println("Chat already started with " + selectedUser.name + ".");
                } else {
                    chats.computeIfAbsent(loggedInUser.email, k -> new HashMap<>())
                            .putIfAbsent(selectedUser.email, new Chat(selectedUser.email));
                    chats.computeIfAbsent(selectedUser.email, k -> new HashMap<>())
                            .putIfAbsent(loggedInUser.email, new Chat(loggedInUser.email));
                    System.out.println("Chat started with " + selectedUser.name + ".");
                }
            }
        }
    }
    private void chatWithMatches() {
        System.out.println("\n--- Chat with Matches ---");
        Map<String, Chat> userChats = chats.getOrDefault(loggedInUser.email, new HashMap<>());
        if (userChats.isEmpty()) {
            System.out.println("No chats found.");
            return;
        }
    
        List<String> matchEmails = new ArrayList<>(userChats.keySet());
        for (int i = 0; i < matchEmails.size(); i++) {
            User user = users.get(matchEmails.get(i));
            if (user.isBlocked || loggedInUser.isBlocked) {
                System.out.println((i + 1) + ". " + user.name + " (" + user.age + ") - This user is blocked.");
            } else {
                System.out.println((i + 1) + ". " + user.name + " (" + user.age + ")");
            }
        }
    
        System.out.print("Enter the number to chat or 0 to go back: ");
        int choice = scanner.nextInt();
        scanner.nextLine();
        if (choice > 0 && choice <= matchEmails.size()) {
            String matchEmail = matchEmails.get(choice - 1);
            User match = users.get(matchEmail);
            if (match.isBlocked || loggedInUser.isBlocked) {
                System.out.println("This user is blocked. You cannot chat with them.");
                return;
            }
    
            Chat chat = userChats.get(matchEmail);
            chat.displayChat(loggedInUser.name, match.name);
            while (true) {
                System.out.print(loggedInUser.name + ": ");
                String message = scanner.nextLine();
                if (message.equalsIgnoreCase("exit")) break;
                chat.addUserMessage(message);
                chats.get(matchEmail).get(loggedInUser.email).addMatchMessage(message);
            }
        }
    }
    public static void main(String[] args) {
        MatrimonyApp app = new MatrimonyApp();
        app.start();
    }
}



