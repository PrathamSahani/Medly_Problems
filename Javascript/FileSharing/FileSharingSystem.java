import java.util.*;
import java.util.concurrent.*;
import java.util.regex.Pattern;

class User {
    String username, email, password;

    User(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
    }
}

class File {
    String title, type, description, password;
    boolean isPrivate;

    File(String title, String type, String description, boolean isPrivate, String password) {
        this.title = title;
        this.type = type;
        this.description = description;
        this.isPrivate = isPrivate;
        this.password = password;
    }
}

public class FileSharingSystem {
    private static final ThreadLocal<Scanner> threadScanner = ThreadLocal.withInitial(() -> new Scanner(System.in));
    private static final List<User> users = Collections.synchronizedList(new ArrayList<>());
    private static final Map<String, List<File>> userFiles = new ConcurrentHashMap<>();
    private static final Map<String, List<File>> sharedFiles = new ConcurrentHashMap<>();
    private static final ThreadLocal<User> loggedInUser = new ThreadLocal<>();

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    public static void main(String[] args) {
        Scanner sc = threadScanner.get();
        while (true) {
            System.out.println("1. Register\n2. Login\n3. Exit");
            System.out.print("Choose Option: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1: register(); break;
                case 2: login(); break;
                case 3: System.exit(0);
                default: System.out.println("Invalid choice");
            }
        }
    }

    static void register() {
        Scanner sc = threadScanner.get();
        System.out.print("Enter Username: ");
        String username = sc.nextLine().trim();
        System.out.print("Enter Email: ");
        String email = sc.nextLine().trim();
        System.out.print("Enter Password: ");
        String password = sc.nextLine().trim();

        // Validate non-empty inputs
        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            System.out.println("All fields are required.");
            return;
        }

