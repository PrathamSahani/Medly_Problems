import java.util.*;
import java.util.regex.Pattern;

enum UserRole {
    ADMIN, USER
}

// Main JobPortal class 
public class JobPortal{
    static Scanner sc = new Scanner(System.in);
    static Map<String, String> users = new HashMap<>();
    static Map<String, UserProfile> userProfiles = new HashMap<>();
    static List<Job> jobs = new ArrayList<>();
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
                case 1 -> new AdminManager().adminLogin();
                case 2 -> new UserManager().userLogin();
                case 3 -> new UserManager().registerUser();
                case 4 -> new JobManager().viewAllJobs(false); // View all jobs without applying
                case 5 -> {
                    System.out.println("Exiting Job Portal. Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice. Try again.");
            }
        }
    }
}

// Separate class for handling user-related actions
class UserManager {

    // User Login
    void userLogin() {
        System.out.print("Enter your email: ");
        String email = JobPortal.sc.nextLine();
        System.out.print("Enter your password: ");
        String password = JobPortal.sc.nextLine();

        if (JobPortal.users.containsKey(email) && JobPortal.users.get(email).equals(password)) {
            System.out.println("User logged in successfully!");
            new UserDashboard(email).displayDashboard();
        } else {
            System.out.println("Invalid credentials.");
        }
    }
     // Register User with password validation
    void registerUser() {
        System.out.print("Enter your email: ");
        String email = JobPortal.sc.nextLine();
        if (!isValidEmail(email)) {
            System.out.println("Invalid email format.");
            return;
        }
        if (JobPortal.users.containsKey(email)) {
            System.out.println("Email already registered. Please login.");
            return;
        }
        System.out.print("Enter your password (minimum 8 characters): ");
        String password = JobPortal.sc.nextLine();

        // Password validation (at least 8 characters)
        if (password.length() < 8) {
            System.out.println("Password must be at least 8 characters long.");
            return;
        }

        JobPortal.users.put(email, password);

        UserProfile profile = new UserProfile();
        profile.inputProfileDetails();
        
        // Confirmation step
        System.out.println("\nProfile Details:");
        System.out.println(profile);
        System.out.print("Profile cannot be edited. Are you sure all details are correct? (yes/no): ");
        String confirm = JobPortal.sc.nextLine();

        if (confirm.equalsIgnoreCase("yes")) {
            JobPortal.userProfiles.put(email, profile);
            System.out.println("Registration successful!");
        } else {
            System.out.println("Returning to main menu.");
        }
    }

    // Check Mail Format 
    static boolean isValidEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        return Pattern.matches(emailRegex, email);
    }
}

// class for handling user profile
class UserProfile {
    String name, graduation, status, dob, location, skills, note;
    int graduationYear;

    void inputProfileDetails() {
        System.out.print("Enter Full Name: ");
        this.name = JobPortal.sc.nextLine();
        System.out.print("Enter Highest Graduation: ");
        this.graduation = JobPortal.sc.nextLine();

        // Year validation
        while (true) {
            try {
                System.out.print("Enter Graduation Year: ");
                this.graduationYear = Integer.parseInt(JobPortal.sc.nextLine());
                break;
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid year.");
            }
        }
        System.out.print("Are you a Student or Professional? ");
        this.status = JobPortal.sc.nextLine();
        
        // Date of birth validation
        System.out.print("Enter Date of Birth (dd-mm-yyyy): ");
        this.dob = JobPortal.sc.nextLine();

        // location skills
        System.out.print("Enter Current Location: ");
        this.location = JobPortal.sc.nextLine();
        System.out.print("Enter Skills (comma-separated): ");
        this.skills = JobPortal.sc.nextLine();
        System.out.print("Do you want to share anything more? ");
        this.note = JobPortal.sc.nextLine();
    }

    @Override
    public String toString() {
        return "Name: " + name + "\nGraduation: " + graduation + "\nYear: " + graduationYear +
                "\nStatus: " + status + "\nDOB: " + dob + "\nLocation: " + location +
                "\nSkills: " + skills + "\nNote: " + note;
    }
}

// Separate class for handling job-related actions
class JobManager {

    // View All Jobs
    void viewAllJobs(boolean isUser) {
        if (JobPortal.jobs.isEmpty()) {
            System.out.println("No jobs available.");
            return;
        }
        System.out.println("\n--- Job List ---");
        for (int i = 0; i < JobPortal.jobs.size(); i++) {
            System.out.println((i + 1) + ". " + JobPortal.jobs.get(i).getTitle());
        }
        System.out.print("Enter job number to view details or 0 to return: ");
        int jobChoice = JobPortal.sc.nextInt();
        JobPortal.sc.nextLine();

        if (jobChoice > 0 && jobChoice <= JobPortal.jobs.size()) {
            Job job = JobPortal.jobs.get(jobChoice - 1);
            System.out.println("\nJob Details:");
            System.out.println(job);

            if (isUser) {
                applyForJob(job);
            }
        }
    }

