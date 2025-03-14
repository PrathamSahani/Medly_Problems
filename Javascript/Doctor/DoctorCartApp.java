import java.util.*;

public class DoctorCartApp {
    static Scanner scanner = new Scanner(System.in);
    static class User {
        String email, username, password;
        List<Booking> bookings = new ArrayList<>();
    }

    static class Doctor {
        String username, email, password, hospital, availability, specialization;
        double fees;
        boolean isAvailable = true;
    }

    static class Booking {
        String userEmail;
        String day, healthIssue;
        Doctor doctor;
        String status = "Pending";
        String feedback = "";
        List<String> chatMessages = new ArrayList<>();
    }

    static Map<String, User> users = new HashMap<>();
    static Map<String, Doctor> doctors = new HashMap<>();

    public static void main(String[] args) {
        while (true) {
            System.out.println("\nWelcome to DoctorCartApp");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");
            int choice = Integer.parseInt(scanner.nextLine());

            switch (choice) {
                case 1 -> login();
                case 2 -> register();
                case 3 -> {
                    System.out.println("Thank you for using DoctorCartApp!");
                    System.exit(0);
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    static void register() {
        System.out.println("\nAre you a:");
        System.out.println("1. User");
        System.out.println("2. Doctor");
        System.out.print("Enter your choice: ");
        int role = Integer.parseInt(scanner.nextLine());

        if (role == 1) {
            registerUser();
        } else if (role == 2) {
            registerDoctor();
        } else {
            System.out.println("Invalid choice.");
        }
    }

    static void registerUser() {
        System.out.println("\nRegister as a User:");
        System.out.print("Enter Email: ");
        String email = scanner.nextLine();
        System.out.print("Enter Username: ");
        String username = scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        if (!users.containsKey(email)) {
            User user = new User();
            user.email = email;
            user.username = username;
            user.password = password;
            users.put(email, user);
            System.out.println("User registered successfully!");
        } else {
            System.out.println("User with this email already exists.");
        }
    }

    static void registerDoctor() {
        System.out.println("\nRegister as a Doctor:");
        System.out.print("Enter Email: ");
        String email = scanner.nextLine();
        System.out.print("Enter Username: ");
        String username = scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();
        System.out.print("Enter Hospital Name: ");
        String hospital = scanner.nextLine();
        System.out.print("Enter Availability: ");
        String availability = scanner.nextLine();
        System.out.print("Enter Specialization: ");
        String specialization = scanner.nextLine();
        System.out.print("Enter Fees: ");
        double fees = Double.parseDouble(scanner.nextLine());

        if (!doctors.containsKey(email)) {
            Doctor doctor = new Doctor();
            doctor.email = email;
            doctor.username = username;
            doctor.password = password;
            doctor.hospital = hospital;
            doctor.availability = availability;
            doctor.specialization = specialization;
            doctor.fees = fees;
            doctors.put(email, doctor);
            System.out.println("Doctor registered successfully!");
        } else {
            System.out.println("Doctor with this email already exists.");
        }
    }

    static void login() {
        System.out.println("\nAre you a:");
        System.out.println("1. User");
        System.out.println("2. Doctor");
        System.out.print("Enter your choice: ");
        int role = Integer.parseInt(scanner.nextLine());

        if (role == 1) {
            loginUser();
        } else if (role == 2) {
            loginDoctor();
        } else {
            System.out.println("Invalid choice.");
        }
    }
    
    static void loginUser() {
        System.out.print("\nEnter Email: ");
        String email = scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        User user = users.get(email);
        if (user != null && user.password.equals(password)) {
            userDashboard(user);
        } else {
            System.out.println("Invalid email or password.");
        }
    }

    static void loginDoctor() {
        System.out.print("\nEnter Email: ");
        String email = scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();
        Doctor doctor = doctors.get(email);
        if (doctor != null && doctor.password.equals(password)) {
            doctorDashboard(doctor);
        } else {
            System.out.println("Invalid email or password.");
        }
    }

    static void userDashboard(User user) {
        while (true) {
            System.out.println("\nUser Dashboard");
            System.out.println("1. View Profile");
            System.out.println("2. Book Doctor");
            System.out.println("3. View History");
            System.out.println("4. Chat");
            System.out.println("5. Logout");
            System.out.print("Enter your choice: ");
            int choice = Integer.parseInt(scanner.nextLine());

            switch (choice) {
                case 1 -> viewUserProfile(user);
                case 2 -> bookDoctor(user);
                case 3 -> viewHistory(user);
                case 4 -> chatWithDoctor(user);
                case 5 -> {
                    System.out.println("Logged out successfully!");
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    static void doctorDashboard(Doctor doctor) {
        while (true) {
            System.out.println("\nDoctor Dashboard");
            System.out.println("1. View Profile");
            System.out.println("2. User Bookings");
            System.out.println("3. Chat");
            System.out.println("4. Logout");
            System.out.print("Enter your choice: ");
            int choice = Integer.parseInt(scanner.nextLine());

            switch (choice) {
                case 1 -> viewDoctorProfile(doctor);
                case 2 -> manageBookings(doctor);
                case 3 -> chatWithUser(doctor);
                case 4 -> {
                    System.out.println("Logged out successfully!");
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    static void chatWithDoctor(User user) {
        if (user.bookings.isEmpty()) {
            System.out.println("No bookings available to chat.");
            return;
        }

        System.out.println("\nYour Bookings:");
        for (int i = 0; i < user.bookings.size(); i++) {
            Booking booking = user.bookings.get(i);
            System.out.println((i + 1) + ". Doctor: " + booking.doctor.username);
        }

        System.out.print("Select a booking to chat: ");
        int choice = Integer.parseInt(scanner.nextLine()) - 1;

        if (choice >= 0 && choice < user.bookings.size()) {
            Booking booking = user.bookings.get(choice);
            System.out.println("Chatting with Doctor: " + booking.doctor.username);
            handleChat(booking, "User");
        } else {
            System.out.println("Invalid choice.");
        }
    }

    static void chatWithUser(Doctor doctor) {
        List<Booking> doctorBookings = new ArrayList<>();
        for (User user : users.values()) {
            for (Booking booking : user.bookings) {
                if (booking.doctor.equals(doctor)) {
                    doctorBookings.add(booking);
                }
            }
        }

        if (doctorBookings.isEmpty()) {
            System.out.println("No bookings available to chat.");
            return;
        }

        System.out.println("\nBookings:");
        for (int i = 0; i < doctorBookings.size(); i++) {
            Booking booking = doctorBookings.get(i);
            System.out.println((i + 1) + ". User: " + booking.userEmail);
        }

        System.out.print("Select a booking to chat: ");
        int choice = Integer.parseInt(scanner.nextLine()) - 1;

        if (choice >= 0 && choice < doctorBookings.size()) {
            Booking booking = doctorBookings.get(choice);
            System.out.println("Chatting with User: " + booking.userEmail);
            handleChat(booking, "Doctor");
        } else {
            System.out.println("Invalid choice.");
        }
    }

    static void handleChat(Booking booking, String role) {
        System.out.println("\nChat History:");
        for (String message : booking.chatMessages) {
            System.out.println(message);
        }

        while (true) {
            System.out.print(role + ": ");
            String message = scanner.nextLine();
            if (message.equalsIgnoreCase("exit")) break;
            booking.chatMessages.add(role + ": " + message);
        }
    }

    static void viewUserProfile(User user) {
        System.out.println("\nUser Profile:");
        System.out.println("Email: " + user.email);
        System.out.println("Username: " + user.username);
        System.out.print("Do you want to edit your profile? (yes/no): ");
        String edit = scanner.nextLine();

        if (edit.equalsIgnoreCase("yes")) {
            System.out.print("Enter New Username: ");
            user.username = scanner.nextLine();
            System.out.print("Enter New Email: ");
            user.email = scanner.nextLine();
            System.out.println("Profile updated successfully!");
        }
    }

    static void bookDoctor(User user) {
        System.out.print("\nEnter Day: ");
        String day = scanner.nextLine();
        System.out.print("Enter Health Issue: ");
        String healthIssue = scanner.nextLine();

        List<Doctor> matchingDoctors = new ArrayList<>();
        for (Doctor doctor : doctors.values()) {
            if (doctor.availability.equalsIgnoreCase(day) && doctor.specialization.contains(healthIssue)) {
                matchingDoctors.add(doctor);
            }
        }

        if (matchingDoctors.isEmpty()) {
            System.out.println("No doctors available matching your preferences.");
            return;
        }

        System.out.println("\nMatching Doctors:");
        for (int i = 0; i < matchingDoctors.size(); i++) {
            Doctor doctor = matchingDoctors.get(i);
            System.out.println((i + 1) + ". " + doctor.username + " (Fees: " + doctor.fees + ")");
        }

        System.out.print("Enter the number to view details: ");
        int choice = Integer.parseInt(scanner.nextLine()) - 1;

        if (choice >= 0 && choice < matchingDoctors.size()) {
            Doctor doctor = matchingDoctors.get(choice);
            System.out.println("\nDoctor Details:");
            System.out.println("Name: " + doctor.username);
            System.out.println("Email: " + doctor.email);
            System.out.println("Hospital: " + doctor.hospital);
            System.out.println("Availability: " + doctor.availability);
            System.out.println("Specialization: " + doctor.specialization);
            System.out.println("Fees: " + doctor.fees);

            System.out.print("Do you want to confirm booking? (yes/no): ");
            String confirm = scanner.nextLine();
            if (confirm.equalsIgnoreCase("yes")) {
                Booking booking = new Booking();
                booking.userEmail = user.email;
                booking.day = day;
                booking.healthIssue = healthIssue;
                booking.doctor = doctor;
                user.bookings.add(booking);
                System.out.println("Booking confirmed!");
            }
        } else {
            System.out.println("Invalid choice.");
        }
    }

    static void viewHistory(User user) {
        if (user.bookings.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }

        System.out.println("\nBooking History:");
        for (int i = 0; i < user.bookings.size(); i++) {
            Booking booking = user.bookings.get(i);
            System.out.println((i + 1) + ". Doctor: " + booking.doctor.username + " (Fees: " + booking.doctor.fees + ")");
        }

        System.out.print("Enter the number to view details: ");
        int choice = Integer.parseInt(scanner.nextLine()) - 1;

        if (choice >= 0 && choice < user.bookings.size()) {
            Booking booking = user.bookings.get(choice);
            System.out.println("\nBooking Details:");
            System.out.println("Doctor: " + booking.doctor.username);
            System.out.println("Day: " + booking.day);
            System.out.println("Health Issue: " + booking.healthIssue);
            System.out.println("Status: " + booking.status);
            if (booking.status.equals("Completed")) {
                System.out.println("Feedback: " + booking.feedback);
                System.out.print("Do you want to give feedback? (yes/no): ");
                String feedbackOption = scanner.nextLine();
                if (feedbackOption.equalsIgnoreCase("yes")) {
                    System.out.print("Enter Feedback: ");
                    booking.feedback = scanner.nextLine();
                    System.out.println("Feedback saved!");
                }
            }
        } else {
            System.out.println("Invalid choice.");
        }
    }

    static void viewDoctorProfile(Doctor doctor) {
        System.out.println("\nDoctor Profile:");
        System.out.println("Username: " + doctor.username);
        System.out.println("Email: " + doctor.email);
        System.out.println("Hospital: " + doctor.hospital);
        System.out.println("Availability: " + doctor.availability);
        System.out.println("Specialization: " + doctor.specialization);
        System.out.println("Fees: " + doctor.fees);

        System.out.print("Do you want to edit your profile? (yes/no): ");
        String edit = scanner.nextLine();

        if (edit.equalsIgnoreCase("yes")) {
            System.out.print("Enter New Availability: ");
            doctor.availability = scanner.nextLine();
            System.out.print("Enter New Specialization: ");
            doctor.specialization = scanner.nextLine();
            System.out.print("Enter New Fees: ");
            doctor.fees = Double.parseDouble(scanner.nextLine());
            System.out.println("Profile updated successfully!");
        }
    }

    static void manageBookings(Doctor doctor) {
        List<Booking> doctorBookings = new ArrayList<>();
        for (User user : users.values()) {
            for (Booking booking : user.bookings) {
                if (booking.doctor.equals(doctor)) {
                    doctorBookings.add(booking);
                }
            }
        }

        if (doctorBookings.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }

        System.out.println("\nUser Bookings:");
        for (int i = 0; i < doctorBookings.size(); i++) {
            Booking booking = doctorBookings.get(i);
            System.out.println((i + 1) + ". User: " + booking.userEmail);
        }

        System.out.print("Enter the number to view details: ");
        int choice = Integer.parseInt(scanner.nextLine()) - 1;

        if (choice >= 0 && choice < doctorBookings.size()) {
            Booking booking = doctorBookings.get(choice);
            System.out.println("\nBooking Details:");
            System.out.println("User: " + booking.userEmail);
            System.out.println("Day: " + booking.day);
            System.out.println("Health Issue: " + booking.healthIssue);
            System.out.println("Status: " + booking.status);

            if (!booking.status.equals("Completed")) {
                System.out.print("Do you want to mark this booking as completed? (yes/no): ");
                String update = scanner.nextLine();
                if (update.equalsIgnoreCase("yes")) {
                    booking.status = "Completed";
                    System.out.println("Booking status updated to 'Completed'.");
                }
                else{
                    Scanner sc = new Scanner(System.in); // Consume newline
                    System.out.print("Enter comment: ");
                    String comment = sc.nextLine();
                    booking.status = "Doctor's Note: " + comment;
                }
            }
            if (booking.status.equals("Completed")) {
                System.out.println("User Feedback: " + booking.feedback);
            }
        } else {
            System.out.println("Invalid choice.");
        }
    }
}
