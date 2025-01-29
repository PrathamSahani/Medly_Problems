import java.util.*;

class BankApp {
    static Scanner scanner = new Scanner(System.in);
    static UserManager userManager = new UserManager();
    static AdminManager adminManager = new AdminManager();
    static ChatManager chatManager = new ChatManager();
    
    public static void main(String[] args) {
        while (true) {
            displayMainMenu();
            int choice = scanner.nextInt();
            scanner.nextLine();
            switch (choice) {
                case 1 -> userManager.userLogin();
                case 2 -> userManager.userRegistration();
                case 3 -> adminManager.adminLogin();
                case 4 -> {
                    System.out.println("Exiting... Goodbye!");
                    System.exit(0);
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    static void displayMainMenu() {
        System.out.println("\n----------------------------------------");
        System.out.println(" Welcome to Bank Application ");
        System.out.println("----------------------------------------");
        System.out.println("1. User Login\n2. User Registration\n3. Admin Login\n4. Exit");
        System.out.println("----------------------------------------");
        System.out.print("Choose an option: ");
    }
}

class UserManager {
    static Map<String, User> users = new HashMap<>();
    
    void userLogin() {
        System.out.print("\nEnter Email: ");
        String email = BankApp.scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = BankApp.scanner.nextLine();

        if (users.containsKey(email) && users.get(email).password.equals(password)) {
            System.out.println("Login successful!");
            new UserDashboard(users.get(email)).show();
        } else {
            System.out.println("Invalid email or password.");
        }
    }

    void userRegistration() {
        System.out.println("\n--- User Registration ---");
    
        System.out.print("Enter Name: ");
        String name = BankApp.scanner.nextLine();
        if (name.isEmpty() || !name.matches("[a-zA-Z ]+")) {
            System.out.println("Invalid name. Please use only letters and spaces.");
            return;
        }
    
        System.out.print("Enter Email: ");
        String email = BankApp.scanner.nextLine();
        if (!email.matches("^[\\w.%+-]+@[\\w.-]+\\.[a-zA-Z]{2,6}$")) {
            System.out.println("Invalid email format.");
            return;
        }
    
        System.out.print("Enter Phone No: ");
        String phone = BankApp.scanner.nextLine();
        if (!phone.matches("\\d{10}")) {
            System.out.println("Invalid phone number. Please enter a 10-digit number.");
            return;
        }
    
        System.out.print("Enter Aadhar No: ");
        String aadhar = BankApp.scanner.nextLine();
        if (!aadhar.matches("\\d{12}")) {
            System.out.println("Invalid Aadhar number. Please enter a 12-digit number.");
            return;
        }
    
        System.out.print("Enter Gender (Male/Female/Other): ");
        String gender = BankApp.scanner.nextLine();
        if (!gender.equalsIgnoreCase("Male") && !gender.equalsIgnoreCase("Female") && !gender.equalsIgnoreCase("Other")) {
            System.out.println("Invalid gender. Please enter Male, Female, or Other.");
            return;
        }
    
        System.out.print("Enter Password: ");
        String password = BankApp.scanner.nextLine();
        if (password.length() < 6) {
            System.out.println("Password must be at least 6 characters long.");
            return;
        }
    
        if (users.containsKey(email)) {
            System.out.println("User already exists with this email.");
        } else {
            String accountNumber = generateAccountNumber();
            users.put(email, new User(name, email, phone, aadhar, gender, password, accountNumber));
            System.out.println("Registration successful! Your account number is: " + accountNumber);
        }
    }
    

    static String generateAccountNumber() {
        Random random = new Random();
        StringBuilder accountNumber = new StringBuilder();
        for (int i = 0; i < 12; i++) {
            accountNumber.append(random.nextInt(10));
        }
        return accountNumber.toString();
    }
}

class AdminManager {
    static String bankUsername = "Bank";
    static String bankPassword = "admin123";

    void adminLogin() {
        System.out.print("\nEnter Bank Username: ");
        String username = BankApp.scanner.nextLine();
        System.out.print("Enter Bank Password: ");
        String password = BankApp.scanner.nextLine();

        if (username.equals(bankUsername) && password.equals(bankPassword)) {
            System.out.println("Admin login successful!");
            new AdminDashboard().show();
        } else {
            System.out.println("Invalid credentials.");
        }
    }
    void transferMoneyByBank() {
        List<User> userList = new ArrayList<>(UserManager.users.values());
        System.out.println("\n--- Registered Users ---");
        for (int i = 0; i < userList.size(); i++) {
            System.out.printf("%d. %s\n", i + 1, userList.get(i).accountNumber);
        }
        System.out.print("Enter the number to view user details: ");
        int index = BankApp.scanner.nextInt() - 1;
        BankApp.scanner.nextLine();

        if (index >= 0 && index < userList.size()) {
            User user = userList.get(index);
            System.out.println("\n--- User Details ---");
            System.out.printf("%-20s: %s\n", "Name", user.name);
            System.out.printf("%-20s: %s\n", "Account Number", user.accountNumber);
            System.out.printf("%-20s: %.2f\n", "Balance", user.balance);
            System.out.print("\nDo you want to send money to this user? (yes/no): ");
            if (BankApp.scanner.nextLine().equalsIgnoreCase("yes")) {
                System.out.print("Enter amount: ");
                double amount = BankApp.scanner.nextDouble();
                BankApp.scanner.nextLine();
                user.balance += amount;
                user.history.add("Credited " + amount + " by Bank");
                System.out.println("Money transferred successfully.");
            }
        } else {
            System.out.println("Invalid choice.");
        }
    }

}

class UserDashboard {
    User user;
    ChatManager chatManager = new ChatManager();
    AdminManager adminManager = new AdminManager();

    UserDashboard(User user) {
        this.user = user;
    }

    void show() {
        while (true) {
            displayUserMenu();
            int choice = BankApp.scanner.nextInt();
            BankApp.scanner.nextLine();
            switch (choice) {
                case 1 -> viewProfile();
                case 2 -> transferMoney();
                case 3 -> viewHistory();
                case 4 -> chatManager.chatWithBank(user);
                case 5 -> {
                    System.out.println("Logged out successfully.");
                    return;
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    void displayUserMenu() {
        System.out.println("\n----------------------------------------");
        System.out.println(" User Dashboard - " + user.name);
        System.out.println("----------------------------------------");
        System.out.println("1. View Profile\n2. Transfer Money\n3. All History\n4. Chat with Bank\n5. Logout");
        System.out.println("----------------------------------------");
        System.out.print("Choose an option: ");
    }

    void viewProfile() {
        System.out.println("\n--- User Profile ---");
        System.out.printf("%-20s: %s\n", "Name", user.name);
        System.out.printf("%-20s: %s\n", "Email", user.email);
        System.out.printf("%-20s: %s\n", "Phone", user.phone);
        System.out.printf("%-20s: %s\n", "Aadhar", user.aadhar);
        System.out.printf("%-20s: %s\n", "Gender", user.gender);
        System.out.printf("%-20s: %s\n", "Account Number", user.accountNumber);
        System.out.printf("%-20s: %.2f\n", "Balance", user.balance);
        System.out.print("\nDo you want to edit details? (yes/no): ");
        if (BankApp.scanner.nextLine().equalsIgnoreCase("yes")) {
            editProfile();
        }
    }

    void editProfile() {
        System.out.print("Enter new Email: ");
        user.email = BankApp.scanner.nextLine();
        System.out.print("Enter new Phone No: ");
        user.phone = BankApp.scanner.nextLine();
        System.out.print("Enter new Password: ");
        user.password = BankApp.scanner.nextLine();
        System.out.println("Details updated successfully.");
    }

    void transferMoney() {
        List<User> userList = new ArrayList<>(UserManager.users.values());
        System.out.println("\n--- Registered Users ---");
        for (int i = 0; i < userList.size(); i++) {
            if (!userList.get(i).accountNumber.equals(user.accountNumber)) {
                System.out.printf("%d. %s\n", i + 1, userList.get(i).accountNumber);
            }
        }
        System.out.print("Enter the number to view user details: ");
        int index = BankApp.scanner.nextInt() - 1;
        BankApp.scanner.nextLine();

        if (index >= 0 && index < userList.size()) {
            User receiver = userList.get(index);
            if (!receiver.accountNumber.equals(user.accountNumber)) {
                System.out.println("\n--- Receiver Details ---");
                System.out.printf("%-20s: %s\n", "Name", receiver.name);
                System.out.printf("%-20s: %s\n", "Account Number", receiver.accountNumber);
                System.out.printf("%-20s: %.2f\n", "Balance", receiver.balance);
                System.out.print("\nDo you want to send money to this user? (yes/no): ");
                if (BankApp.scanner.nextLine().equalsIgnoreCase("yes")) {
                    processTransfer(receiver);
                }
            } else {
                System.out.println("You cannot transfer money to your own account.");
            }
        } else {
            System.out.println("Invalid choice.");
        }
    }

    void processTransfer(User receiver) {
        System.out.print("Enter amount: ");
        double amount = BankApp.scanner.nextDouble();
        BankApp.scanner.nextLine();
        if (user.balance >= amount) {
            user.balance -= amount;
            receiver.balance += amount;
            user.history.add("Debited " + amount + " to " + receiver.name);
            receiver.history.add("Credited " + amount + " by " + user.name);
            System.out.println("Money transferred successfully.");
        } else {
            System.out.println("Insufficient balance.");
        }
    }

    void viewHistory() {
        System.out.println("\n--- Transaction History ---");
        user.history.forEach(System.out::println);
        System.out.printf("%-20s: %.2f\n", "Current Balance", user.balance);
    }
}

class AdminDashboard {
    ChatManager chatManager = new ChatManager();
    AdminManager adminManager = new AdminManager();

    void show() {
        while (true) {
            displayAdminMenu();
            int choice = BankApp.scanner.nextInt();
            BankApp.scanner.nextLine();
            switch (choice) {
                case 1 -> viewAllUsers();
                case 2 -> adminManager.transferMoneyByBank();
                case 3 -> viewAllUserHistory();
                case 4 -> chatManager.chatWithUser();
                case 5 -> {
                    System.out.println("Logged out successfully.");
                    return;
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }
    void viewAllUserHistory() {
        List<User> userList = new ArrayList<>(UserManager.users.values());
        System.out.println("\n--- Registered Users ---");
        for (int i = 0; i < userList.size(); i++) {
            System.out.printf("%d. %s\n", i + 1, userList.get(i).accountNumber);
        }
        System.out.print("Enter the number to view user details: ");
        int index = BankApp.scanner.nextInt() - 1;
        BankApp.scanner.nextLine();

        if (index >= 0 && index < userList.size()) {
            User user = userList.get(index);
            System.out.println("\n--- Transaction History ---");
            user.history.forEach(System.out::println);
            System.out.printf("%-20s: %.2f\n", "Current Balance", user.balance);
        } else {
            System.out.println("Invalid choice.");
        }
    }
    void transferMoneyByBank() {
        List<User> userList = new ArrayList<>(UserManager.users.values());
        System.out.println("\n--- Registered Users ---");
        for (int i = 0; i < userList.size(); i++) {
            System.out.printf("%d. %s\n", i + 1, userList.get(i).accountNumber);
        }
        System.out.print("Enter the number to view user details: ");
        int index = BankApp.scanner.nextInt() - 1;
        BankApp.scanner.nextLine();

        if (index >= 0 && index < userList.size()) {
            User user = userList.get(index);
            System.out.println("\n--- User Details ---");
            System.out.printf("%-20s: %s\n", "Name", user.name);
            System.out.printf("%-20s: %s\n", "Account Number", user.accountNumber);
            System.out.printf("%-20s: %.2f\n", "Balance", user.balance);
            System.out.print("\nDo you want to send money to this user? (yes/no): ");
            if (BankApp.scanner.nextLine().equalsIgnoreCase("yes")) {
                System.out.print("Enter amount: ");
                double amount = BankApp.scanner.nextDouble();
                BankApp.scanner.nextLine();
                user.balance += amount;
                user.history.add("Credited " + amount + " by Bank");
                System.out.println("Money transferred successfully.");
            }
        } else {
            System.out.println("Invalid choice.");
        }
    }

    void displayAdminMenu() {
        System.out.println("\n----------------------------------------");
        System.out.println(" Admin Dashboard ");
        System.out.println("----------------------------------------");
        System.out.println("1. All Registered Users\n2. Transfer Money\n3. All User History\n4. Chat with User\n5. Logout");
        System.out.println("----------------------------------------");
        System.out.print("Choose an option: ");
    }

    void viewAllUsers() {
        List<User> userList = new ArrayList<>(UserManager.users.values());
        System.out.println("\n--- Registered Users ---");
        for (int i = 0; i < userList.size(); i++) {
            System.out.printf("%d. %s\n", i + 1, userList.get(i).accountNumber);
        }
        System.out.print("Enter the number to view user details: ");
        int index = BankApp.scanner.nextInt() - 1;
        BankApp.scanner.nextLine();

        if (index >= 0 && index < userList.size()) {
            User user = userList.get(index);
            System.out.println("\n--- User Details ---");
            System.out.printf("%-20s: %s\n", "Name", user.name);
            System.out.printf("%-20s: %s\n", "Email", user.email);
            System.out.printf("%-20s: %s\n", "Phone", user.phone);
            System.out.printf("%-20s: %s\n", "Aadhar", user.aadhar);
            System.out.printf("%-20s: %s\n", "Gender", user.gender);
            System.out.printf("%-20s: %s\n", "Account Number", user.accountNumber);
            System.out.printf("%-20s: %.2f\n", "Balance", user.balance);
        } else {
            System.out.println("Invalid choice.");
        }
    }
}

class ChatManager {
    static Map<String, List<String>> chatHistory = new HashMap<>();

    void chatWithBank(User user) {
        System.out.println("\n--- Chat with Bank ---");
        while (true) {
            System.out.print("Enter your message (type 'exit' to end chat): ");
            String message = BankApp.scanner.nextLine();
            if (message.equalsIgnoreCase("exit")) {
                System.out.println("Thank you for contacting us. We will get back to you soon.");
                break;
            }
            chatHistory.computeIfAbsent(user.accountNumber, k -> new ArrayList<>()).add("User: " + message);
            System.out.println("Message sent to the bank.");
            chatHistory.get(user.accountNumber).forEach(System.out::println);
        }
    }

    void chatWithUser() {
        List<User> userList = new ArrayList<>(UserManager.users.values());
        System.out.println("\n--- Registered Users ---");
        for (int i = 0; i < userList.size(); i++) {
            System.out.printf("%d. %s\n", i + 1, userList.get(i).accountNumber);
        }
        System.out.print("Enter the number to start chat: ");
        int index = BankApp.scanner.nextInt() - 1;
        BankApp.scanner.nextLine();

        if (index >= 0 && index < userList.size()) {
            User user = userList.get(index);
            System.out.println("\n--- Chat with User: " + user.name + " ---");
            while (true) {
                System.out.print("Enter your message (type 'exit' to end chat): ");
                String message = BankApp.scanner.nextLine();
                if (message.equalsIgnoreCase("exit")) {
                    System.out.println("Thank you for contacting the user.");
                    break;
                }
                chatHistory.computeIfAbsent(user.accountNumber, k -> new ArrayList<>()).add("Bank: " + message);
                System.out.println("Message sent to the user.");
                chatHistory.get(user.accountNumber).forEach(System.out::println);
            }
        } else {
            System.out.println("Invalid choice.");
        }
    }
}

class User {
    String name;
    String email;
    String phone;
    String aadhar;
    String gender;
    String password;
    String accountNumber;
    double balance = 0;
    List<String> history = new ArrayList<>();

    User(String name, String email, String phone, String aadhar, String gender, String password, String accountNumber) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.aadhar = aadhar;
        this.gender = gender;
        this.password = password;
        this.accountNumber = accountNumber;
    }
}
