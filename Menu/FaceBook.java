import java.util.*;

class User {
    String username;
    String email;
    String password;
    List<Post> posts;
    List<User> followers;
    List<User> following;

    public User(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.posts = new ArrayList<>();
        this.followers = new ArrayList<>();
        this.following = new ArrayList<>();
    }

    public void viewProfile() {
        System.out.println("\n--- Profile ---");
        System.out.println("Username: " + username);
        System.out.println("Email: " + email);
        System.out.println("Followers: " + followers.size());
        System.out.println("Following: " + following.size());
        System.out.println("Posts: " + posts.size());

        System.out.print("Do you want to see all details? (yes/no): ");
        Scanner scanner = new Scanner(System.in);
        if (scanner.nextLine().equalsIgnoreCase("yes")) {
            System.out.println("\nFollowers: " + followers.stream().map(f -> f.username).toList());
            System.out.println("Following: " + following.stream().map(f -> f.username).toList());
            System.out.println("Posts: " + posts.stream().map(p -> p.title).toList());
        }
    }
}

class Post {
    String title;
    String description;
    boolean isDraft;
    int likes;
    int follows;
    List<String> comments;
    User author;

    public Post(String title, String description, boolean isDraft, User author) {
        this.title = title;
        this.description = description;
        this.isDraft = isDraft;
        this.likes = 0;
        this.follows = 0;
        this.comments = new ArrayList<>();
        this.author = author;
    }

    public void displayPost() {
        System.out.println("\n--- Post ---");
        System.out.println("Title: " + title);
        System.out.println("Description: " + description);
        System.out.println("Likes: " + likes);
        System.out.println("Follows: " + follows);
        System.out.println("Comments: " + comments);
    }
}

class InputValidator {
    public static boolean validateEmail(String email) {
        return email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    }

    public static boolean validateUsername(String username) {
        return username.length() >= 3;
    }

    public static boolean validatePassword(String password) {
        return password.length() >= 8;
    }

    public static boolean validateNonEmpty(String input) {
        return !input.isEmpty();
    }
}

class PostManager {
    public Scanner scanner = new Scanner(System.in);

    public void createPost(User loggedInUser) {
        System.out.print("Enter post title: ");
        String title = scanner.nextLine();
        System.out.print("Enter post description: ");
        String description = scanner.nextLine();
        System.out.print("Save as draft? (yes/no): ");
        boolean isDraft = scanner.nextLine().equalsIgnoreCase("yes");

        if (!InputValidator.validateNonEmpty(title) || !InputValidator.validateNonEmpty(description)) {
            System.out.println("Title or description cannot be empty.");
            return;
        }

        Post post = new Post(title, description, isDraft, loggedInUser);
        loggedInUser.posts.add(post);
        System.out.println("Post created successfully!");
    }
}

class DashboardManager {
    public Scanner scanner = new Scanner(System.in);
    public PostManager postManager = new PostManager();