    public void applyForJob(Job job) {
        System.out.print("Do you want to apply for this job? (yes/no): ");
        String apply = JobPortal.sc.nextLine();
        if (apply.equalsIgnoreCase("yes")) {
            System.out.println("Enter your registered email to confirm application: ");
            String email = JobPortal.sc.nextLine();
            if (!JobPortal.users.containsKey(email)) {
                System.out.println("Email not registered. Please register first.");
                return;
            }
            JobPortal.jobApplications.computeIfAbsent(job.getId(), k -> new ArrayList<>()).add(email);
            System.out.println("Application submitted!");
        }
    }
}

// Separate class for job representation
class Job {
    public String id, title, requirements, experience;

    public Job(String id, String title, String requirements, String experience) {
        this.id = id;
        this.title = title;
        this.requirements = requirements;
        this.experience = experience;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    @Override
    public String toString() {
        return "ID: " + id + "\nTitle: " + title + "\nRequirements: " + requirements + "\nExperience: " + experience;
    }
}

// Separate class for handling admin-related actions
class AdminManager {

    // Admin Login
    void adminLogin() {
        System.out.print("Enter admin username: ");
        String username = JobPortal.sc.nextLine();
        System.out.print("Enter admin password: ");
        String password = JobPortal.sc.nextLine();

        if (username.equals("admin") && password.equals("admin")) {
            System.out.println("Admin logged in successfully!");
            new AdminDashboard().adminDashboard();
        } else {
            System.out.println("Invalid credentials.");
        }
    }
}

// Admin Dashboard class
class AdminDashboard {
    void adminDashboard() {
        while (true) {
            System.out.println("\n--- Admin Dashboard ---");
            System.out.println("1. View All Applied People");
            System.out.println("2. Add Job");
            System.out.println("3. View All Jobs");
            System.out.println("4. Edit Job");
            System.out.println("5. Logout");
            System.out.print("Enter your choice: ");
            int choice = JobPortal.sc.nextInt();
            JobPortal.sc.nextLine();

            switch (choice) {
                case 1 -> viewAppliedPeople();
                case 2 -> addJob();
                case 3 -> new JobManager().viewAllJobs(false);
                case 4 -> editJob();
                case 5 -> {
                    System.out.println("Admin logged out.");
                    return;
                }
                default -> System.out.println("Invalid choice. Try again.");
            }
        }
    }

    // Add Job with Job ID validation (unique job ID)
    public void addJob() {
        System.out.print("Enter Job ID: ");
        String id = JobPortal.sc.nextLine();

        // Check if Job ID already exists
        for (Job job : JobPortal.jobs) {
            if (job.getId().equals(id)) {
                System.out.println("Job ID already exists. Please enter a unique Job ID.");
                return;
            }
        }

        System.out.print("Enter Job Title: ");
        String title = JobPortal.sc.nextLine();
        System.out.print("Enter Job Requirements: ");
        String requirements = JobPortal.sc.nextLine();
        System.out.print("Enter Required Experience: ");
        String experience = JobPortal.sc.nextLine();

        JobPortal.jobs.add(new Job(id, title, requirements, experience));
        System.out.println("Job added successfully!");
    }

    // View Applied People
    public void viewAppliedPeople() {
        if (JobPortal.jobApplications.isEmpty()) {
            System.out.println("No applications found.");
            return;
        }
        System.out.println("\n--- Job Applications ---");
        for (Map.Entry<String, List<String>> entry : JobPortal.jobApplications.entrySet()) {
            System.out.println("Job ID: " + entry.getKey());
            for (String email : entry.getValue()) {
                UserProfile profile = JobPortal.userProfiles.get(email);
                System.out.println("Applicant: " + profile.name + " | Email: " + email);
                System.out.println("Details: " + profile);
            }
        }
    }

    // Edit Job
    public void editJob() {
        new JobManager().viewAllJobs(false);
        System.out.print("Enter job number to edit: ");
        int jobChoice = JobPortal.sc.nextInt();
        JobPortal.sc.nextLine();

        if (jobChoice > 0 && jobChoice <= JobPortal.jobs.size()) {
            Job job = JobPortal.jobs.get(jobChoice - 1);
            System.out.print("Enter new Job Title: ");
            job.title = JobPortal.sc.nextLine();
            System.out.print("Enter new Job Requirements: ");
            job.requirements = JobPortal.sc.nextLine();
            System.out.print("Enter new Required Experience: ");
            job.experience = JobPortal.sc.nextLine();
            System.out.println("Job updated successfully!");
        }
    }
}

// User Dashboard class
class UserDashboard {
    public String email;

    UserDashboard(String email) {
        this.email = email;
    }

    void displayDashboard() {
        while (true) {
            System.out.println("\n--- User Dashboard ---");
            System.out.println("1. View All Jobs");
            System.out.println("2. Delete Profile");
            System.out.println("3. Logout");
            System.out.print("Enter your choice: ");
            int choice = JobPortal.sc.nextInt();
            JobPortal.sc.nextLine();

            switch (choice) {
                case 1 -> new JobManager().viewAllJobs(true);
                case 2 -> {
                    JobPortal.userProfiles.remove(email);
                    JobPortal.users.remove(email);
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
