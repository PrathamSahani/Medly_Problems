import java.util.*;

// User class
class User {
    String username;
    String password;
    String role; // "user", "admin", or "team"

    public User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }
}

// Team class
class Team extends User {
    List<String> members;

    public Team(String username, String password, List<String> members) {
        super(username, password, "team");
        this.members = new ArrayList<>(members);
    }
}

// Task class
class Task {
    String title;
    String description;
    String assignee; // Username or Team name
    String status; // "Pending", "Running", "Completed"
    String comments;

    public Task(String title, String description, String assignee) {
        this.title = title;
        this.description = description;
        this.assignee = assignee;
        this.status = "Pending";
        this.comments = "";
    }
}

// Validation class for input validation
class Validation {
    public static boolean isValidUsername(String username) {
        return username.length() >= 3;
    }

    public static boolean isValidPassword(String password) {
        return password.length() >= 8;
    }

    public static boolean isUniqueUsername(String username, List<User> users) {
        return users.stream().noneMatch(u -> u.username.equals(username));
    }

    public static boolean isValidTeamMembers(List<String> members) {
        return members.size() >= 2 && members.size() <= 4;
    }
}

// Authentication manager for handling login and registration
class AuthManager {
    private final List<User> users;
    private final List<Team> teams;
    private final List<Task> tasks; // Add tasks as a field


    public AuthManager(List<User> users, List<Team> teams, List<Task> tasks) {
        this.users = users;
        this.teams = teams;
        this.tasks = tasks;
    }

    public void register(Scanner scanner) {
        System.out.println("Who are you? (user/admin/team): ");
        String role = scanner.nextLine().toLowerCase();

        System.out.print(role.equals("team") ? "Enter team name: " : "Enter username: ");
        String username = scanner.nextLine();
        if (!Validation.isValidUsername(username)) {
            System.out.println("Error: Username must be at least 3 characters long.");
            return;
        }
        if (!Validation.isUniqueUsername(username, users)) {
            System.out.println("Error: Username already exists.");
            return;
        }

        System.out.print("Enter password: ");
        String password = scanner.nextLine();
        if (!Validation.isValidPassword(password)) {
            System.out.println("Error: Password must be at least 8 characters long.");
            return;
        }

        if (role.equals("team")) {
            List<User> registeredUsers = users.stream().filter(u -> u.role.equals("user")).toList();

            if (registeredUsers.isEmpty()) {
                System.out.println("No user registered.");
                return;
            }

            System.out.println("Registered Users (excluding admins):");
            registeredUsers.forEach(u -> System.out.println(u.username));

            List<String> members = new ArrayList<>();
            System.out.println("Enter the names of at least 2 and up to 4 members:");
            while (members.size() < 4) {
                String member = scanner.nextLine();
                members.add(member);
                if (members.size() >= 2) {
                    System.out.print("Add another member? (yes/no): ");
                    if (scanner.nextLine().equalsIgnoreCase("no")) break;
                }
            }

            if (!Validation.isValidTeamMembers(members)) {
                System.out.println("Error: Team must have 1 to 4 members.");
                return;
            }

            teams.add(new Team(username, password, members));
            System.out.println("Team registered successfully!");
        } else {
            users.add(new User(username, password, role));
            System.out.println(role + " registered successfully!");
        }
    }

    public void login(Scanner scanner) {
        
        System.out.println("Who are you? (user/admin/team): ");
        String role = scanner.nextLine().toLowerCase();

        System.out.print(role.equals("team") ? "Enter team name: " : "Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        if (role.equals("team")) {
            Team team = teams.stream().filter(t -> t.username.equals(username) && t.password.equals(password)).findFirst().orElse(null);
            if (team != null) {
                Dashboard.teamDashboard(team, users, tasks, scanner);
            } else {
                System.out.println("Invalid team credentials!");
            }
        } else {
            User user = users.stream().filter(u -> u.username.equals(username) && u.password.equals(password) && u.role.equals(role)).findFirst().orElse(null);
            if (user != null) {
                if (role.equals("admin")) {
                    Dashboard.adminDashboard(user, tasks, users, teams, scanner);
                } else {
                    Dashboard.userDashboard(user, tasks, scanner);
                }
            } else {
                System.out.println("Invalid credentials!");
            }
        }
    }
}

