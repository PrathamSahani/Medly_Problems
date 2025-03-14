import java.util.*;
import java.util.*;
import java.util.regex.*;

class User {
    String username, email, passwordHash;
    long sessionStartTime;

    User(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.passwordHash = String.valueOf(password.hashCode());
        this.sessionStartTime = System.currentTimeMillis();
    }

    boolean isSessionExpired() {
        return (System.currentTimeMillis() - sessionStartTime) > (30 * 60 * 1000);
    }
}

class Poll {
    String question;
    List<String> options;
    int[] votes;
    Set<String> votedUsers;
    Map<String, String> comments;
    String createdBy;
    long expiryTime;
    boolean isPrivate;
    Set<String> allowedUsers;

    Poll(String question, List<String> options, String createdBy, long duration, boolean isPrivate, Set<String> allowedUsers) {
        this.question = question;
        this.options = options;
        this.votes = new int[options.size()];
        this.votedUsers = new HashSet<>();
        this.comments = new HashMap<>();
        this.createdBy = createdBy;
        this.isPrivate = isPrivate;
        this.allowedUsers = allowedUsers != null ? allowedUsers : new HashSet<>();
        this.expiryTime = (duration > 0) ? System.nanoTime() + (duration * 1_000_000_000L) : -1;
    }

    boolean isExpired() {
        return expiryTime > 0 && System.nanoTime() > expiryTime;
    }

    void displayResults() {
        System.out.println("\nPoll Results for: " + question);
        int totalVotes = Arrays.stream(votes).sum();
        for (int i = 0; i < options.size(); i++) {
            int percentage = totalVotes == 0 ? 0 : (votes[i] * 100) / totalVotes;
            System.out.printf("%s: %d votes (%d%%) ", options.get(i), votes[i], percentage);
            for (int j = 0; j < percentage / 2; j++) {  // Scale bar to 50 characters max
                System.out.print("#");
            }
            System.out.println();
        }

        // Display comments
        if (!comments.isEmpty()) {
            System.out.println("\nComments:");
            comments.forEach((user, comment) -> System.out.println(user + ": " + comment));
        } else {
            System.out.println("\nNo comments yet.");
        }
    }

    void editPoll() {
        if (isExpired()) {
            System.out.println("Poll has expired, cannot edit.");
            return;
        }

        Scanner sc = new Scanner(System.in);
        System.out.print("Enter new poll question: ");
        question = sc.nextLine();

        System.out.print("Enter number of options: ");
        int optionCount = sc.nextInt();
        sc.nextLine();

        List<String> newOptions = new ArrayList<>();
        for (int i = 0; i < optionCount; i++) {
            System.out.print("Enter option " + (i + 1) + ": ");
            newOptions.add(sc.nextLine());
        }

        options = newOptions;
        votes = new int[options.size()];
        System.out.println("Poll updated successfully!");
    }
}

public class PollAppSec {
    static Scanner sc = new Scanner(System.in);
    static Map<String, User> users = new HashMap<>();
    static Map<String, List<Poll>> userPolls = new HashMap<>();
    static User loggedInUser;

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n1. Register\n2. Login\n3. Exit");
            System.out.print("Choose: ");
            int choice = sc.nextInt();
            sc.nextLine();

