// Main application class
import java.util.*;

public class FacebookApp {
    public static void main(String[] args) {
        AppContext appContext = new AppContext();
        MenuManager menuManager = new MenuManager(appContext);

        while (true) {
            menuManager.displayMainMenu();
        }
    }
}

// AppContext: Shared application state
class AppContext {
    Scanner scanner = new Scanner(System.in);
    List<User> users = new ArrayList<>();
    User loggedInUser = null;
}

// MenuManager: Handles menu operations
class MenuManager {
    private final AppContext appContext;

    public MenuManager(AppContext appContext) {
        this.appContext = appContext;
    }

    public void displayMainMenu() {
        System.out.println("\n--- Facebook App ---");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("3. Exit");
        System.out.print("Choose an option: ");

        try {
            int choice = appContext.scanner.nextInt();
            appContext.scanner.nextLine();

            switch (choice) {
                case 1 -> AuthManager.login(appContext);
                case 2 -> AuthManager.register(appContext);
                case 3 -> exitApp();
                default -> System.out.println("Invalid choice! Please try again.");
            }
        } catch (InputMismatchException e) {
            System.out.println("Invalid input! Please enter a number.");
            appContext.scanner.nextLine();
        }
    }

    private void exitApp() {
        System.out.println("Exiting... Goodbye!");
        appContext.scanner.close();
        System.exit(0);
    }
}

// AuthManager: Handles authentication logic
class AuthManager {
    public static void login(AppContext appContext) {
        System.out.print("Enter email: ");
        String email = appContext.scanner.nextLine().toLowerCase();
        System.out.print("Enter password: ");
        String password = appContext.scanner.nextLine();

        appContext.loggedInUser = appContext.users.stream()
            .filter(user -> user.email.equals(email) && user.password.equals(password))
            .findFirst()
            .orElse(null);

        if (appContext.loggedInUser != null) {
            System.out.println("\nLogin successful! Welcome, " + appContext.loggedInUser.username + "!");
            DashboardManager.showDashboard(appContext);
        } else {
            System.out.println("Invalid email or password! Please try again.");
        }
    }

    public static void register(AppContext appContext) {
        System.out.print("Enter username: ");
        String username = appContext.scanner.nextLine();
        System.out.print("Enter email: ");
        String email = appContext.scanner.nextLine();
        System.out.print("Enter password: ");
        String password = appContext.scanner.nextLine();

        if (!ValidationUtils.isValidEmail(email)) {
            System.out.println("Invalid email format.");
            return;
        }

        if (!ValidationUtils.isValidPassword(password)) {
            System.out.println("Password must be at least 8 characters long.");
            return;
        }

        if (appContext.users.stream().anyMatch(user -> user.email.equalsIgnoreCase(email))) {
            System.out.println("Email is already registered.");
            return;
        }

        if (appContext.users.stream().anyMatch(user -> user.username.equalsIgnoreCase(username))) {
            System.out.println("Username is already taken.");
            return;
        }

        appContext.users.add(new User(username, email.toLowerCase(), password));
        System.out.println("Registration successful! You can now log in.");
    }
}

// DashboardManager: Manages user dashboard operations
class DashboardManager {
    public static void showDashboard(AppContext appContext) {
        while (appContext.loggedInUser != null) {
            System.out.println("\n--- Dashboard ---");
            System.out.println("1. View Profile");
            System.out.println("2. Create Post");
            System.out.println("3. Edit Post");
            System.out.println("4. Delete Post");
            System.out.println("5. Draft Posts");
            System.out.println("6. All Posts");
            System.out.println("7. Logout");
            System.out.print("Choose an option: ");

            int choice = appContext.scanner.nextInt();
            appContext.scanner.nextLine();

            switch (choice) {
                case 1 -> UserProfileManager.viewProfile(appContext);
                case 2 -> PostManager.createPost(appContext);
                case 3 -> PostManager.editPost(appContext);
                case 4 -> PostManager.deletePost(appContext);
                case 5 -> PostManager.viewDraftPosts(appContext);
                case 6 -> PostManager.viewAllPosts(appContext);
                case 7 -> {
                    appContext.loggedInUser = null;
                    System.out.println("Logged out successfully!");
                }
                default -> System.out.println("Invalid choice! Please try again.");
            }
        }
    }
}

