import java.util.*;

class User {
    String username, email, gender, password;
    int age;
    Set<String> friends = new HashSet<>();
    Set<String> friendRequests = new HashSet<>();

    User(String username, String email, String gender, int age, String password) {
        this.username = username;
        this.email = email;
        this.gender = gender;
        this.age = age;
        this.password = password;
    }

    void displayDetails() {
        System.out.println("Username: " + username);
        System.out.println("Email: " + email);
        System.out.println("Gender: " + gender);
        System.out.println("Age: " + age);
    }
}

class Validation {
    static boolean validateUserInput(String username, String email, String gender, int age, String password) {
        if (username == null || username.isEmpty()) {
            System.out.println("Username cannot be empty.");
            return false;
        }
        if(username.length()<3){
            System.out.println("Username must be at least 3 characters long.");
            return false;
        }
        if (email == null || !email.contains("@")) {
            System.out.println("Invalid email format.");
            return false;
        }
        if (!gender.equalsIgnoreCase("male") && !gender.equalsIgnoreCase("female")) {
            System.out.println("Gender must be either 'male' or 'female'.");
            return false;
        }
        if (age <= 0) {
            System.out.println("Age must be a positive number.");
            return false;
        }
        if (password == null || password.length() < 6) {
            System.out.println("Password must be at least 6 characters long.");
            return false;
        }
        return true;
    }
}

class UserManager {
    Map<String, User> users = new HashMap<>();

    boolean registerUser(String username, String email, String gender, int age, String password) {
        if (users.containsKey(username)) {
            System.out.println("Username already exists. Try again.");
            return false;
        }

        if (Validation.validateUserInput(username, email, gender, age, password)) {
            users.put(username, new User(username, email, gender, age, password));
            System.out.println("Registration successful!");
            return true;
        }
        return false;
    }

    User loginUser(String username, String password) {
        User user = users.get(username);
        if (user != null && user.password.equals(password)) {
            System.out.println("Login successful!");
            return user;
        } else {
            System.out.println("Invalid username or password. Try again.");
            return null;
        }
    }
}

class FriendRequestManager {
    static ChatManager chatManager = new ChatManager();

    void sendRequest(User sender, Map<String, User> users) {
        // Filter and display eligible users
        List<User> eligibleUsers = users.values().stream()
            .filter(u -> !u.username.equals(sender.username) &&
                         !sender.friends.contains(u.username) &&
                         !u.friendRequests.contains(sender.username))
            .toList();
    
        if (eligibleUsers.isEmpty()) {
            System.out.println("No users available to send a friend request.");
            return;
        }
    
        System.out.println("Users you can send a friend request to:");
        eligibleUsers.forEach(u -> System.out.println("- " + u.username));
    
        System.out.println("Enter the username of the user you want to send a friend request to:");
        Scanner scanner = new Scanner(System.in);
        String targetUsername = scanner.nextLine();
    
        User targetUser = users.get(targetUsername);
        if (targetUser != null && eligibleUsers.contains(targetUser)) {
            targetUser.displayDetails();
            System.out.println("Do you want to send a friend request to this user? (yes/no):");
            String confirmation = scanner.nextLine();
    
            if (confirmation.equalsIgnoreCase("yes")) {
                targetUser.friendRequests.add(sender.username);
                System.out.println("Friend request sent.");
            } else {
                System.out.println("Friend request not sent.");
            }
        } else {
            System.out.println("Invalid user or user not eligible for a friend request.");
        }
    }
    
    

    void viewAndHandleRequest(User user, Map<String, User> users) {
        if (user.friendRequests.isEmpty()) {
            System.out.println("No friend requests.");
            return;
        }
    
        System.out.println("Friend requests:");
        for (String requesterUsername : user.friendRequests) {
            System.out.println("- " + requesterUsername);
        }
    
        System.out.println("Enter the username of the user whose request you want to handle:");
        Scanner scanner = new Scanner(System.in);
        String choice = scanner.nextLine();
    
        if (user.friendRequests.contains(choice)) {
            User requester = users.get(choice);
            requester.displayDetails();
    
            System.out.println("Do you want to accept this friend request? (yes/no):");
            String decision = scanner.nextLine();
    
            if (decision.equalsIgnoreCase("yes")) {
                user.friends.add(choice);
                requester.friends.add(user.username);
                user.friendRequests.remove(choice);
    
                System.out.println("Friend request accepted.");
            } else if (decision.equalsIgnoreCase("no")) {
                user.friendRequests.remove(choice);
                System.out.println("Friend request rejected.");
            } else {
                System.out.println("Invalid input. Returning to main menu.");
            }
        } else {
            System.out.println("No such friend request found.");
        }
    }
    