    public void displayDashboard(User loggedInUser, List<User> users) {
        while (true) {
            System.out.println("\n--- Dashboard ---");
            System.out.println("1. View Profile");
            System.out.println("2. Create Post");
            System.out.println("3. Edit Post");
            System.out.println("4. Delete Post");
            System.out.println("5. Draft Posts");
            System.out.println("6. All Posts");
            System.out.println("7. Logout");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1 -> loggedInUser.viewProfile();
                case 2 -> postManager.createPost(loggedInUser);
                case 3 -> editPost(loggedInUser);
                case 4 -> deletePost(loggedInUser);
                case 5 -> viewDraftPosts(loggedInUser);
                case 6 -> viewAllPosts(users, loggedInUser);
                case 7 -> {
                    System.out.println("Logged out successfully!");
                    return;
                }
                default -> System.out.println("Invalid choice! Please try again.");
            }
        }
    }

    public void editPost(User loggedInUser) {
        if (loggedInUser.posts.isEmpty()) {
            System.out.println("You have no posts to edit.");
            return;
        }

        System.out.println("\nYour Posts:");
        for (int i = 0; i < loggedInUser.posts.size(); i++) {
            System.out.println((i + 1) + ". " + loggedInUser.posts.get(i).title);
        }
        System.out.print("Enter the post number to edit: ");
        int postNumber = scanner.nextInt();
        scanner.nextLine();

        if (postNumber < 1 || postNumber > loggedInUser.posts.size()) {
            System.out.println("Invalid post number.");
            return;
        }

        Post post = loggedInUser.posts.get(postNumber - 1);
        System.out.print("Enter new title: ");
        post.title = scanner.nextLine();
        System.out.print("Enter new description: ");
        post.description = scanner.nextLine();
        System.out.print("Do you want to save as draft? (yes/no): ");
        post.isDraft = scanner.nextLine().equalsIgnoreCase("yes");
        System.out.println("Post updated successfully!");
    }

    public void deletePost(User loggedInUser) {
        if (loggedInUser.posts.isEmpty()) {
            System.out.println("You have no posts to delete.");
            return;
        }

        System.out.println("\nYour Posts:");
        for (int i = 0; i < loggedInUser.posts.size(); i++) {
            System.out.println((i + 1) + ". " + loggedInUser.posts.get(i).title);
        }
        System.out.print("Enter the post number to delete: ");
        int postNumber = scanner.nextInt();
        scanner.nextLine();

        if (postNumber < 1 || postNumber > loggedInUser.posts.size()) {
            System.out.println("Invalid post number.");
            return;
        }

        loggedInUser.posts.remove(postNumber - 1);
        System.out.println("Post deleted successfully!");
    }

    public void viewDraftPosts(User loggedInUser) {
        System.out.println("\n--- Draft Posts ---");
        int count = 0;
        List<Post> draftPosts = new ArrayList<>();

        for (Post post : loggedInUser.posts) {
            if (post.isDraft) {
                count++;
                System.out.println(count + ". " + post.title);
                draftPosts.add(post);
            }
        }

        if (count == 0) {
            System.out.println("No draft posts available.");
            return;
        }

        System.out.print("Enter the draft number to view or create as a post: ");
        int draftNumber = scanner.nextInt();
        scanner.nextLine();

        if (draftNumber < 1 || draftNumber > draftPosts.size()) {
            System.out.println("Invalid draft number.");
            return;
        }

        Post draftPost = draftPosts.get(draftNumber - 1);
        draftPost.displayPost();

        System.out.print("Do you want to publish this draft? (yes/no): ");
        if (scanner.nextLine().equalsIgnoreCase("yes")) {
            draftPost.isDraft = false;
            System.out.println("Draft published as a post successfully!");
        } else {
            System.out.println("Draft remains unchanged.");
        }
    }

    public void viewAllPosts(List<User> users, User loggedInUser) {
        System.out.println("\n--- All Posts ---");
        int count = 0;
        List<Post> allPosts = new ArrayList<>();

        for (User user : users) {
            for (Post post : user.posts) {
                if (!post.isDraft) {
                    count++;
                    System.out.println(count + ". " + post.title + " (by " + user.username + ")");
                    allPosts.add(post);
                }
            }
        }

        if (count == 0) {
            System.out.println("No posts available.");
            return;
        }

        System.out.print("Enter the post number to view details: ");
        int postNumber = scanner.nextInt();
        scanner.nextLine();

        if (postNumber < 1 || postNumber > allPosts.size()) {
            System.out.println("Invalid post number.");
            return;
        }

        Post post = allPosts.get(postNumber - 1);
        post.displayPost();

        System.out.print("Do you want to like this post? (yes/no): ");
        if (scanner.nextLine().equalsIgnoreCase("yes")) {
            post.likes++;
            System.out.println("Post liked!");
        }

        System.out.print("Do you want to follow this post's author? (yes/no): ");
        if (scanner.nextLine().equalsIgnoreCase("yes")) {
            if (!loggedInUser.following.contains(post.author)) {
                loggedInUser.following.add(post.author);
                post.author.followers.add(loggedInUser);
                post.follows++;
                System.out.println("You are now following " + post.author.username + "!");
            } else {
                System.out.println("You already follow this author.");
            }
        }

        System.out.print("Do you want to comment on this post? (yes/no): ");
        if (scanner.nextLine().equalsIgnoreCase("yes")) {
            System.out.print("Enter your comment: ");
            String comment = scanner.nextLine();
            post.comments.add(loggedInUser.username + ": " + comment);
            System.out.println("Comment added!");
        }
    }
}

public class FaceBook {
    static Scanner scanner = new Scanner(System.in);
    static List<User> users = new ArrayList<>();
    static User loggedInUser = null;

