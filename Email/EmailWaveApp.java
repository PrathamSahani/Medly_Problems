import java.util.*;

class Email {
    String sender;
    String receiver;
    String subject;
    String body;
    String timestamp;

    public Email(String sender, String receiver, String subject, String body, String timestamp) {
        this.sender = sender;
        this.receiver = receiver;
        this.subject = subject;
        this.body = body;
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "From: " + sender + "\nTo: " + receiver + "\nSubject: " + subject + "\nTimestamp: " + timestamp;
    }
}

public class EmailWaveApp {
    private static final Scanner scanner = new Scanner(System.in);
    private static final Map<String, String> users = new HashMap<>(); // username -> password
    private static final Map<String, List<Email>> inbox = new HashMap<>(); // username -> inbox emails
    private static final Map<String, List<Email>> sent = new HashMap<>(); // username -> sent emails
    private static final Map<String, List<Email>> archived = new HashMap<>(); // username -> archived emails
    private static String loggedInUser = null;

    public static void main(String[] args) {
        while (true) {
            System.out.println("Welcome to EmailWave!");
            System.out.println("1. Login\n2. Register\n3. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    login();
                    break;
                case 2:
                    register();
                    break;
                case 3:
                    System.out.println("Exiting EmailWave. Goodbye!");
                    return;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    private static void login() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        if (users.containsKey(username) && users.get(username).equals(password)) {
            loggedInUser = username;
            System.out.println("Login successful. Welcome, " + username + "!");
            userDashboard();
        } else {
            System.out.println("Invalid username or password.");
        }
    }

    private static void register() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter email: ");
        String email = scanner.nextLine(); // Email not used but can be stored
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        if (users.containsKey(username)) {
            System.out.println("Username already exists. Try another.");
        } else {
            users.put(username, password);
            inbox.put(username, new ArrayList<>());
            sent.put(username, new ArrayList<>());
            archived.put(username, new ArrayList<>());
            System.out.println("Registration successful. You can now login.");
        }
    }

    private static void userDashboard() {
        while (loggedInUser != null) {
            System.out.println("\nUser Dashboard:");
            System.out.println("1. Edit Profile\n2. Delete Profile\n3. View Profile\n4. Logout\n5. Compose Email\n6. Inbox\n7. Sent\n8. Archived");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    editProfile();
                    break;
                case 2:
                    deleteProfile();
                    break;
                case 3:
                    viewProfile();
                    break;
                case 4:
                    logout();
                    break;
                case 5:
                    composeEmail();
                    break;
                case 6:
                    viewEmails(inbox.get(loggedInUser), "Inbox");
                    break;
                case 7:
                    viewEmails(sent.get(loggedInUser), "Sent");
                    break;
                case 8:
                    viewEmails(archived.get(loggedInUser), "Archived");
                    break;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    private static void editProfile() {
        System.out.print("Enter new password: ");
        String newPassword = scanner.nextLine();
        users.put(loggedInUser, newPassword);
        System.out.println("Password updated successfully.");
    }

    private static void deleteProfile() {
        users.remove(loggedInUser);
        inbox.remove(loggedInUser);
        sent.remove(loggedInUser);
        archived.remove(loggedInUser);
        System.out.println("Profile deleted successfully.");
        loggedInUser = null;
    }

    private static void viewProfile() {
        System.out.println("Username: " + loggedInUser);
    }

    private static void logout() {
        System.out.println("Logged out successfully.");
        loggedInUser = null;
    }

    private static void composeEmail() {
        System.out.println("Compose Email:");
        System.out.println("From (default): " + loggedInUser);
        System.out.print("To: ");
        String receiver = scanner.nextLine();

        if (!users.containsKey(receiver)) {
            System.out.println("Error: Email not registered. Cannot send email.");
            return;
        }

        System.out.print("Subject: ");
        String subject = scanner.nextLine();
        System.out.print("Body: ");
        String body = scanner.nextLine();
        String timestamp = new Date().toString();

        System.out.println("Confirm to send? (yes/no)");
        String confirmation = scanner.nextLine();

        if (confirmation.equalsIgnoreCase("yes")) {
            Email email = new Email(loggedInUser, receiver, subject, body, timestamp);
            sent.get(loggedInUser).add(email);
            inbox.computeIfAbsent(receiver, k -> new ArrayList<>()).add(email);
            System.out.println("Email sent successfully.");
        } else {
            System.out.println("Email not sent.");
        }
    }

    private static void viewEmails(List<Email> emails, String folder) {
        if (emails.isEmpty()) {
            System.out.println(folder + " is empty.");
            return;
        }

        System.out.println(folder + ":");
        for (int i = 0; i < emails.size(); i++) {
            System.out.println((i + 1) + ". " + emails.get(i).toString());
        }

        System.out.print("Enter the number of the email to view details or 0 to exit: ");
        int choice = scanner.nextInt();
        scanner.nextLine(); // Consume newline

        if (choice > 0 && choice <= emails.size()) {
            System.out.println(emails.get(choice - 1).toString());

            if (!folder.equals("Archived")) {
                System.out.println("Do you want to archive this email? (yes/no)");
                String archiveConfirmation = scanner.nextLine();

                if (archiveConfirmation.equalsIgnoreCase("yes")) {
                    archived.get(loggedInUser).add(emails.remove(choice - 1));
                    System.out.println("Email archived.");
                }
            }
        }
    }
}
