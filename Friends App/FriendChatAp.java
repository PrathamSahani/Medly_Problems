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

public class FriendChatAp {

    static Map<String, User> users = new HashMap<>(); // Stores registered users
    static Map<String, List<String>> chatHistories = new HashMap<>(); // Shared chat histories
    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("Welcome! Please select an option:\n1. Login\n2. Register\n3. Exit");
            System.out.print("Choose an Option: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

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
        System.out.println("Enter your username:");
        String username = scanner.nextLine();
        if (users.containsKey(username)) {
            System.out.println("Username already exists. Try again.");
            return;
        }

        System.out.println("Enter your email:");
        String email = scanner.nextLine();
        System.out.println("Enter your gender (male/female):");
        String gender = scanner.nextLine();
        System.out.println("Enter your age:");
        int age = scanner.nextInt();
        scanner.nextLine(); // Consume newline
        System.out.println("Enter your password:");
        String password = scanner.nextLine();

        users.put(username, new User(username, email, gender, age, password));
        System.out.println("Registration successful!");
    }

    static void login() {
        System.out.println("Enter your username:");
        String username = scanner.nextLine();
        System.out.println("Enter your password:");
        String password = scanner.nextLine();

        User user = users.get(username);
        if (user != null && user.password.equals(password)) {
            System.out.println("Login successful!");
            userDashboard(user);
        } else {
            System.out.println("Invalid username or password. Try again.");
        }
    }
    static void userDashboard(User user) {
        while (true) {
            System.out.println("\nSelect an option:\n1. Send Request\n2. All Friends\n3. Accept Requests\n4. Reject Requests\n5. Start Chat\n6. Logout");
            System.out.print("Choose an Option: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline
    
            switch (choice) {
                case 1 -> sendRequest(user);
                case 2 -> viewFriends(user);
                case 3 -> acceptRequests(user);
                case 4 -> rejectRequest(user);
                case 5 -> startChat(user);
                case 6 -> {
                    System.out.println("Logged out successfully!");
                    return;
                }
                default -> System.out.println("Invalid choice. Try again.");
            }
        }
    }

    
    static void sendRequest(User user) {
        System.out.println("Available users for friend request:");
        
        // Filter out the logged-in user, their friends, and users who already have a pending request
        boolean availableUsersFound = false;
        for (String username : users.keySet()) {
            if (!username.equals(user.username) && !user.friends.contains(username) && !user.friendRequests.contains(username)) {
                System.out.println("- " + username);
                availableUsersFound = true;
            }
        }
    
        // If no users are available for a request
        if (!availableUsersFound) {
            System.out.println("No available users to send a request to.");
            return;
        }
    
        System.out.println("Enter the username to send a friend request or 'cancel' to cancel:");
        String targetUsername = scanner.nextLine();
    
        if (targetUsername.equalsIgnoreCase("cancel")) return;
    
        if (!users.containsKey(targetUsername)) {
            System.out.println("User not found. Try again.");
            return;
        }
    
        if (user.friends.contains(targetUsername)) {
            System.out.println("You are already friends with this user.");
            return;
        }
    
        User targetUser = users.get(targetUsername);
        targetUser.displayDetails();
    
        System.out.println("Do you want to send a friend request to this user? (yes/no):");
        String confirmation = scanner.nextLine();
    
        if (confirmation.equalsIgnoreCase("yes")) {
            targetUser.friendRequests.add(user.username);
            System.out.println("Friend request sent!");
        } else {
            System.out.println("Friend request not sent.");
        }
    }
    static void rejectRequest(User user) {
        if (user.friendRequests.isEmpty()) {
            System.out.println("No friend requests to reject.");
            return;
        }
    
        System.out.println("Friend requests:");
        for (String requester : user.friendRequests) {
            System.out.println("- " + requester);
        }
    
        System.out.println("Enter the username to reject the request or 'cancel' to cancel:");
        String requesterUsername = scanner.nextLine();
    
        if (requesterUsername.equalsIgnoreCase("cancel")) return;
    
        if (!user.friendRequests.contains(requesterUsername)) {
            System.out.println("Invalid request. Try again.");
            return;
        }
        User requester = users.get(requesterUsername);
        requester.displayDetails();
    
        System.out.println("Do you want to reject the friend request from this user? (yes/no):");
        String confirmation = scanner.nextLine();
    
        if (confirmation.equalsIgnoreCase("yes")) {
            user.friendRequests.remove(requesterUsername);
    
            // Remove any existing chat history
            String chatKey = getChatKey(user.username, requesterUsername);
            chatHistories.remove(chatKey);
    
            // Ensure no friendship exists
            user.friends.remove(requesterUsername);
            if (requester != null) {
                requester.friends.remove(user.username);
            }
    
            System.out.println("Friend request rejected, and any chat or friendship removed.");
        } else {
            System.out.println("Friend request not rejected.");
        }
    }
    
    static void acceptRequests(User user) {
        if (user.friendRequests.isEmpty()) {
            System.out.println("No friend requests.");
            return;
        }

        System.out.println("Friend requests:");
        for (String requester : user.friendRequests) {
            System.out.println("- " + requester);
        }

        System.out.println("Enter the username to accept the request or 'cancel' to cancel:");
        String requesterUsername = scanner.nextLine();

        if (requesterUsername.equalsIgnoreCase("cancel")) return;

        if (!user.friendRequests.contains(requesterUsername)) {
            System.out.println("Invalid request. Try again.");
            return;
        }

        User requester = users.get(requesterUsername);
        requester.displayDetails();

        System.out.println("Do you want to accept the friend request from this user? (yes/no):");
        String confirmation = scanner.nextLine();

        if (confirmation.equalsIgnoreCase("yes")) {
            user.friends.add(requesterUsername);
            requester.friends.add(user.username);
            user.friendRequests.remove(requesterUsername);

            // Initialize chat history
            String chatKey = getChatKey(user.username, requesterUsername);
            chatHistories.putIfAbsent(chatKey, new ArrayList<>());

            System.out.println("Friend request accepted!");
        } else {
            System.out.println("Friend request not accepted.");
        }
    }

    static void viewFriends(User user) {
        if (user.friends.isEmpty()) {
            System.out.println("No friends.");
            return;
        }

        System.out.println("Your friends:");
        for (String friend : user.friends) {
            System.out.println("- " + friend);
        }

        System.out.println("Enter the username of a friend to view details or 'cancel' to cancel:");
        String friendUsername = scanner.nextLine();

        if (friendUsername.equalsIgnoreCase("cancel")) return;

        if (!user.friends.contains(friendUsername)) {
            System.out.println("Invalid friend. Try again.");
            return;
        }

        User friend = users.get(friendUsername);
        friend.displayDetails();

        System.out.println("Are you sure you want to remove " + friendUsername + " from your friends? (yes/no):");
        String confirmation = scanner.nextLine();
    
        if (confirmation.equalsIgnoreCase("yes")) {
            user.friends.remove(friendUsername);
            // User friend = users.get(friendUsername);
            if (friend != null) {
                friend.friends.remove(user.username);
            }
            String chatKey = getChatKey(user.username, friendUsername);
            chatHistories.remove(chatKey);
            System.out.println(friendUsername + " has been removed from your friends.");
        } else {
            System.out.println("Friend not removed.");
        }
    }

    static void startChat(User user) {
        if (user.friends.isEmpty()) {
            System.out.println("No friends to chat with.");
            return;
        }

        System.out.println("Your friends:");
        for (String friend : user.friends) {
            System.out.println("- " + friend);
        }

        System.out.println("Enter the username of the friend to chat with or 'cancel' to cancel:");
        String friendUsername = scanner.nextLine();

        if (friendUsername.equalsIgnoreCase("cancel")) return;

        if (!user.friends.contains(friendUsername)) {
            System.out.println("Invalid friend. Try again.");
            return;
        }

        String chatKey = getChatKey(user.username, friendUsername);
        List<String> chatHistory = chatHistories.get(chatKey);

        System.out.println("Chat started with " + friendUsername + ". Type 'exit' to end chat.");
        System.out.println("Chat History:");
        if (chatHistory != null) {
            for (String msg : chatHistory) {
                System.out.println(msg);
            }
        }

        while (true) {
            System.out.print(user.username + ": ");
            String message = scanner.nextLine();

            if (message.equalsIgnoreCase("exit")) break;

            String formattedMessage = user.username + ": " + message;
            chatHistories.get(chatKey).add(formattedMessage);
        }
    }

    static String getChatKey(String user1, String user2) {
        return user1.compareTo(user2) < 0 ? user1 + "_" + user2 : user2 + "_" + user1;
    }
}