// Dashboard class for handling various dashboards
class Dashboard {
    public static void adminDashboard(User admin, List<Task> tasks, List<User> users, List<Team> teams, Scanner scanner) {
        while (true) {
            System.out.println("Admin Dashboard");
            System.out.println("1. Create Task");
            System.out.println("2. View All Tasks");
            System.out.println("3. Logout");
            System.out.print("Enter your choice: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1 -> TaskManager.createTask(tasks, users, teams, scanner);
                case 2 -> TaskManager.viewTasks(tasks, scanner);
                case 3 -> {
                    System.out.println("Logged out successfully!");
                    return;
                }
                default -> System.out.println("Invalid choice! Please try again.");
            }
        }
    }

    public static void userDashboard(User user, List<Task> tasks, Scanner scanner) {
        while (true) {
            System.out.println("User Dashboard");
            System.out.println("1. View Tasks");
            System.out.println("2. Logout");
            System.out.print("Enter your choice: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1 -> TaskManager.viewUserTasks(user, tasks, scanner);
                case 2 -> {
                    System.out.println("Logged out successfully!");
                    return;
                }
                default -> System.out.println("Invalid choice! Please try again.");
            }
        }
    }

    public static void teamDashboard(Team team, List<User> users, List<Task> tasks, Scanner scanner) {
        while (true) {
            System.out.println("Team Dashboard");
            System.out.println("1. View All Tasks");
            System.out.println("2. View All Users");
            System.out.println("3. Logout");
            System.out.print("Enter your choice: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1 -> TaskManager.viewTeamTasks(team, tasks, scanner);
                case 2 -> viewAllUsers(team);
                case 3 -> {
                    System.out.println("Logged out successfully!");
                    return;
                }
                default -> System.out.println("Invalid choice! Please try again.");
            }
        }
    }

    private static void viewAllUsers(Team team) {
        System.out.println("Team Members:");
        team.members.forEach(System.out::println);
    }
}

// TaskManager class for handling task-related operations
class TaskManager {
    public static void createTask(List<Task> tasks, List<User> users, List<Team> teams, Scanner scanner) {
        System.out.print("Enter task title: ");
        String title = scanner.nextLine();
        System.out.print("Enter task description: ");
        String description = scanner.nextLine();

        System.out.print("Are you sure you want to create this task? (yes/no): ");
        String confirmation = scanner.nextLine();
        if (!confirmation.equalsIgnoreCase("yes")) {
            System.out.println("Task creation cancelled.");
            return;
        }

        System.out.println("Assign task to:");
        System.out.println("1. User");
        System.out.println("2. Team");
        System.out.print("Enter your choice: ");
        int assigneeChoice = scanner.nextInt();
        scanner.nextLine(); // Consume newline

        if (assigneeChoice == 1) { // Assign task to a user
            List<User> availableUsers = users.stream().filter(u -> u.role.equals("user")).toList();
            if (availableUsers.isEmpty()) {
                System.out.println("No users registered yet.");
                return;
            }
            System.out.println("Available Users:");
            availableUsers.forEach(u -> System.out.println("- " + u.username));

            System.out.print("Enter username to assign the task: ");
            String assignee = scanner.nextLine();
            if (availableUsers.stream().anyMatch(u -> u.username.equals(assignee))) {
                tasks.add(new Task(title, description, assignee));
                System.out.println("Task assigned to user " + assignee + " successfully!");
            } else {
                System.out.println("Invalid username! Task not created.");
            }
        } else if (assigneeChoice == 2) { // Assign task to a team
            if (teams.isEmpty()) {
                System.out.println("No teams registered yet.");
                return;
            }
            System.out.println("Available Teams:");
            teams.forEach(t -> System.out.println("- " + t.username + " (Members: " + String.join(", ", t.members) + ")"));

            System.out.print("Enter team name to assign the task: ");
            String assignee = scanner.nextLine();
            if (teams.stream().anyMatch(t -> t.username.equals(assignee))) {
                tasks.add(new Task(title, description, assignee));
                System.out.println("Task assigned to team " + assignee + " successfully!");
            } else {
                System.out.println("Invalid team name! Task not created.");
            }
        } else {
            System.out.println("Invalid choice! Task not created.");
        }
    }