            if (choice == 1) register();
            else if (choice == 2) login();
            else break;
        }
        sc.close();
    }

    static synchronized void register() {
        System.out.print("Enter username: ");
        String username = sc.nextLine();
        if (username.isEmpty()) {
            System.out.println("Username cannot be empty!");
            return;
        }

        System.out.print("Enter email: ");
        String email = sc.nextLine();
        if (!isValidEmail(email)) {
            System.out.println("Invalid email format!");
            return;
        }

        System.out.print("Enter password: ");
        String password = sc.nextLine();
        if (password.length() < 6) {
            System.out.println("Password should be at least 6 characters long!");
            return;
        }

        synchronized (users) {
            if (users.containsKey(username) || users.values().stream().anyMatch(u -> u.email.equals(email))) {
                System.out.println("Username or email already exists!");
                return;
            }
            users.put(username, new User(username, email, password));
            System.out.println("Registration successful!");
        }
    }

    static boolean isValidEmail(String email) {
        String regex = "^[A-Za-z0-9+_.-]+@(.+)$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(email);
        return matcher.matches();
    }

    static void login() {
        System.out.print("Enter username: ");
        String username = sc.nextLine();
        System.out.print("Enter password: ");
        String password = sc.nextLine();

        synchronized (users) {
            User user = users.get(username);
            if (user != null && user.passwordHash.equals(String.valueOf(password.hashCode()))) {
                if (user.isSessionExpired()) {
                    System.out.println("Session expired. Please log in again.");
                    users.remove(username);
                    return;
                }
                loggedInUser = user;
                loggedInUser.sessionStartTime = System.currentTimeMillis();
                System.out.println("Login successful!");
                mainMenu();
            } else {
                System.out.println("Invalid credentials!");
            }
        }
    }

    static void mainMenu() {
        while (loggedInUser != null) {
            System.out.println("\n1. View Profile\n2. Create Poll\n3. View All Polls\n4. View Your Polls\n5. Edit Poll\n6. Delete Poll\n7. Logout");
            System.out.print("Choose: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> viewProfile();
                case 2 -> createPoll();
                case 3 -> viewAllPolls();
                case 4 -> viewYourPolls();
                case 5 -> editPoll();
                case 6 -> deletePoll();
                case 7 -> {
                    loggedInUser = null;
                    System.out.println("Logged out!");
                    return;
                }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    static synchronized void editPoll() {
        List<Poll> polls = userPolls.get(loggedInUser.username);
        if (polls == null || polls.isEmpty()) {
            System.out.println("No polls created by you!");
            return;
        }

        for (int i = 0; i < polls.size(); i++) {
            System.out.println((i + 1) + ". " + polls.get(i).question);
        }

        System.out.print("Choose a poll to edit: ");
        int choice = sc.nextInt();
        sc.nextLine();

        if (choice < 1 || choice > polls.size()) {
            System.out.println("Invalid choice!");
            return;
        }

        Poll selectedPoll = polls.get(choice - 1);
        selectedPoll.editPoll();
    }

    static synchronized void viewProfile() {
        System.out.println("Username: " + loggedInUser.username);
        System.out.println("Email: " + loggedInUser.email);
        System.out.print("Do you want to edit your profile? (yes/no): ");
        String choice = sc.nextLine();

        if (choice.equalsIgnoreCase("yes")) {
            System.out.print("Enter new email: ");
            String newEmail = sc.nextLine();
            if (!isValidEmail(newEmail)) {
                System.out.println("Invalid email format!");
                return;
            }

            System.out.print("Enter new password: ");
            String newPassword = sc.nextLine();
            if (newPassword.length() < 6) {
                System.out.println("Password should be at least 6 characters long!");
                return;
            }

            loggedInUser.email = newEmail;
            loggedInUser.passwordHash = String.valueOf(newPassword.hashCode());
            System.out.println("Profile updated!");
        } else {
            System.out.print("Do you want to delete your profile? (yes/no): ");
            if (sc.nextLine().equalsIgnoreCase("yes")) {
                synchronized (users) {
                    users.remove(loggedInUser.username);
                    userPolls.remove(loggedInUser.username);
                    loggedInUser = null;
                }
                System.out.println("Profile deleted!");
                return;
            }
        }
    }

    static synchronized void createPoll() {
        System.out.print("Enter poll question: ");
        String question = sc.nextLine();
        System.out.print("Enter duration in seconds (or 0 for no expiry): ");
        long duration = sc.nextLong();
        sc.nextLine();
    
        System.out.print("Enter number of options: ");
        int optionCount = sc.nextInt();
        sc.nextLine();
    
        List<String> options = new ArrayList<>();
        for (int i = 0; i < optionCount; i++) {
            System.out.print("Enter option " + (i + 1) + ": ");
            options.add(sc.nextLine());
        }
    
        System.out.print("Do you want to make this poll private? (yes/no): ");
        boolean isPrivate = sc.nextLine().equalsIgnoreCase("yes");
    
        Set<String> allowedUsers = new HashSet<>();
        if (isPrivate) {
            System.out.print("Enter the number of users you want to allow: ");
            int userCount = sc.nextInt();
            sc.nextLine();
            for (int i = 0; i < userCount; i++) {
                System.out.print("Enter username for user " + (i + 1) + ": ");
                String enteredUsername = sc.nextLine();
    
                // Check if the user exists before adding
                if (!users.containsKey(enteredUsername)) {
                    System.out.println("User not registered. Please enter a valid username.");
                    i--; // Ask again for a valid user
                } else {
                    allowedUsers.add(enteredUsername);
                }
            }
        }
    
        System.out.print("Confirm poll creation? (yes/no): ");
        if (sc.nextLine().equalsIgnoreCase("yes")) {
            synchronized (userPolls) {
                userPolls.computeIfAbsent(loggedInUser.username, k -> new ArrayList<>())
                        .add(new Poll(question, options, loggedInUser.username, duration, isPrivate, allowedUsers));
                System.out.println("Poll created successfully!");
            }
        }
    }
    

    static synchronized void viewYourPolls() {
        List<Poll> polls = userPolls.get(loggedInUser.username);
        if (polls == null || polls.isEmpty()) {
            System.out.println("No polls created by you!");
            return;
        }

        for (int i = 0; i < polls.size(); i++) {
            System.out.println((i + 1) + ". " + polls.get(i).question);
        }

        System.out.print("Choose a poll to view votes: ");
        int choice = sc.nextInt();
        sc.nextLine();

        if (choice < 1 || choice > polls.size()) {
            System.out.println("Invalid choice!");
            return;
        }

        Poll selectedPoll = polls.get(choice - 1);
        selectedPoll.displayResults();
    }

    static synchronized void viewAllPolls() {
        List<Poll> allPolls = new ArrayList<>();
        synchronized (userPolls) {
            userPolls.values().forEach(allPolls::addAll);
        }
    
        if (allPolls.isEmpty()) {
            System.out.println("No polls available!");
            return;
        }
    
        for (int i = 0; i < allPolls.size(); i++) {
            System.out.println((i + 1) + ". " + allPolls.get(i).question);
        }
    
        System.out.print("Choose a poll to vote: ");
        int choice = sc.nextInt();
        sc.nextLine();
    
        if (choice < 1 || choice > allPolls.size()) {
            System.out.println("Invalid choice!");
            return;
        }
    
        Poll selectedPoll = allPolls.get(choice - 1);
        if (selectedPoll.isExpired()) {
            System.out.println("This poll has expired!");
            return;
        }
    
        if (selectedPoll.isPrivate && !selectedPoll.allowedUsers.contains(loggedInUser.username)) {
            System.out.println("You are not allowed to vote on this private poll!");
            return;
        }
    
        // Check if the user has already voted
        if (selectedPoll.votedUsers.contains(loggedInUser.username) || selectedPoll.votedUsers.contains("anonymous")) {
            System.out.println("You have already voted!");
            return;
        }
    
        boolean isAnonymous = false;
        System.out.print("Do you want to vote anonymously? (yes/no): ");
        if (sc.nextLine().equalsIgnoreCase("yes")) {
            isAnonymous = true;
        }
    
        for (int i = 0; i < selectedPoll.options.size(); i++) {
            System.out.println((i + 1) + ". " + selectedPoll.options.get(i));
        }
    
        System.out.print("Choose an option: ");
        int voteChoice = sc.nextInt();
        sc.nextLine();
    
        if (voteChoice < 1 || voteChoice > selectedPoll.options.size()) {
            System.out.println("Invalid option!");
            return;
        }
    
        synchronized (selectedPoll) {
            selectedPoll.votes[voteChoice - 1]++;
            String voter = isAnonymous ? "anonymous" : loggedInUser.username;
            selectedPoll.votedUsers.add(voter);
            System.out.println("Vote recorded!");
    
            System.out.print("Do you want to make a comment? (yes/no): ");
            if (sc.nextLine().equalsIgnoreCase("yes")) {
                System.out.print("Enter your comment: ");
                String comment = sc.nextLine();
                selectedPoll.comments.put(voter, comment);
                System.out.println("Comment saved!");
            }
        }
    }

    static synchronized void deletePoll() {
        List<Poll> polls = userPolls.get(loggedInUser.username);
        if (polls == null || polls.isEmpty()) {
            System.out.println("No polls created by you!");
            return;
        }
    
        for (int i = 0; i < polls.size(); i++) {
            System.out.println((i + 1) + ". " + polls.get(i).question);
        }
    
        System.out.print("Choose a poll to delete: ");
        int choice = sc.nextInt();
        sc.nextLine();
    
        if (choice < 1 || choice > polls.size()) {
            System.out.println("Invalid choice!");
            return;
        }
    
        // Ask for confirmation before deletion
        System.out.print("Are you sure you want to delete this poll? (yes/no): ");
        String confirmation = sc.nextLine();
        if (confirmation.equalsIgnoreCase("yes")) {
            polls.remove(choice - 1);
            System.out.println("Poll deleted!");
        } else {
            System.out.println("Poll deletion cancelled.");
        }
    }
}
