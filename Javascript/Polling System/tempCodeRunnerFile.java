import java.util.*;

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
    String createdBy;
    long expiryTime;

    Poll(String question, List<String> options, String createdBy, long duration) {
        this.question = question;
        this.options = options;
        this.votes = new int[options.size()];
        this.votedUsers = new HashSet<>();
        this.createdBy = createdBy;
        this.expiryTime = (duration > 0) ? System.nanoTime() + (duration * 1_000_000_000L) : -1;
    }

    boolean isExpired() {
        return expiryTime > 0 && System.nanoTime() > expiryTime;
    }
}

public class PollApp {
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
        System.out.print("Enter email: ");
        String email = sc.nextLine();
        System.out.print("Enter password: ");
        String password = sc.nextLine();

        synchronized (users) {
            if (users.containsKey(username) || users.values().stream().anyMatch(u -> u.email.equals(email))) {
                System.out.println("Username or email already exists!");
                return;
            }
            users.put(username, new User(username, email, password));
            System.out.println("Registration successful!");
        }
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
            System.out.println("\n1. View Profile\n2. Create Poll\n3. View All Polls\n4. View Your Polls\n5. Delete Poll\n6. Logout");
            System.out.print("Choose: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> viewProfile();
                case 2 -> createPoll();
                case 3 -> viewAllPolls();
                case 4 -> viewYourPolls();
                case 5 -> deletePoll();
                case 6 -> {
                    loggedInUser = null;
                    System.out.println("Logged out!");
                    return;
                }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    static synchronized void viewProfile() {
        System.out.println("Username: " + loggedInUser.username);
        System.out.println("Email: " + loggedInUser.email);
        System.out.print("Do you want to edit your profile? (yes/no): ");
        String choice = sc.nextLine();

        if (choice.equalsIgnoreCase("yes")) {
            System.out.print("Enter new email: ");
            loggedInUser.email = sc.nextLine();
            System.out.print("Enter new password: ");
            loggedInUser.passwordHash = String.valueOf(sc.nextLine().hashCode());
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

        System.out.print("Confirm poll creation? (yes/no): ");
        if (sc.nextLine().equalsIgnoreCase("yes")) {
            synchronized (userPolls) {
                userPolls.computeIfAbsent(loggedInUser.username, k -> new ArrayList<>())
                        .add(new Poll(question, options, loggedInUser.username, duration));
                System.out.println("Poll created successfully!");
            }
        }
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

        if (selectedPoll.votedUsers.contains(loggedInUser.username)) {
            System.out.println("You have already voted!");
            return;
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
            selectedPoll.votedUsers.add(loggedInUser.username);
            System.out.println("Vote recorded!");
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

        Poll selectedPoll = polls.get(choice - 1);
        System.out.println("Votes: ");
        for (int i = 0; i < selectedPoll.options.size(); i++) {
            System.out.println(selectedPoll.options.get(i) + ": " + selectedPoll.votes[i]);
        }
        System.out.println("Voted Users: " + selectedPoll.votedUsers);
    }

    static synchronized void deletePoll() {
        List<Poll> polls = userPolls.get(loggedInUser.username);
        if (polls == null || polls.isEmpty()) {
            System.out.println("No polls to delete!");
            return;
        }

        for (int i = 0; i < polls.size(); i++) {
            System.out.println((i + 1) + ". " + polls.get(i).question);
        }

        System.out.print("Choose a poll to delete: ");
        int choice = sc.nextInt();
        sc.nextLine();

        synchronized (polls) {
            polls.remove(choice - 1);
            System.out.println("Poll deleted!");
        }
    }
}