    public static void main(String[] args) {
        DashboardManager dashboardManager = new DashboardManager();

        while (true) {
            System.out.println("\n--- Facebook App ---");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");
            try {
                int choice = scanner.nextInt();
                scanner.nextLine();

                switch (choice) {
                    case 1 -> login(dashboardManager);
                    case 2 -> register();
                    case 3 -> {
                        System.out.println("Exiting... Goodbye!");
                        scanner.close();
                        return;
                    }
                    default -> System.out.println("Invalid choice! Please try again.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input! Please enter a number.");
                scanner.nextLine();
            }
        }
    }

    static void login(DashboardManager dashboardManager) {
        System.out.print("Enter email: ");
        String email = scanner.nextLine().toLowerCase();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        for (User user : users) {
            if (user.email.equals(email) && user.password.equals(password)) {
                loggedInUser = user;
                System.out.println("\nLogin successful! Welcome, " + loggedInUser.username + "!");
                dashboardManager.displayDashboard(loggedInUser, users);
                return;
            }
        }
        System.out.println("Invalid email or password! Please try again.");
    }

    static void register() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter email: ");
        String email = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        if (users.stream().anyMatch(user -> user.email.equalsIgnoreCase(email))) {
            System.out.println("Email is already registered.");
            return;
        }

        if (users.stream().anyMatch(user -> user.username.equalsIgnoreCase(username))) {
            System.out.println("Username is already taken.");
            return;
        }

        if (!InputValidator.validateEmail(email)) {
            System.out.println("Invalid email format.");
            return;
        }

        if (!InputValidator.validateUsername(username)) {
            System.out.println("Username must be at least 3 characters long.");
            return;
        }

        if (!InputValidator.validatePassword(password)) {
            System.out.println("Password must be at least 8 characters long.");
            return;
        }

        users.add(new User(username, email.toLowerCase(), password));
        System.out.println("Registration successful! You can now log in.");
    }
}


// import java.util.*;

// class User {
//     String username;
//     String email;
//     String password;
//     List<Post> posts;
//     List<User> followers;
//     List<User> following;

//     public User(String username, String email, String password) {
//         this.username = username;
//         this.email = email;
//         this.password = password;
//         this.posts = new ArrayList<>();
//         this.followers = new ArrayList<>();
//         this.following = new ArrayList<>();
//     }

//     public void viewProfile() {
//         System.out.println("\n--- Profile ---");
//         System.out.println("Username: " + username);
//         System.out.println("Email: " + email);
//         System.out.println("Followers: " + followers.size());
//         System.out.println("Following: " + following.size());
//         System.out.println("Posts: " + posts.size());

//         System.out.print("Do you want to see all details? (yes/no): ");
//         Scanner scanner = new Scanner(System.in);
//         if (scanner.nextLine().equalsIgnoreCase("yes")) {
//             System.out.println("\nFollowers: " + followers.stream().map(f -> f.username).toList());
//             System.out.println("Following: " + following.stream().map(f -> f.username).toList());
//             System.out.println("Posts: " + posts.stream().map(p -> p.title).toList());
//         }
//     }
// }

// class Post {
//     String title;
//     String description;
//     boolean isDraft;
//     int likes;
//     int follows;
//     List<Comment> comments;
//     User author;

//     public Post(String title, String description, boolean isDraft, User author) {
//         this.title = title;
//         this.description = description;
//         this.isDraft = isDraft;
//         this.likes = 0;
//         this.follows = 0;
//         this.comments = new ArrayList<>();
//         this.author = author;
//     }

//     public void displayPost() {
//         System.out.println("\n--- Post ---");
//         System.out.println("Title: " + title);
//         System.out.println("Description: " + description);
//         System.out.println("Author: " + author.username);
//         System.out.println("Likes: " + likes);
//         System.out.println("Follows: " + follows);
//         System.out.println("Comments:");
//         for (Comment comment : comments) {
//             System.out.println(comment.username + ": " + comment.text);
//         }
//     }
// }

// class Comment {
//     String username;
//     String text;

//     public Comment(String username, String text) {
//         this.username = username;
//         this.text = text;
//     }
// }

// class AuthManager {
//     private List<User> users;

//     public AuthManager(List<User> users) {
//         this.users = users;
//     }

//     public User login(String email, String password) {
//         for (User user : users) {
//             if (user.email.equals(email) && user.password.equals(password)) {
//                 return user;
//             }
//         }
//         return null;
//     }

//     public boolean register(String username, String email, String password) {
//         if (users.stream().anyMatch(user -> user.email.equalsIgnoreCase(email))) {
//             System.out.println("Email is already registered.");
//             return false;
//         }

//         if (users.stream().anyMatch(user -> user.username.equalsIgnoreCase(username))) {
//             System.out.println("Username is already taken.");
//             return false;
//         }

