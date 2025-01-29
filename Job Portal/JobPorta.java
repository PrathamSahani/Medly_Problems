import java.util.*;
import java.util.regex.Pattern;

class JobPortal {
    static Scanner sc = new Scanner(System.in);
    static Map<String, String> users = new HashMap<>();
    static Map<String, Map<String, String>> userProfiles = new HashMap<>();
    static List<Map<String, String>> jobs = new ArrayList<>();
    static Map<String, List<String>> jobApplications = new HashMap<>();

    public static void main(String[] args) {
        users.put("admin", "admin"); // Default admin credentials
        while (true) {
            System.out.println("\n--- Job Portal ---");
            System.out.println("1. Admin Login");
            System.out.println("2. User Login");
            System.out.println("3. Register");
            System.out.println("4. View All Jobs (without applying)");
            System.out.println("5. Exit");
            System.out.print("Enter your choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> adminLogin();
                case 2 -> userLogin();
                case 3 -> registerUser();
                case 4 -> viewAllJobs(false); // View all jobs without applying
                case 5 -> {
                    System.out.println("Exiting Job Portal. Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice. Try again.");
            }
        }
    }

    // Admin Login
    static void adminLogin() {
        System.out.print("Enter admin username: ");
        String username = sc.nextLine();
        System.out.print("Enter admin password: ");
        String password = sc.nextLine();

        if (username.equals("admin") && password.equals("admin")) {
            System.out.println("Admin logged in successfully!");
            adminDashboard();
        } else {
            System.out.println("Invalid credentials.");
        }
    }

    // Admin Dashboard
    static void adminDashboard() {
        while (true) {
            System.out.println("\n--- Admin Dashboard ---");
            System.out.println("1. View All Applied People");
            System.out.println("2. Add Job");
            System.out.println("3. View All Jobs");
            System.out.println("4. Edit Job");
            System.out.println("5. Logout");
            System.out.print("Enter your choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> viewAppliedPeople();
                case 2 -> addJob();
                case 3 -> viewAllJobs(false);
                case 4 -> editJob();
                case 5 -> {
                    System.out.println("Admin logged out.");
                    return;
                }
                default -> System.out.println("Invalid choice. Try again.");
            }
        }
    }

    // Add Job
    static void addJob() {
        Map<String, String> job = new HashMap<>();
        System.out.print("Enter Job ID: ");
        job.put("id", sc.nextLine());
        System.out.print("Enter Job Title: ");
        job.put("title", sc.nextLine());
        System.out.print("Enter Job Requirements: ");
        job.put("requirements", sc.nextLine());
        System.out.print("Enter Required Experience: ");
        job.put("experience", sc.nextLine());
        jobs.add(job);
        System.out.println("Job added successfully!");
    }

    // View All Jobs
    static void viewAllJobs(boolean isUser) {
        if (jobs.isEmpty()) {
            System.out.println("No jobs available.");
            return;
        }
        System.out.println("\n--- Job List ---");
        for (int i = 0; i < jobs.size(); i++) {
            System.out.println((i + 1) + ". " + jobs.get(i).get("title"));
        }
        System.out.print("Enter job number to view details or 0 to return: ");
        int jobChoice = sc.nextInt();
        sc.nextLine();

        if (jobChoice > 0 && jobChoice <= jobs.size()) {
            Map<String, String> job = jobs.get(jobChoice - 1);
            System.out.println("\nJob Details:");
            System.out.println("ID: " + job.get("id"));
            System.out.println("Title: " + job.get("title"));
            System.out.println("Requirements: " + job.get("requirements"));
            System.out.println("Experience: " + job.get("experience"));

            if (isUser) {
                System.out.print("Do you want to apply for this job? (yes/no): ");
                String apply = sc.nextLine();
                if (apply.equalsIgnoreCase("yes")) {
                    System.out.println("Enter your registered email to confirm application: ");
                    String email = sc.nextLine();
                    if (!users.containsKey(email)) {
                        System.out.println("Email not registered. Please register first.");
                        return;
                    }
                    jobApplications.computeIfAbsent(job.get("id"), k -> new ArrayList<>()).add(email);
                    System.out.println("Application submitted!");
                }
            }
        }
    }

    // View Applied People
    static void viewAppliedPeople() {
        if (jobApplications.isEmpty()) {
            System.out.println("No applications found.");
            return;
        }
        System.out.println("\n--- Job Applications ---");
        for (Map.Entry<String, List<String>> entry : jobApplications.entrySet()) {
            System.out.println("Job ID: " + entry.getKey());
            for (String email : entry.getValue()) {
                Map<String, String> profile = userProfiles.get(email);
                System.out.println("Applicant: " + profile.get("name") + " | Email: " + email);
                System.out.println("Details: " + profile);
            }
        }
    }

    // Edit Job
    static void editJob() {
        viewAllJobs(false);
        System.out.print("Enter job number to edit: ");
        int jobChoice = sc.nextInt();
        sc.nextLine();

        if (jobChoice > 0 && jobChoice <= jobs.size()) {
            Map<String, String> job = jobs.get(jobChoice - 1);
            System.out.print("Enter new Job Title: ");
            job.put("title", sc.nextLine());
            System.out.print("Enter new Job Requirements: ");
            job.put("requirements", sc.nextLine());
            System.out.print("Enter new Required Experience: ");
            job.put("experience", sc.nextLine());
            System.out.println("Job updated successfully!");
        }
    }

    // Register User
    static void registerUser() {
        System.out.print("Enter your email: ");
        String email = sc.nextLine();
        if (!isValidEmail(email)) {
            System.out.println("Invalid email format.");
            return;
        }
        if (users.containsKey(email)) {
            System.out.println("Email already registered. Please login.");
            return;
        }
        System.out.print("Enter your password: ");
        String password = sc.nextLine();
        users.put(email, password);

        Map<String, String> profile = new HashMap<>();
        System.out.print("Enter Full Name: ");
        profile.put("name", sc.nextLine());
        System.out.print("Enter Highest Graduation: ");
        profile.put("graduation", sc.nextLine());

        // Year validation
        int graduationYear = 0;
        while (true) {
            try {
                System.out.print("Enter Graduation Year: ");
                graduationYear = Integer.parseInt(sc.nextLine());
                break;
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid year.");
            }
        }
        profile.put("year", String.valueOf(graduationYear));

        System.out.print("Are you a Student or Professional? ");
        profile.put("status", sc.nextLine());
        
        // Date of birth validation
        System.out.print("Enter Date of Birth (dd-mm-yyyy): ");
        profile.put("dob", sc.nextLine());

        System.out.print("Enter Current Location: ");
        profile.put("location", sc.nextLine());
        System.out.print("Enter Skills (comma-separated): ");
        profile.put("skills", sc.nextLine());
        System.out.print("Do you want to share anything more? ");
        profile.put("note", sc.nextLine());

        // Confirmation step
        System.out.println("\nProfile Details:");
        System.out.println(profile);
        System.out.print("Profile cannot be edited. Are you sure all details are correct? (yes/no): ");
        String confirm = sc.nextLine();

        if (confirm.equalsIgnoreCase("yes")) {
            userProfiles.put(email, profile);
            System.out.println("Registration successful!");
        } else {
            System.out.println("Returning to main menu.");
        }
    }

    static boolean isValidEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        return Pattern.matches(emailRegex, email);
    }

    // User Login
    static void userLogin() {
        System.out.print("Enter your email: ");
        String email = sc.nextLine();
        System.out.print("Enter your password: ");
        String password = sc.nextLine();

        if (users.containsKey(email) && users.get(email).equals(password)) {
            System.out.println("User logged in successfully!");
            userDashboard(email);
        } else {
            System.out.println("Invalid credentials.");
        }
    }

    // User Dashboard
    static void userDashboard(String email) {
        while (true) {
            System.out.println("\n--- User Dashboard ---");
            System.out.println("1. View All Jobs");
            System.out.println("2. Delete Profile");
            System.out.println("3. Logout");
            System.out.print("Enter your choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> viewAllJobs(true);
                case 2 -> {
                    userProfiles.remove(email);
                    users.remove(email);
                    System.out.println("Profile deleted successfully!");
                    return;
                }
                case 3 -> {
                    System.out.println("User logged out.");
                    return;
                }
                default -> System.out.println("Invalid choice. Try again.");
            }
        }
    }
} 