        // Validate email format
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            System.out.println("Invalid email format.");
            return;
        }

        // Check for duplicate email
        synchronized (users) {
            for (User user : users) {
                if (user.email.equalsIgnoreCase(email)) {
                    System.out.println("Email already exists. Try a different one.");
                    return;
                }
            }
            users.add(new User(username, email, password));
        }

        userFiles.put(username, Collections.synchronizedList(new ArrayList<>()));
        sharedFiles.put(username, Collections.synchronizedList(new ArrayList<>()));

        System.out.println("Registration Successful!");
    }

    static void login() {
        Scanner sc = threadScanner.get();
        System.out.print("Enter Username: ");
        String username = sc.nextLine().trim();
        System.out.print("Enter Password: ");
        String password = sc.nextLine().trim();

        synchronized (users) {
            for (User user : users) {
                if (user.username.equals(username) && user.password.equals(password)) {
                    loggedInUser.set(user);
                    System.out.println("Login Successful!");
                    userMenu();
                    return;
                }
            }
        }
        System.out.println("Invalid Credentials");
    }

    static void userMenu() {
        Scanner sc = threadScanner.get();
        while (true) {
            System.out.println("1. View Profile\n2. Create File\n3. View Files\n4. Share File\n5. Receive Files\n6. Logout");
            System.out.print("Choose Option: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1: viewProfile(); break;
                case 2: createFile(); break;
                case 3: viewFiles(); break;
                case 4: shareFile(); break;
                case 5: receiveFiles(); break;
                case 6: return;
                default: System.out.println("Invalid choice");
            }
        }
    }

    static void viewProfile() {
        Scanner sc = threadScanner.get();
        User user = loggedInUser.get();

        if (user == null) return;

        System.out.println("Username: " + user.username);
        System.out.println("Email: " + user.email);

        System.out.print("Do you want to edit profile? (yes/no): ");
        String response = sc.nextLine();

        if (response.equalsIgnoreCase("yes")) {
            System.out.print("Enter new email: ");
            String newEmail = sc.nextLine().trim();

            if (!EMAIL_PATTERN.matcher(newEmail).matches()) {
                System.out.println("Invalid email format.");
                return;
            }

            synchronized (users) {
                for (User u : users) {
                    if (u.email.equalsIgnoreCase(newEmail)) {
                        System.out.println("Email already exists. Try a different one.");
                        return;
                    }
                }
                synchronized (user) {
                    user.email = newEmail;
                }
                System.out.println("Profile Updated!");
            }
        } else {
            System.out.print("Do you want to delete profile? (yes/no): ");
            response = sc.nextLine();

            if (response.equalsIgnoreCase("yes")) {
                synchronized (users) {
                    users.remove(user);
                }
                userFiles.remove(user.username);
                sharedFiles.remove(user.username);
                System.out.println("Profile Deleted!");
                loggedInUser.remove();
            }
        }
    }

    static void createFile() {
        Scanner sc = threadScanner.get();
        User user = loggedInUser.get();

        if (user == null) return;

        System.out.print("Enter File Title: ");
        String title = sc.nextLine().trim();
        System.out.print("Enter File Type: ");
        String type = sc.nextLine().trim();
        System.out.print("Enter Description: ");
        String description = sc.nextLine().trim();
        System.out.print("Make it private? (yes/no): ");
        boolean isPrivate = sc.nextLine().equalsIgnoreCase("yes");

        // Validate non-empty inputs
        if (title.isEmpty() || type.isEmpty() || description.isEmpty()) {
            System.out.println("All file fields must be filled.");
            return;
        }

        String password = "";
        if (isPrivate) {
            System.out.print("Set Password: ");
            password = sc.nextLine().trim();
            if (password.isEmpty()) {
                System.out.println("Password is required for private files.");
                return;
            }
        }

        userFiles.computeIfAbsent(user.username, k -> Collections.synchronizedList(new ArrayList<>())).add(new File(title, type, description, isPrivate, password));
        System.out.println("File Created!");
    }

    static void viewFiles() {
        Scanner sc = threadScanner.get();
        User user = loggedInUser.get();

        if (user == null) return;

        List<File> files = userFiles.get(user.username);

        if (files == null || files.isEmpty()) {
            System.out.println("No files available.");
            return;
        }

        System.out.println("Your Files:");
        synchronized (files) {
            for (int i = 0; i < files.size(); i++) {
                System.out.println((i + 1) + ". " + files.get(i).title);
            }
        }

        System.out.print("Enter file number to view details: ");
        int fileIndex = sc.nextInt() - 1;
        sc.nextLine();

        if (fileIndex < 0 || fileIndex >= files.size()) {
            System.out.println("Invalid choice!");
            return;
        }

        File file = files.get(fileIndex);

        if (file.isPrivate) {
            System.out.print("Enter Password: ");
            String password = sc.nextLine();
            if (!password.equals(file.password)) {
                System.out.println("Incorrect Password.");
                return;
            }
        }

        System.out.println("File Title: " + file.title);
        System.out.println("File Type: " + file.type);
        System.out.println("Description: " + file.description);
    }

    static void shareFile() {
        Scanner sc = threadScanner.get();
        User user = loggedInUser.get();

        if (user == null) return;

        List<File> files = userFiles.get(user.username);
        if (files == null || files.isEmpty()) {
            System.out.println("No files available to share.");
            return;
        }

        System.out.println("Choose file to share:");
        synchronized (files) {
            for (int i = 0; i < files.size(); i++) {
                System.out.println((i + 1) + ". " + files.get(i).title);
            }
        }

        int fileIndex = sc.nextInt() - 1;
        sc.nextLine();

        if (fileIndex < 0 || fileIndex >= files.size()) {
            System.out.println("Invalid choice!");
            return;
        }

        File fileToShare = files.get(fileIndex);

        synchronized (users) {
            System.out.println("Choose user to share with:");
            for (int i = 0; i < users.size(); i++) {
                System.out.println((i + 1) + ". " + users.get(i).username);
            }
        }

        int userIndex = sc.nextInt() - 1;
        sc.nextLine();

        if (userIndex < 0 || userIndex >= users.size()) {
            System.out.println("Invalid choice!");
            return;
        }

        User receiver = users.get(userIndex);

        sharedFiles.computeIfAbsent(receiver.username, k -> Collections.synchronizedList(new ArrayList<>())).add(fileToShare);
        System.out.println("File Shared Successfully!");
    }

    static void receiveFiles() {
        User user = loggedInUser.get();
        if (user == null) return;

        List<File> received = sharedFiles.get(user.username);
        if (received == null || received.isEmpty()) {
            System.out.println("No shared files available.");
            return;
        }

        System.out.println("Received Files:");
        synchronized (received) {
            received.forEach(f -> System.out.println(f.title));
        
    }
}
}