//         if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
//             System.out.println("Invalid email format.");
//             return false;
//         }

//         if (username.length() < 3) {
//             System.out.println("Username must be at least 3 characters long.");
//             return false;
//         }

//         if (password.length() < 8) {
//             System.out.println("Password must be at least 8 characters long.");
//             return false;
//         }

//         users.add(new User(username, email.toLowerCase(), password));
//         System.out.println("Registration successful! You can now log in.");
//         return true;
//     }
// }

// class DashboardManager {
//     private User loggedInUser;
//     private List<User> allUsers;
//     private Scanner scanner;

//     public DashboardManager(User loggedInUser, List<User> allUsers, Scanner scanner) {
//         this.loggedInUser = loggedInUser;
//         this.allUsers = allUsers;
//         this.scanner = scanner;
//     }

//     public void displayDashboard() {
//         while (true) {
//             System.out.println("\n--- Dashboard ---");
//             System.out.println("1. View Profile");
//             System.out.println("2. Create Post");
//             System.out.println("3. Edit Post");
//             System.out.println("4. Delete Post");
//             System.out.println("5. Draft Posts");
//             System.out.println("6. All Posts");
//             System.out.println("7. Logout");
//             System.out.print("Choose an option: ");
//             int choice = scanner.nextInt();
//             scanner.nextLine();

//             switch (choice) {
//                 case 1 -> loggedInUser.viewProfile();
//                 case 2 -> createPost();
//                 case 3 -> editPost();
//                 case 4 -> deletePost();
//                 case 5 -> viewDraftPosts();
//                 case 6 -> viewAllPosts();
//                 case 7 -> {
//                     System.out.println("Logged out successfully!");
//                     return;
//                 }
//                 default -> System.out.println("Invalid choice! Please try again.");
//             }
//         }
//     }

//     private void createPost() {
//         System.out.print("Enter post title: ");
//         String title = scanner.nextLine();
//         System.out.print("Enter post description: ");
//         String description = scanner.nextLine();
//         System.out.print("Save as draft? (yes/no): ");
//         boolean isDraft = scanner.nextLine().equalsIgnoreCase("yes");

//         if (title.isEmpty() || description.isEmpty()) {
//             System.out.println("Title or description cannot be empty.");
//             return;
//         }

//         Post post = new Post(title, description, isDraft, loggedInUser);
//         loggedInUser.posts.add(post);
//         System.out.println("Post created successfully!");
//     }

//     private void viewDraftPosts() {
//         System.out.println("\n--- Draft Posts ---");
//         int count = 0;
//         List<Post> draftPosts = new ArrayList<>();

//         for (Post post : loggedInUser.posts) {
//             if (post.isDraft) {
//                 count++;
//                 System.out.println(count + ". " + post.title);
//                 draftPosts.add(post);
//             }
//         }

//         if (count == 0) {
//             System.out.println("No draft posts available.");
//             return;
//         }

//         System.out.print("Enter the draft number to view or create as a post: ");
//         int draftNumber = scanner.nextInt();
//         scanner.nextLine();

//         if (draftNumber < 1 || draftNumber > draftPosts.size()) {
//             System.out.println("Invalid draft number.");
//             return;
//         }

//         Post draftPost = draftPosts.get(draftNumber - 1);
//         draftPost.displayPost();

//         System.out.print("Do you want to publish this draft? (yes/no): ");
//         if (scanner.nextLine().equalsIgnoreCase("yes")) {
//             draftPost.isDraft = false;
//             System.out.println("Draft published as a post successfully!");
//         } else {
//             System.out.println("Draft remains unchanged.");
//         }
//     }

//     private void viewAllPosts() {
//         System.out.println("\n--- All Posts ---");
//         int count = 0;
//         List<Post> allPosts = new ArrayList<>();

//         for (User user : allUsers) {
//             for (Post post : user.posts) {
//                 if (!post.isDraft) {
//                     count++;
//                     System.out.println(count + ". " + post.title + " (by " + user.username + ")");
//                     allPosts.add(post);
//                 }
//             }
//         }

//         if (count == 0) {
//             System.out.println("No posts available.");
//             return;
//         }

//         System.out.print("Enter the post number to view details: ");
//         int postNumber = scanner.nextInt();
//         scanner.nextLine();

//         if (postNumber < 1 || postNumber > allPosts.size()) {
//             System.out.println("Invalid post number.");
//             return;
//         }