    public static void viewTasks(List<Task> tasks, Scanner scanner) {
        if (tasks.isEmpty()) {
            System.out.println("No tasks available.");
            return;
        }
        System.out.println("Tasks:");
        for (int i = 0; i < tasks.size(); i++) {
            System.out.println((i + 1) + ". " + tasks.get(i).title);
        }
        System.out.print("Enter task number to view details: ");
        int taskNumber = scanner.nextInt();
        scanner.nextLine(); // Consume newline

        if (taskNumber > 0 && taskNumber <= tasks.size()) {
            Task task = tasks.get(taskNumber - 1);
            System.out.println("Title: " + task.title);
            System.out.println("Description: " + task.description);
            System.out.println("Assignee: " + task.assignee);
            System.out.println("Status: " + task.status);
            System.out.println("Comments: " + task.comments);
        } else {
            System.out.println("Invalid task number!");
        }
    }

    public static void viewUserTasks(User user, List<Task> tasks, Scanner scanner) {
        List<Task> userTasks = tasks.stream().filter(t -> t.assignee.equals(user.username)).toList();
        if (userTasks.isEmpty()) {
            System.out.println("No tasks assigned to you.");
            return;
        }
        System.out.println("Tasks:");
        for (int i = 0; i < userTasks.size(); i++) {
            System.out.println((i + 1) + ". " + userTasks.get(i).title);
        }
        System.out.print("Enter task number to view details: ");
        int taskNumber = scanner.nextInt();
        scanner.nextLine(); // Consume newline

        if (taskNumber > 0 && taskNumber <= userTasks.size()) {
            Task task = userTasks.get(taskNumber - 1);
            System.out.println("Title: " + task.title);
            System.out.println("Description: " + task.description);
            System.out.println("Status: " + task.status);
            System.out.println("Comments: " + task.comments);

            System.out.print("Update status (1. Pending, 2. Running, 3. Completed): ");
            int statusChoice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (statusChoice) {
                case 1 -> task.status = "Pending";
                case 2 -> task.status = "Running";
                case 3 -> task.status = "Completed";
                default -> System.out.println("Invalid status!");
            }
            System.out.print("Add a comment? (yes/no): ");
            if (scanner.nextLine().equalsIgnoreCase("yes")) {
                System.out.print("Enter comment: ");
                task.comments += scanner.nextLine() + "\n";
            }
            System.out.println("Task updated successfully!");
        } else {
            System.out.println("Invalid task number!");
        }
    }

    public static void viewTeamTasks(Team team, List<Task> tasks, Scanner scanner) {
        List<Task> teamTasks = tasks.stream().filter(t -> t.assignee.equals(team.username)).toList();
        if (teamTasks.isEmpty()) {
            System.out.println("No tasks assigned to your team.");
            return;
        }
        System.out.println("Tasks:");
        for (int i = 0; i < teamTasks.size(); i++) {
            System.out.println((i + 1) + ". " + teamTasks.get(i).title);
        }
        System.out.print("Enter task number to view details: ");
        int taskNumber = scanner.nextInt();
        scanner.nextLine(); // Consume newline

        if (taskNumber > 0 && taskNumber <= teamTasks.size()) {
            Task task = teamTasks.get(taskNumber - 1);
            System.out.println("Title: " + task.title);
            System.out.println("Description: " + task.description);
            System.out.println("Status: " + task.status);
            System.out.println("Comments: " + task.comments);

            System.out.print("Update status (1. Pending, 2. Running, 3. Completed): ");
            int statusChoice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (statusChoice) {
                case 1 -> task.status = "Pending";
                case 2 -> task.status = "Running";
                case 3 -> task.status = "Completed";
                default -> System.out.println("Invalid status!");
            }
            System.out.print("Add a comment? (yes/no): ");
            if (scanner.nextLine().equalsIgnoreCase("yes")) {
                System.out.print("Enter comment: ");
                task.comments += scanner.nextLine() + "\n";
            }
            System.out.println("Task updated successfully!");
        } else {
            System.out.println("Invalid task number!");
        }
    }
}

// Main application class
public class TaskManagementApp {
    public static void main(String[] args) {
        List<User> users = new ArrayList<>();
        List<Team> teams = new ArrayList<>();
        List<Task> tasks = new ArrayList<>();
        Scanner scanner = new Scanner(System.in);
        AuthManager authManager = new AuthManager(users, teams, tasks);

        while (true) {
            System.out.println("Welcome to the Task Management System");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1 -> authManager.register(scanner);
                case 2 -> authManager.login(scanner);
                case 3 -> {
                    System.out.println("Thank you for using the Task Management System. Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice! Please try again.");
            }
        }
    }
}