    void rejectRequest(User user, Map<String, User> users) {
        if (user.friends.isEmpty()) {
            System.out.println("No friends to manage.");
            return;
        }
    
        System.out.println("Friends List:");
        user.friends.forEach(System.out::println);
    
        System.out.println("Enter the username of the friend you want to manage:");
        Scanner scanner = new Scanner(System.in);
        String username = scanner.nextLine();
    
        if (user.friends.contains(username)) {
            System.out.println("Do you want to block this user? (yes/no):");
            String confirmation = scanner.nextLine();
    
            if (confirmation.equalsIgnoreCase("yes")) {
                user.friends.remove(username);
                chatManager.chatHistories.remove(chatManager.getChatKey(user.username, username));
                System.out.println("User has been blocked. Chat history deleted and removed from friends list.");
            } else {
                System.out.println("No action taken.");
            }
        } else {
            System.out.println("No such friend found.");
        }
    }
}

class ChatManager {
    Map<String, List<String>> chatHistories = new HashMap<>();

    void startChat(User user, User friend) {
        String chatKey = getChatKey(user.username, friend.username);
        chatHistories.putIfAbsent(chatKey, new ArrayList<>());
    
        System.out.println("Chat started with " + friend.username + ". Type 'exit' to end chat.");
        System.out.println("Chat history:");
        for (String message : chatHistories.get(chatKey)) {
            System.out.println(message);
        }
    
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.print(user.username + ": ");
            String message = scanner.nextLine();
    
            if (message.equalsIgnoreCase("exit")) break;
    
            chatHistories.get(chatKey).add(user.username + ": " + message);
        }
    }
    

    String getChatKey(String user1, String user2) {
        return user1.compareTo(user2) < 0 ? user1 + "_" + user2 : user2 + "_" + user1;
    }
}

public class FriendChatApp {
    static UserManager userManager = new UserManager();
    static FriendRequestManager friendRequestManager = new FriendRequestManager();
    static ChatManager chatManager = new ChatManager();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("Welcome! Please select an option:\n1. Login\n2. Register\n3. Exit");
            System.out.print("Choose an Option: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1 -> login();
                case 2 -> register();
                case 3 -> {
                    System.out.println("Thank you for using the app!");
                    return;
                }
                default -> System.out.println("Invalid choice. Try again.");
            }
        }
    }

    static void register() {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter your username: ");
        String username = scanner.nextLine();
        System.out.print("Enter your email: ");
        String email = scanner.nextLine();
        System.out.print("Enter your gender (male/female): ");
        String gender = scanner.nextLine();
        System.out.print("Enter your age: ");
        int age = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Enter your password: ");
        String password = scanner.nextLine();

        userManager.registerUser(username, email, gender, age, password);
    }

    static void login() {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Enter your username:");
        String username = scanner.nextLine();
        System.out.println("Enter your password:");
        String password = scanner.nextLine();

        User user = userManager.loginUser(username, password);
        if (user != null) {
            userDashboard(user);
        }
    }

    static void userDashboard(User user) {
        Scanner scanner = new Scanner(System.in);
    
        while (true) {
            System.out.println("\nSelect an option:\n1. Send Request\n2. View and Handle Requests\n3. Reject Requests\n4. Start Chat\n5. Logout");
            System.out.print("Choose an Option: ");
            int choice = scanner.nextInt();
            scanner.nextLine();
    
            switch (choice) {
                  // Update in FriendRequestManager class, `sendRequest` method calls
                  case 1 -> {
                    friendRequestManager.sendRequest(user, userManager.users);
                }
                

                case 2 -> friendRequestManager.viewAndHandleRequest(user, userManager.users);
                case 3 -> friendRequestManager.rejectRequest(user, userManager.users);
                case 4 -> {
                    if (user.friends.isEmpty()) {
                        System.out.println("No friends yet.");
                        break;
                    }
                
                    System.out.println("Your friends:");
                    user.friends.forEach(friend -> System.out.println("- " + friend));
                
                    System.out.println("Enter the username of the friend to chat with:");
                    String friendUsername = scanner.nextLine();
                    User friend = userManager.users.get(friendUsername);
                    if (friend != null && user.friends.contains(friendUsername)) {
                        chatManager.startChat(user, friend);
                    } else {
                        System.out.println("Friend not found or not in your friend list.");
                    }
                }
                
                case 5 -> {
                    System.out.println("Logged out successfully!");
                    return;
                }
                default -> System.out.println("Invalid choice. Try again.");
            }
        }
    }
    
}