//         Post post = allPosts.get(postNumber - 1);
//         post.displayPost();

//         System.out.print("Do you want to like this post? (yes/no): ");
//         if (scanner.nextLine().equalsIgnoreCase("yes")) {
//             post.likes++;
//             System.out.println("Post liked!");
//         }

//         System.out.print("Do you want to follow this post? (yes/no): ");
//         if (scanner.nextLine().equalsIgnoreCase("yes")) {
//             post.follows++;
//             post.author.followers.add(loggedInUser);
//             System.out.println("You are now following this post!");
//         }

//         System.out.print("Do you want to comment on this post? (yes/no): ");
//         if (scanner.nextLine().equalsIgnoreCase("yes")) {
//             System.out.print("Enter your comment: ");
//             String commentText = scanner.nextLine();
//             post.comments.add(new Comment(loggedInUser.username, commentText));
//             System.out.println("Comment added!");
//         }
//     }

//     private void editPost() {
//         if (loggedInUser.posts.isEmpty()) {
//             System.out.println("You have no posts to edit.");
//             return;
//         }

//         System.out.println("\nYour Posts:");
//         for (int i = 0; i < loggedInUser.posts.size(); i++) {
//             System.out.println((i + 1) + ". " + loggedInUser.posts.get(i).title);
//         }
//         System.out.print("Enter the post number to edit: ");
//         int postNumber = scanner.nextInt();
//         scanner.nextLine();

//         if (postNumber < 1 || postNumber > loggedInUser.posts.size()) {
//             System.out.println("Invalid post number.");
//             return;
//         }

//         Post post = loggedInUser.posts.get(postNumber - 1);
//         System.out.print("Enter new title: ");
//         post.title = scanner.nextLine();
//         System.out.print("Enter new description: ");
//         post.description = scanner.nextLine();
//         System.out.print("Do you want to save as draft? (yes/no): ");
//         post.isDraft = scanner.nextLine().equalsIgnoreCase("yes");
//         System.out.println("Post updated successfully!");
//     }

//     private void deletePost() {
//         if (loggedInUser.posts.isEmpty()) {
//             System.out.println("You have no posts to delete.");
//             return;
//         }

//         System.out.println("\nYour Posts:");
//         for (int i = 0; i < loggedInUser.posts.size(); i++) {
//             System.out.println((i + 1) + ". " + loggedInUser.posts.get(i).title);
//         }
//         System.out.print("Enter the post number to delete: ");
//         int postNumber = scanner.nextInt();
//         scanner.nextLine();

//         if (postNumber < 1 || postNumber > loggedInUser.posts.size()) {
//             System.out.println("Invalid post number.");
//             return;
//         }

//         loggedInUser.posts.remove(postNumber - 1);
//         System.out.println("Post deleted successfully!");
//     }
// }

// public class FaceBook {
//     static Scanner scanner = new Scanner(System.in);
//     static List<User> users = new ArrayList<>();
//     static User loggedInUser = null;

//     public static void main(String[] args) {
//         AuthManager authManager = new AuthManager(users);

//         while (true) {
//             System.out.println("\n--- Facebook App ---");
//             System.out.println("1. Login");
//             System.out.println("2. Register");
//             System.out.println("3. Exit");
//             System.out.print("Choose an option: ");
//             int choice = scanner.nextInt();
//             scanner.nextLine();

//             switch (choice) {
//                 case 1 -> {
//                     System.out.print("Enter email: ");
//                     String email = scanner.nextLine().toLowerCase();
//                     System.out.print("Enter password: ");
//                     String password = scanner.nextLine();
//                     loggedInUser = authManager.login(email, password);

//                     if (loggedInUser != null) {
//                         System.out.println("\nLogin successful! Welcome, " + loggedInUser.username + "!");
//                         new DashboardManager(loggedInUser, users, scanner).displayDashboard();
//                     } else {
//                         System.out.println("Invalid email or password! Please try again.");
//                     }
//                 }
//                 case 2 -> {
//                     System.out.print("Enter username: ");
//                     String username = scanner.nextLine();
//                     System.out.print("Enter email: ");
//                     String email = scanner.nextLine();
//                     System.out.print("Enter password: ");
//                     String password = scanner.nextLine();
//                     authManager.register(username, email, password);
//                 }
//                 case 3 -> {
//                     System.out.println("Exiting... Goodbye!");
//                     scanner.close();
//                     return;
//                 }
//                 default -> System.out.println("Invalid choice! Please try again.");
//             }
//         }
//     }
// }