// UserProfileManager: Handles user profile operations
class UserProfileManager {
    public static void viewProfile(AppContext appContext) {
        User user = appContext.loggedInUser;

        System.out.println("\n--- Profile ---");
        System.out.println("Username: " + user.username);
        System.out.println("Email: " + user.email);
        System.out.println("Followers: " + user.followers.size());
        System.out.println("Following: " + user.following.size());
        System.out.println("Posts: " + user.posts.size());

        System.out.print("Do you want to see all details? (yes/no): ");
        if (appContext.scanner.nextLine().equalsIgnoreCase("yes")) {
            System.out.println("\nFollowers: " + user.followers.stream().map(f -> f.username).toList());
            System.out.println("Following: " + user.following.stream().map(f -> f.username).toList());
            System.out.println("Posts: " + user.posts.stream().map(p -> p.title).toList());
        }
    }
}

// PostManager: Handles post-related operations
class PostManager {
    public static void createPost(AppContext appContext) {
        System.out.print("Enter post title: ");
        String title = appContext.scanner.nextLine();
        System.out.print("Enter post description: ");
        String description = appContext.scanner.nextLine();
        System.out.print("Save as draft? (yes/no): ");
        boolean isDraft = appContext.scanner.nextLine().equalsIgnoreCase("yes");

        if (title.isEmpty() || description.isEmpty()) {
            System.out.println("Title or description cannot be empty.");
            return;
        }

        appContext.loggedInUser.posts.add(new Post(title, description, isDraft, appContext.loggedInUser));
        System.out.println("Post created successfully!");
    }

    public static void editPost(AppContext appContext) {
        List<Post> posts = appContext.loggedInUser.posts;
        if (posts.isEmpty()) {
            System.out.println("You have no posts to edit.");
            return;
        }

        ConsoleInputHelper.displayPosts(posts);
        System.out.print("Enter the post number to edit: ");
        int postNumber = appContext.scanner.nextInt();
        appContext.scanner.nextLine();

        if (!ValidationUtils.isValidIndex(postNumber, posts.size())) {
            System.out.println("Invalid post number.");
            return;
        }

        Post post = posts.get(postNumber - 1);
        System.out.print("Enter new title: ");
        post.title = appContext.scanner.nextLine();
        System.out.print("Enter new description: ");
        post.description = appContext.scanner.nextLine();
        System.out.print("Do you want to save as draft? (yes/no): ");
        post.isDraft = appContext.scanner.nextLine().equalsIgnoreCase("yes");
        System.out.println("Post updated successfully!");
    }

    public static void deletePost(AppContext appContext) {
        List<Post> posts = appContext.loggedInUser.posts;
        if (posts.isEmpty()) {
            System.out.println("You have no posts to delete.");
            return;
        }

        ConsoleInputHelper.displayPosts(posts);
        System.out.print("Enter the post number to delete: ");
        int postNumber = appContext.scanner.nextInt();
        appContext.scanner.nextLine();

        if (!ValidationUtils.isValidIndex(postNumber, posts.size())) {
            System.out.println("Invalid post number.");
            return;
        }

        posts.remove(postNumber - 1);
        System.out.println("Post deleted successfully!");
    }

    public static void viewDraftPosts(AppContext appContext) {
        List<Post> drafts = appContext.loggedInUser.posts.stream()
            .filter(Post::isDraft)
            .toList();

        ConsoleInputHelper.displayPosts(drafts);
    }

    public static void viewAllPosts(AppContext appContext) {
        List<Post> allPosts = appContext.users.stream()
            .flatMap(user -> user.posts.stream())
            .filter(post -> !post.isDraft)
            .toList();

        ConsoleInputHelper.displayPosts(allPosts);
    }
}

// ConsoleInputHelper: Utility for input and output
class ConsoleInputHelper {
    public static void displayPosts(List<Post> posts) {
        if (posts.isEmpty()) {
            System.out.println("No posts available.");
            return;
        }

        for (int i = 0; i < posts.size(); i++) {
            System.out.println((i + 1) + ". " + posts.get(i).title);
        }
    }
}

// ValidationUtils: Contains validation utilities
class ValidationUtils {
    public static boolean isValidEmail(String email) {
        return email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    }

    public static boolean isValidPassword(String password) {
        return password.length() >= 8;
    }

    public static boolean isValidIndex(int index, int size) {
        return index > 0 && index <= size;
    }
}

// User class
class User {
    String username;
    String email;
    String password;
    List<Post> posts = new ArrayList<>();
    List<User> followers = new ArrayList<>();
    List<User> following = new ArrayList<>();

    public User(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
    }
}

// Post class
class Post {
    String title;
    String description;
    boolean isDraft;
    User author;

    public Post(String title, String description, boolean isDraft, User author) {
        this.title = title;
        this.description = description;
        this.isDraft = isDraft;
        this.author = author;
    }

    public boolean isDraft() {
        return isDraft;
    }
}
